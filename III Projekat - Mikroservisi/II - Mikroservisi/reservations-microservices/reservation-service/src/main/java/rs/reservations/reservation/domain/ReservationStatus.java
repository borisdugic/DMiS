package rs.reservations.reservation.domain;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public enum ReservationStatus {
    PENDING, APPROVED, REJECTED, CANCELLED, ACTIVE, COMPLETED, EXPIRED;

    /** Statusi koji drže termin zauzetim. */
    public static final Set<ReservationStatus> BLOCKING = EnumSet.of(PENDING, APPROVED, ACTIVE);

    private static final Map<ReservationStatus, Set<ReservationStatus>> ALLOWED = Map.of(
            PENDING, EnumSet.of(APPROVED, REJECTED, CANCELLED, EXPIRED),
            APPROVED, EnumSet.of(ACTIVE, CANCELLED),
            ACTIVE, EnumSet.of(COMPLETED));

    public boolean canTransitionTo(ReservationStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }

    public boolean isFinal() {
        return !ALLOWED.containsKey(this);
    }
}
