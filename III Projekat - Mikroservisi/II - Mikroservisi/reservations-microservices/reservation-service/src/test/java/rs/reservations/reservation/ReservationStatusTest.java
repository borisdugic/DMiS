package rs.reservations.reservation;

import org.junit.jupiter.api.Test;
import rs.reservations.reservation.domain.ReservationStatus;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationStatusTest {

    @Test
    void pendingCanBeApprovedRejectedCancelledOrExpired() {
        assertThat(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.APPROVED)).isTrue();
        assertThat(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.REJECTED)).isTrue();
        assertThat(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.CANCELLED)).isTrue();
        assertThat(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.EXPIRED)).isTrue();
    }

    @Test
    void finalStatusesCannotChange() {
        assertThat(ReservationStatus.REJECTED.isFinal()).isTrue();
        assertThat(ReservationStatus.COMPLETED.canTransitionTo(ReservationStatus.ACTIVE)).isFalse();
    }

    @Test
    void approvedCannotGoBackToPending() {
        assertThat(ReservationStatus.APPROVED.canTransitionTo(ReservationStatus.PENDING)).isFalse();
    }
}
