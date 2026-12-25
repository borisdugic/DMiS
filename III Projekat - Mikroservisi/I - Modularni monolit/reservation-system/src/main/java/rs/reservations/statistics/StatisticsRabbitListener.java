package rs.reservations.statistics;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import rs.reservations.reservation.ReservationStatusChangedEvent;

@Component
@Profile("rabbit")
public class StatisticsRabbitListener {

    private final ReservationStatistics statistics;

    public StatisticsRabbitListener(ReservationStatistics statistics) {
        this.statistics = statistics;
    }

    // Vežba 9 - Prijem događaja preko RabbitMQ reda za statistiku.
    @RabbitListener(queues = StatisticsRabbitConfig.QUEUE)
    public void onReservationStatusChanged(ReservationStatusChangedEvent event) {
        statistics.record(event);
    }
}