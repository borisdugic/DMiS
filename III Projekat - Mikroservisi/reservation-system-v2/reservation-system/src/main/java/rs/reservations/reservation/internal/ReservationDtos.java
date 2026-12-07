package rs.reservations.reservation.internal;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import rs.reservations.reservation.ReservationStatus;

import java.time.LocalDateTime;

public final class ReservationDtos {

    private ReservationDtos() { }

    public record CreateReservationRequest(
            @NotNull(message = "Resurs je obavezan") Long resourceId,
            @NotNull(message = "Početak je obavezan") @Future(message = "Početak mora biti u budućnosti")
            LocalDateTime startTime,
            @NotNull(message = "Kraj je obavezan") LocalDateTime endTime,
            @Size(max = 500) String purpose) { }

    public record DecisionRequest(@Size(max = 500) String note) { }

    public record ReservationResponse(
            Long id,
            Long resourceId,
            String resourceName,
            String username,
            String userFullName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String purpose,
            ReservationStatus status,
            String decidedBy,
            String decisionNote,
            LocalDateTime createdAt,
            Long version) { }
}
