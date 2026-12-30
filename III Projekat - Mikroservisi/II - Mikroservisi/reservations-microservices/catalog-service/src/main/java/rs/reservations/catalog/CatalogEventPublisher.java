package rs.reservations.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import rs.reservations.common.CorrelationIdFilter;

@Component
public class CatalogEventPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(CatalogEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public CatalogEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(ResourceDeactivatedEvent event) {

        String correlationId = CorrelationIdFilter.current();

        rabbitTemplate.convertAndSend(
                ResourceDeactivatedEvent.EXCHANGE,
                ResourceDeactivatedEvent.ROUTING_KEY,
                event,
                message -> {
                    if (correlationId != null) {
                        message.getMessageProperties().setHeader(
                                CorrelationIdFilter.HEADER, correlationId);
                    }
                    return message;
                });

        log.info("→ RabbitMQ [{}] resurs {}",
                ResourceDeactivatedEvent.ROUTING_KEY,
                event.resourceId());
    }
}