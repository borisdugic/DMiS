package rs.reservations.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.reservation.ReservationStatusChangedEvent;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Pravi i "šalje" obaveštenje za jedan događaj.
 * Ne zna da li je događaj stigao lokalno ili kroz RabbitMQ – to odlučuju slušaoci.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    private final NotificationRepository repository;
    private final NotificationProperties properties;

    public NotificationService(NotificationRepository repository, NotificationProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public void handle(ReservationStatusChangedEvent event, String channel) {
        String status = event.newStatus().name();

        // Idempotentnost: RabbitMQ garantuje "bar jednom" (at-least-once) – ista poruka može stići dvaput.
        // Ako smo za ovu rezervaciju i ovaj status već poslali obaveštenje, ne šaljemo ponovo.
        if (repository.existsByReservationIdAndReservationStatus(event.reservationId(), status)) {
            log.info("Duplikat: obaveštenje za rezervaciju {} / {} je već poslato – preskačem",
                    event.reservationId(), status);
            return;
        }

        String fail = properties.simulateFailureFor();
        if (fail != null && !fail.isBlank() && event.userEmail().contains(fail)) {
            throw new IllegalStateException("Simulirana greška: email server ne odgovara (" + event.userEmail() + ")");
        }

        String subject = subjectFor(event);
        String body = "Poštovani/a " + event.userFullName() + ",\n\n"
                + subject + ": " + event.resourceName() + ", "
                + FMT.format(event.startTime()) + " – " + FMT.format(event.endTime()) + "."
                + (event.note() == null || event.note().isBlank() ? "" : "\nNapomena: " + event.note());

        repository.save(new Notification(event.reservationId(), status, event.userEmail(), subject, body, channel));
        log.info("EMAIL [{}] → {}: {}", channel, event.userEmail(), subject);
    }

    @Transactional(readOnly = true)
    public List<Notification> latest() {
        return repository.findTop50ByOrderByIdDesc();
    }

    private String subjectFor(ReservationStatusChangedEvent e) {
        return switch (e.newStatus()) {
            case PENDING -> "Zahtev za rezervaciju je primljen";
            case APPROVED -> "Rezervacija je odobrena";
            case REJECTED -> "Rezervacija je odbijena";
            case CANCELLED -> "Rezervacija je otkazana";
            case ACTIVE -> "Rezervacija počinje";
            case COMPLETED -> "Rezervacija je završena";
            case EXPIRED -> "Zahtev je istekao bez odobrenja";
        };
    }
}
