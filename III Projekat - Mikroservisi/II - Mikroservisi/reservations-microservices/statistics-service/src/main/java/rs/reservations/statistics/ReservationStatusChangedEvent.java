package rs.reservations.statistics;

public record ReservationStatusChangedEvent(
        Long reservationId,
        String newStatus) {
}