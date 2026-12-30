package rs.reservations.notification;

import java.time.LocalDateTime;

/**
 * SOPSTVENA kopija ugovora iz reservation-service-a.
 * Statusi su ovde obični String-ovi: ovom servisu ne treba enum drugog servisa.
 * Ako reservation-service doda novo polje, ovaj servis ga jednostavno ignoriše.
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
}