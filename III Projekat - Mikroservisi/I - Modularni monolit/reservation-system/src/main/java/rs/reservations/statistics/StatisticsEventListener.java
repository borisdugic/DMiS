package rs.reservations.statistics;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import rs.reservations.reservation.ReservationStatusChangedEvent;

@Component
@Profile("!rabbit")
public class StatisticsEventListener {

    private final ReservationStatistics statistics;

    public StatisticsEventListener(ReservationStatistics statistics) {
        this.statistics = statistics;
    }

    // Vežba 8 - Evidentiranje događaja promene statusa rezervacije.
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onReservationStatusChanged(ReservationStatusChangedEvent event) {
        statistics.record(event);
    }
}