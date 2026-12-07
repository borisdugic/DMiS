package rs.reservations.reservation;

import java.time.LocalDateTime;

/**
 * Domenski događaj: "status rezervacije se promenio".
 *
 * Ovo je UGOVOR između modula reservation (objavljuje) i notification (sluša).
 * Događaj nosi sve podatke koji slušaocu trebaju (email, ime, termin...),
 * da slušalac ne bi morao da se vraća i pita modul reservation – to je ključno
 * kada u fazi 2 moduli postanu posebni servisi.
 *
 * Isti objekat putuje ili unutar aplikacije (ApplicationEventPublisher)
 * ili kroz RabbitMQ kao JSON (profil "rabbit").
 */
public record ReservationStatusChangedEvent(
        Long reservationId,
        Long resourceId,
        String resourceName,
        String userEmail,
        String userFullName,
        ReservationStatus previousStatus,
        ReservationStatus newStatus,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String note,
        LocalDateTime occurredAt) {

    /** RabbitMQ: topic exchange na koji se objavljuju događaji rezervacija. */
    public static final String EXCHANGE = "reservations.events";

    /** Routing key, npr. "reservation.status.approved". */
    public String routingKey() {
        return "reservation.status." + newStatus.name().toLowerCase();
    }
}
