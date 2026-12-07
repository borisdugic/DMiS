package rs.reservations.reservation;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Mašina stanja rezervacije. Svaki status zna u koje sledeće statuse sme da pređe.
 *
 *   PENDING ──► APPROVED ──► ACTIVE ──► COMPLETED
 *      │            │
 *      ├─► REJECTED └─► CANCELLED
 *      ├─► CANCELLED
 *      └─► EXPIRED   (niko nije odobrio do početka termina)
 */
public enum ReservationStatus {
    PENDING, APPROVED, REJECTED, CANCELLED, ACTIVE, COMPLETED, EXPIRED;

    private static final Map<ReservationStatus, Set<ReservationStatus>> ALLOWED = Map.of(
            PENDING, EnumSet.of(APPROVED, REJECTED, CANCELLED, EXPIRED),
            APPROVED, EnumSet.of(ACTIVE, CANCELLED),
            ACTIVE, EnumSet.of(COMPLETED),
            REJECTED, EnumSet.noneOf(ReservationStatus.class),
            CANCELLED, EnumSet.noneOf(ReservationStatus.class),
            COMPLETED, EnumSet.noneOf(ReservationStatus.class),
            EXPIRED, EnumSet.noneOf(ReservationStatus.class));

    /** Statusi u kojima rezervacija "drži" termin – drugi ne može da rezerviše isto vreme. */
    public static final Set<ReservationStatus> BLOCKING = EnumSet.of(PENDING, APPROVED, ACTIVE);

    public boolean canTransitionTo(ReservationStatus target) {
        return ALLOWED.get(this).contains(target);
    }

    public boolean isFinal() {
        return ALLOWED.get(this).isEmpty();
    }
}
