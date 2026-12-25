package rs.reservations.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import rs.reservations.reservation.ReservationStatusChangedEvent;

/**
 * SA RabbitMQ-om (profil "rabbit"): poruke stižu iz reda "notifications.reservation-events".
 *
 * Ako handle() baci izuzetak, Spring pokušava ponovo (podešeno u application-rabbit.yml).
 * Kad se pokušaji potroše, poruka odlazi u dead letter red "...dlq" – ne gubi se,
 * i može se pregledati u RabbitMQ konzoli (http://localhost:15672).
 */
@Component
@Profile("rabbit")
public class RabbitNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(RabbitNotificationListener.class);

    private final NotificationService service;

    public RabbitNotificationListener(NotificationService service) {
        this.service = service;
    }

    @RabbitListener(queues = NotificationRabbitConfig.QUEUE)
    public void on(ReservationStatusChangedEvent event,
                   @Header(name = "X-Correlation-Id", required = false) String correlationId) {
        if (correlationId != null) MDC.put("cid", correlationId);
        try {
            log.info("← RabbitMQ rezervacija {} → {}", event.reservationId(), event.newStatus());
            service.handle(event, "RABBITMQ");
        } finally {
            MDC.remove("cid");
        }
    }
}
