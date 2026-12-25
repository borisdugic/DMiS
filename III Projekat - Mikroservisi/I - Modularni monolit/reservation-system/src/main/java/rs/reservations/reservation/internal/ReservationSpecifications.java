package rs.reservations.reservation.internal;

import org.springframework.data.jpa.domain.Specification;
import rs.reservations.reservation.ReservationStatus;

import java.time.LocalDateTime;

final class ReservationSpecifications {

    private ReservationSpecifications() { }

    static Specification<Reservation> hasStatus(ReservationStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    static Specification<Reservation> forResource(Long resourceId) {
        return (root, query, cb) -> resourceId == null ? null : cb.equal(root.get("resourceId"), resourceId);
    }

    /** Rezervacije koje se završavaju posle "from". */
    static Specification<Reservation> endsAfter(LocalDateTime from) {
        return (root, query, cb) -> from == null ? null : cb.greaterThan(root.get("endTime"), from);
    }

    /** Rezervacije koje počinju pre "to". */
    static Specification<Reservation> startsBefore(LocalDateTime to) {
        return (root, query, cb) -> to == null ? null : cb.lessThan(root.get("startTime"), to);
    }
}
