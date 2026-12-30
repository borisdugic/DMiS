package rs.reservations.reservation.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import rs.reservations.common.CorrelationIdFilter;
import rs.reservations.reservation.api.ReservationService;

@Component
public class CatalogEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(CatalogEventListener.class);

    private final ReservationService service;

    public CatalogEventListener(ReservationService service) {
        this.service = service;
    }

    @RabbitListener(queues = CatalogEventsRabbitConfig.QUEUE)
    public void on(
            ResourceDeactivatedEvent event,
            @Header(name = CorrelationIdFilter.HEADER, required = false)
            String correlationId) {

        if (correlationId != null) {
            MDC.put(CorrelationIdFilter.MDC_KEY, correlationId);
        }

        try {
            int cancelled =
                    service.cancelFutureReservations(event.resourceId());

            log.info("← catalog: resurs {} deaktiviran, otkazano rezervacija: {}",
                    event.resourceId(), cancelled);

        } finally {
            MDC.remove(CorrelationIdFilter.MDC_KEY);
        }
    }
}