package rs.reservations.reservation.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.common.BusinessRuleException;
import rs.reservations.common.CurrentUser;
import rs.reservations.common.NotFoundException;
import rs.reservations.reservation.catalog.CatalogClient;
import rs.reservations.reservation.catalog.ResourceInfo;
import rs.reservations.reservation.config.ReservationProperties;
import rs.reservations.reservation.domain.Reservation;
import rs.reservations.reservation.domain.ReservationRepository;
import rs.reservations.reservation.domain.ReservationStatus;
import rs.reservations.reservation.domain.ResourceLockRepository;
import rs.reservations.reservation.events.ReservationEvents;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository repository;
    private final ResourceLockRepository locks;
    private final CatalogClient catalogClient;
    private final ReservationEvents events;
    private final ReservationProperties properties;
    private final Clock clock;

    public ReservationService(ReservationRepository repository, ResourceLockRepository locks, CatalogClient catalogClient,
                              ReservationEvents events, ReservationProperties properties, Clock clock) {
        this.repository = repository;
        this.locks = locks;
        this.catalogClient = catalogClient;
        this.events = events;
        this.properties = properties;
        this.clock = clock;
    }

    @Transactional
    public ReservationDtos.ReservationResponse create(ReservationDtos.CreateReservationRequest request) {
        CurrentUser user = CurrentUser.get();
        validateTerm(request.startTime(), request.endTime());

        long active = repository.countByUserIdAndStatusIn(user.id(), ReservationStatus.BLOCKING);
        if (active >= properties.maxActivePerUser()) {
            throw new BusinessRuleException("Već imate " + active + " aktivne rezervacije (najviše "
                    + properties.maxActivePerUser() + ")");
        }

        // 1) Provera resursa preko catalog-service-a.
        ResourceInfo resource = catalogClient.getResource(request.resourceId(), user.token());

        if (!resource.active()) {
            throw new BusinessRuleException("Resurs " + resource.name() + " nije aktivan");
        }

        // 2) Zaključavanje resursa i provera preklapanja.
        locks.ensureExists(resource.id());
        locks.lock(resource.id());

        if (repository.existsOverlapping(resource.id(), request.startTime(),
                request.endTime(), ReservationStatus.BLOCKING)) {
            throw new BusinessRuleException("Termin je zauzet za resurs " + resource.name());
        }

        // 3) Čuvanje rezervacije sa nazivom i lokacijom resursa.
        Reservation reservation = repository.save(new Reservation(
                resource.id(), resource.name(), resource.location(), user.id(),
                user.username(), user.fullName(), user.email(),
                request.startTime(), request.endTime(), request.purpose()));

        // 4) Događaj ide u outbox – u ISTOJ transakciji.
        events.statusChanged(reservation, null, null);

        log.info("Kreirana rezervacija {} za resurs {} ({} – {})",
                reservation.getId(), resource.name(),
                request.startTime(), request.endTime());

        return ReservationDtos.ReservationResponse.from(reservation);
    }

    @Transactional
    public ReservationDtos.ReservationResponse approve(Long id, String note) {
        return decide(id, ReservationStatus.APPROVED, note);
    }

    @Transactional
    public ReservationDtos.ReservationResponse reject(Long id, String note) {
        return decide(id, ReservationStatus.REJECTED, note);
    }

    @Transactional
    public ReservationDtos.ReservationResponse cancel(Long id) {
        CurrentUser user = CurrentUser.get();
        Reservation reservation = load(id);

        if (!reservation.isOwnedBy(user.id()) && !user.hasRole("ADMIN")) {
            throw new AccessDeniedException("Možete otkazati samo svoju rezervaciju");
        }

        ReservationStatus previous = reservation.transitionTo(ReservationStatus.CANCELLED);
        events.statusChanged(reservation, previous, null);

        return ReservationDtos.ReservationResponse.from(reservation);
    }

    /** Automatsko otkazivanje budućih rezervacija deaktiviranog resursa. */
    @Transactional
    public int cancelFutureReservations(Long resourceId) {

        LocalDateTime now = LocalDateTime.now(clock);

        List<Reservation> reservations =
                repository.findByResourceIdAndStatusInAndStartTimeAfter(
                        resourceId,
                        List.of(
                                ReservationStatus.PENDING,
                                ReservationStatus.APPROVED),
                        now);

        for (Reservation reservation : reservations) {

            ReservationStatus previous =
                    reservation.transitionTo(ReservationStatus.CANCELLED);

            reservation.recordDecision("system", "Resurs je deaktiviran");

            events.statusChanged(
                    reservation,
                    previous,
                    "Resurs je deaktiviran");
        }

        return reservations.size();
    }

    public ReservationDtos.ReservationResponse findById(Long id) {
        CurrentUser user = CurrentUser.get();
        Reservation reservation = load(id);

        if (!reservation.isOwnedBy(user.id()) && !user.hasAnyRole("APPROVER", "ADMIN")) {
            throw new AccessDeniedException("Nemate pravo da vidite ovu rezervaciju");
        }

        return ReservationDtos.ReservationResponse.from(reservation);
    }

    public List<ReservationDtos.ReservationResponse> findMine() {
        return repository.findByUserIdOrderByStartTimeDesc(CurrentUser.get().id()).stream()
                .map(ReservationDtos.ReservationResponse::from).toList();
    }

    public List<ReservationDtos.ReservationResponse> search(ReservationStatus status) {
        List<Reservation> found = status == null
                ? repository.findAllByOrderByStartTimeDesc()
                : repository.findByStatusOrderByStartTimeAsc(status);

        return found.stream().map(ReservationDtos.ReservationResponse::from).toList();
    }

    public List<ReservationDtos.SlotResponse> occupiedSlots(Long resourceId,
                                                            LocalDateTime from,
                                                            LocalDateTime to) {
        return repository.findByResourceIdAndStatusInAndEndTimeAfterAndStartTimeBeforeOrderByStartTimeAsc(
                        resourceId, ReservationStatus.BLOCKING, from, to).stream()
                .map(r -> new ReservationDtos.SlotResponse(
                        r.getStartTime(), r.getEndTime(), r.getStatus()))
                .toList();
    }

    /** Poziva ga ReservationScheduler: vreme pomera rezervacije kroz statuse. */
    @Transactional
    public int processTimeBasedTransitions() {
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = 0;

        for (Reservation r : repository.findByStatusAndStartTimeLessThanEqual(
                ReservationStatus.PENDING, now)) {

            ReservationStatus previous = r.transitionTo(ReservationStatus.EXPIRED);
            events.statusChanged(r, previous, "Nije odobrena do početka termina");
            changed++;
        }

        for (Reservation r : repository.findByStatusAndStartTimeLessThanEqual(
                ReservationStatus.APPROVED, now)) {

            ReservationStatus previous = r.transitionTo(ReservationStatus.ACTIVE);
            events.statusChanged(r, previous, null);
            changed++;
        }

        for (Reservation r : repository.findByStatusAndEndTimeLessThanEqual(
                ReservationStatus.ACTIVE, now)) {

            ReservationStatus previous = r.transitionTo(ReservationStatus.COMPLETED);
            events.statusChanged(r, previous, null);
            changed++;
        }

        return changed;
    }

    private ReservationDtos.ReservationResponse decide(Long id, ReservationStatus target, String note) {
        CurrentUser user = CurrentUser.get();
        Reservation reservation = load(id);

        if (reservation.isOwnedBy(user.id())) {
            throw new BusinessRuleException("Ne možete odlučivati o sopstvenoj rezervaciji");
        }

        ReservationStatus previous = reservation.transitionTo(target);

        reservation.recordDecision(user.username(), note);

        events.statusChanged(reservation, previous, note);

        log.info("Rezervacija {}: {} → {} ({})",
                id, previous, target, user.username());

        return ReservationDtos.ReservationResponse.from(reservation);
    }

    private void validateTerm(LocalDateTime start, LocalDateTime end) {

        if (!start.isAfter(LocalDateTime.now(clock))) {
            throw new BusinessRuleException("Početak mora biti u budućnosti");
        }

        if (!end.isAfter(start)) {
            throw new BusinessRuleException("Kraj mora biti posle početka");
        }

        if (Duration.between(start, end).compareTo(properties.maxDuration()) > 0) {
            throw new BusinessRuleException(
                    "Rezervacija može trajati najviše " + properties.maxDuration().toHours() + " h");
        }
    }

    private Reservation load(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Rezervacija", id));
    }
}