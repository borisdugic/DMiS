package rs.reservations.reservation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static rs.reservations.reservation.ReservationStatus.*;

/** Čist unit test: bez Spring-a, bez baze – traje milisekunde. */
class ReservationStatusTest {

    @Test
    void pendingCanBeApprovedRejectedCancelledOrExpired() {
        assertThat(PENDING.canTransitionTo(APPROVED)).isTrue();
        assertThat(PENDING.canTransitionTo(REJECTED)).isTrue();
        assertThat(PENDING.canTransitionTo(CANCELLED)).isTrue();
        assertThat(PENDING.canTransitionTo(EXPIRED)).isTrue();
    }

    @Test
    void pendingCannotJumpToActive() {
        assertThat(PENDING.canTransitionTo(ACTIVE)).isFalse();
    }

    @Test
    void finalStatusesHaveNoWayOut() {
        for (ReservationStatus s : new ReservationStatus[]{REJECTED, CANCELLED, COMPLETED, EXPIRED}) {
            assertThat(s.isFinal()).as(s.name()).isTrue();
            assertThat(s.canTransitionTo(PENDING)).isFalse();
        }
    }

    @Test
    void activeCannotBeCancelled() {
        assertThat(ACTIVE.canTransitionTo(CANCELLED)).isFalse();
    }
}
