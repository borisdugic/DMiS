package rs.reservations.reservation.events;

import java.time.LocalDateTime;

/**
 * Događaj koji reservation-service objavljuje na RabbitMQ.
 * Ovo je UGOVOR sa drugim servisima: polja se smeju dodavati, ali ne brisati ni preimenovati.
 * notification-service ima SVOJU kopiju ovog record-a – servisi ne dele Java klase, nego JSON.
 */
public record ReservationStatusChangedEvent(
        Long reservationId,
        Long resourceId,
        String resourceName,
        Long userId,
        String userEmail,
        String userFullName,
        String previousStatus,
        String newStatus,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String note,
        LocalDateTime occurredAt,
        String resourceLocation) {

    public static final String EXCHANGE = "reservations.events";

    public String routingKey() {
        return "reservation.status." + newStatus.toLowerCase();
    }
}