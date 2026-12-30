package rs.reservations.statistics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import rs.reservations.common.CorrelationIdFilter;

@Component
public class StatisticsListener {

    private static final Logger log =
            LoggerFactory.getLogger(StatisticsListener.class);

    private final ReservationStatistics statistics;

    public StatisticsListener(ReservationStatistics statistics) {
        this.statistics = statistics;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void on(
            ReservationStatusChangedEvent event,
            @Header(name = CorrelationIdFilter.HEADER, required = false)
            String correlationId) {

        if (correlationId != null) {
            MDC.put(CorrelationIdFilter.MDC_KEY, correlationId);
        }

        try {
            statistics.increment(event.newStatus());

            log.info("Statistika: rezervacija {} -> {}",
                    event.reservationId(), event.newStatus());
        } finally {
            MDC.remove(CorrelationIdFilter.MDC_KEY);
        }
    }
}