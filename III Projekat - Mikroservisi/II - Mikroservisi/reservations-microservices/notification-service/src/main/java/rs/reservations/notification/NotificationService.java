package rs.reservations.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final NotificationRepository repository;
    private final NotificationProperties properties;

    public NotificationService(NotificationRepository repository, NotificationProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    /**
     * Idempotentno: ista poruka obrađena dvaput (npr. outbox je poslao ponovo) pravi samo jedno obaveštenje.
     */
    @Transactional
    public void handle(ReservationStatusChangedEvent event) {
        if (repository.existsByReservationIdAndReservationStatus(event.reservationId(), event.newStatus())) {
            log.info("Duplikat: obaveštenje za rezervaciju {} / {} je već poslato – preskačem",
                    event.reservationId(), event.newStatus());
            return;
        }

        String failFor = properties.simulateFailureFor();
        if (!failFor.isBlank() && event.userEmail() != null && event.userEmail().contains(failFor)) {
            throw new IllegalStateException("Simulirana greška: email server ne odgovara (" + event.userEmail() + ")");
        }

        String subject = subjectFor(event.newStatus());

        String body = "Poštovani/a " + event.userFullName() + ",\n\n"
                + subject + ": " + event.resourceName() + ", "
                + FMT.format(event.startTime()) + " – " + FMT.format(event.endTime()) + "."
                + (event.resourceLocation() == null || event.resourceLocation().isBlank()
                ? "" : "\nLokacija: " + event.resourceLocation())
                + (event.note() == null || event.note().isBlank() ? "" : "\nNapomena: " + event.note());

        repository.save(new Notification(event.reservationId(), event.newStatus(), event.userEmail(), subject, body,
                properties.channel()));

        log.info("EMAIL [{}] → {}: {}", properties.channel(), event.userEmail(), subject);
    }

    static String subjectFor(String status) {
        return switch (status) {
            case "PENDING" -> "Rezervacija je primljena i čeka odobrenje";
            case "APPROVED" -> "Rezervacija je odobrena";
            case "REJECTED" -> "Rezervacija je odbijena";
            case "CANCELLED" -> "Rezervacija je otkazana";
            case "EXPIRED" -> "Rezervacija je istekla bez odobrenja";
            case "ACTIVE" -> "Rezervacija je počela";
            case "COMPLETED" -> "Rezervacija je završena";
            default -> "Promena statusa rezervacije: " + status;
        };
    }
}