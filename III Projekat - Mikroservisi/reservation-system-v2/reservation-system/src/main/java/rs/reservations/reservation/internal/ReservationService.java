package rs.reservations.reservation.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.catalog.CatalogApi;
import rs.reservations.catalog.CatalogApi.ResourceSummary;
import rs.reservations.reservation.ReservationStatus;
import rs.reservations.reservation.ReservationStatusChangedEvent;
import rs.reservations.reservation.internal.ReservationDtos.CreateReservationRequest;
import rs.reservations.reservation.internal.ReservationDtos.ReservationResponse;
import rs.reservations.reservation.internal.ReservationRepository.ReservationSlot;
import rs.reservations.shared.Exceptions.BusinessRuleException;
import rs.reservations.shared.Exceptions.NotFoundException;
import rs.reservations.shared.PageResponse;
import rs.reservations.user.UserApi;
import rs.reservations.user.UserApi.Role;
import rs.reservations.user.UserApi.UserSummary;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static rs.reservations.reservation.internal.ReservationSpecifications.*;
//import org.springframework.beans.factory.annotation.Autowired;

/**
 * Srce modula: pravila rezervisanja.
 *
 * Za svaku promenu statusa objavljuje ReservationStatusChangedEvent.
 * Servis NE ZNA ko sluša događaj (obaveštenja, RabbitMQ, statistika...) – to je labava veza.
 */
@Service
@Transactional(readOnly = true)
public class ReservationService {
    // @Autowired
    // private rs.reservations.catalog.internal.ResourceRepository resourceRepository;

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository repository;
    private final CatalogApi catalogApi;
    private final UserApi userApi;
    private final ApplicationEventPublisher events;
    private final ReservationMapper mapper;
    private final ReservationProperties properties;
    private final Clock clock;

    public ReservationService(ReservationRepository repository, CatalogApi catalogApi, UserApi userApi,
                              ApplicationEventPublisher events, ReservationMapper mapper,
                              ReservationProperties properties, Clock clock) {
        this.repository = repository;
        this.catalogApi = catalogApi;
        this.userApi = userApi;
        this.events = events;
        this.mapper = mapper;
        this.properties = properties;
        this.clock = clock;
    }

    // ------------------------------------------------------------------ komande

    @Transactional
    public ReservationResponse create(CreateReservationRequest request) {
        UserSummary user = userApi.currentUser();
        LocalDateTime now = LocalDateTime.now(clock);
        validateTerm(request.startTime(), request.endTime(), now);

        long active = repository.countByUserIdAndStatusIn(user.id(), ReservationStatus.BLOCKING);
        if (active >= properties.maxActivePerUser()) {
            throw new BusinessRuleException("Već imate " + active + " aktivnih rezervacija (najviše "
                    + properties.maxActivePerUser() + ")");
        }

        // Zaključava red resursa do kraja transakcije: drugi zahtev za ISTI resurs čeka ovde,
        // pa provera preklapanja ispod ne može da "promaši" istovremenu rezervaciju.
        ResourceSummary resource = catalogApi.lockActiveResource(request.resourceId());

        if (repository.existsOverlapping(resource.id(), request.startTime(), request.endTime(),
                ReservationStatus.BLOCKING)) {
            throw new BusinessRuleException("Resurs '" + resource.name() + "' je već rezervisan u tom terminu");
        }

        Reservation reservation = repository.save(
                Reservation.create(resource, user, request.startTime(), request.endTime(), request.purpose()));
        log.info("Kreirana rezervacija {} za resurs {} ({} – {})", reservation.getId(), resource.name(),
                request.startTime(), request.endTime());
        publish(reservation, null);
        return mapper.toResponse(reservation);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ReservationResponse approve(Long id, String note) {
        return decide(id, ReservationStatus.APPROVED, note);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public ReservationResponse reject(Long id, String note) {
        return decide(id, ReservationStatus.REJECTED, note);
    }

    @Transactional
    public ReservationResponse cancel(Long id) {
        UserSummary user = userApi.currentUser();
        Reservation r = get(id);
        if (!r.isOwnedBy(user.id()) && !user.hasRole(Role.ADMIN)) {
            throw new AccessDeniedException("Možete otkazati samo svoje rezervacije");
        }
        ReservationStatus previous = r.transitionTo(ReservationStatus.CANCELLED);
        r.recordDecision(user.username(), null);
        publish(r, previous);
        return mapper.toResponse(r);
    }

    private ReservationResponse decide(Long id, ReservationStatus target, String note) {
        UserSummary approver = userApi.currentUser();
        Reservation r = get(id);
        if (r.isOwnedBy(approver.id())) {
            throw new BusinessRuleException("Ne možete odlučivati o sopstvenoj rezervaciji");
        }
        ReservationStatus previous = r.transitionTo(target);   // čuva pravila mašine stanja
        r.recordDecision(approver.username(), note);
        publish(r, previous);
        return mapper.toResponse(r);
        // Nema save(): r je učitan u ovoj transakciji, Hibernate sam upisuje izmene (dirty checking).
    }

    /**
     * Poziva ga zakazani posao (ReservationScheduler). Pomera rezervacije kroz vreme:
     * PENDING kojima je počeo termin → EXPIRED, APPROVED → ACTIVE, ACTIVE kojima je prošao kraj → COMPLETED.
     */
    @Transactional
    public int processTimeBasedTransitions() {
        LocalDateTime now = LocalDateTime.now(clock);
        int changed = 0;
        changed += moveAll(repository.findByStatusAndStartTimeLessThanEqual(ReservationStatus.PENDING, now),
                ReservationStatus.EXPIRED);
        changed += moveAll(repository.findByStatusAndStartTimeLessThanEqual(ReservationStatus.APPROVED, now),
                ReservationStatus.ACTIVE);
        changed += moveAll(repository.findByStatusAndEndTimeLessThanEqual(ReservationStatus.ACTIVE, now),
                ReservationStatus.COMPLETED);
        return changed;
    }

    private int moveAll(List<Reservation> reservations, ReservationStatus target) {
        for (Reservation r : reservations) {
            ReservationStatus previous = r.transitionTo(target);
            publish(r, previous);
        }
        return reservations.size();
    }

    // ------------------------------------------------------------------ upiti

    // Vežba 7 – Pronalaženje slobodnih resursa u zadatom terminu.
    public List<ResourceSummary> findAvailableResources(
            Long categoryId, LocalDateTime from, LocalDateTime to) {

        if (!to.isAfter(from)) {
            throw new BusinessRuleException("Kraj mora biti posle početka");
        }

        return catalogApi.findActiveResources(categoryId)
                .stream()
                .filter(resource -> !repository.existsOverlapping(
                        resource.id(), from, to, ReservationStatus.BLOCKING))
                .toList();
    }

    public ReservationResponse findById(Long id) {
        UserSummary user = userApi.currentUser();
        Reservation r = get(id);
        if (!r.isOwnedBy(user.id()) && user.hasRole(Role.USER)) {
            throw new AccessDeniedException("Možete videti samo svoje rezervacije");
        }
        return mapper.toResponse(r);
    }

    public List<ReservationResponse> findMine() {
        UserSummary user = userApi.currentUser();
        return repository.findByUserIdOrderByStartTimeDesc(user.id()).stream().map(mapper::toResponse).toList();
    }

    @PreAuthorize("hasAnyRole('APPROVER', 'ADMIN')")
    public PageResponse<ReservationResponse> search(ReservationStatus status, Long resourceId,
                                                    LocalDateTime from, LocalDateTime to, Pageable pageable) {
        Specification<Reservation> spec = Specification.allOf(
                hasStatus(status), forResource(resourceId), endsAfter(from), startsBefore(to));
        return PageResponse.of(repository.findAll(spec, pageable).map(mapper::toResponse));
    }

    /** Zauzeti termini resursa od sada nadalje – čitaju se samo potrebne kolone (projekcija). */
    public List<ReservationSlot> occupiedSlots(Long resourceId) {
        catalogApi.getResource(resourceId); // 404 ako resurs ne postoji (iz keša)
        return repository.findByResourceIdAndStatusInAndEndTimeAfterOrderByStartTime(
                resourceId, ReservationStatus.BLOCKING, LocalDateTime.now(clock));
    }

    // ------------------------------------------------------------------ pomoćne

    private void validateTerm(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (!start.isAfter(now)) {
            throw new BusinessRuleException("Početak mora biti u budućnosti");
        }

        if (!end.isAfter(start)) {
            throw new BusinessRuleException("Kraj mora biti posle početka");
        }

        if (Duration.between(start, end).compareTo(properties.maxDuration()) > 0) {
            throw new BusinessRuleException("Rezervacija može trajati najviše " + properties.maxDuration().toHours() + " h");
        }

        // Vežba 6 – Provera minimalnog trajanja rezervacije.
        if (Duration.between(start, end).compareTo(properties.minDuration()) < 0) {
            throw new BusinessRuleException("Rezervacija mora trajati najmanje " + properties.minDuration().toMinutes() + " min");
        }
    }

    private Reservation get(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Rezervacija", id));
    }

    private void publish(Reservation r, ReservationStatus previous) {
        events.publishEvent(new ReservationStatusChangedEvent(
                r.getId(), r.getResourceId(), r.getResourceName(), r.getUserEmail(), r.getUserFullName(),
                previous, r.getStatus(), r.getStartTime(), r.getEndTime(), r.getDecisionNote(),
                LocalDateTime.now(clock)));
    }
}