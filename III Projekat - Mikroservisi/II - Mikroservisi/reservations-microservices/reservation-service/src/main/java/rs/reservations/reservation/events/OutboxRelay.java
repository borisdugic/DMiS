package rs.reservations.reservation.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import rs.reservations.common.CorrelationIdFilter;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Svake sekunde šalje neposlate događaje iz outbox tabele u RabbitMQ.
 * Garancija je "najmanje jednom" (at-least-once): ako servis padne posle slanja a pre upisa sent_at,
 * poruka će biti poslata ponovo – zato je potrošač (notification-service) idempotentan.
 */
@Component
@ConditionalOnProperty(name = "app.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxEventRepository outbox;
    private final RabbitTemplate rabbitTemplate;
    private final Clock clock;

    public OutboxRelay(OutboxEventRepository outbox, RabbitTemplate rabbitTemplate, Clock clock) {
        this.outbox = outbox;
        this.rabbitTemplate = rabbitTemplate;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${app.outbox.delay-ms:1000}")
    @Transactional
    public void publishPending() {
        List<OutboxEvent> pending = outbox.findTop50BySentAtIsNullOrderByIdAsc();
        for (OutboxEvent event : pending) {
            if (event.getCorrelationId() != null) {
                MDC.put(CorrelationIdFilter.MDC_KEY, event.getCorrelationId());
            }
            try {
                MessageProperties properties = new MessageProperties();
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setContentEncoding(StandardCharsets.UTF_8.name());
                if (event.getCorrelationId() != null) {
                    properties.setHeader(CorrelationIdFilter.HEADER, event.getCorrelationId());
                }
                Message message = new Message(event.getPayload().getBytes(StandardCharsets.UTF_8), properties);
                rabbitTemplate.send(ReservationStatusChangedEvent.EXCHANGE, event.getRoutingKey(), message);
                event.markSent(LocalDateTime.now(clock));
                log.info("→ RabbitMQ [{}] rezervacija {} (outbox #{})",
                        event.getRoutingKey(), event.getAggregateId(), event.getId());
            } catch (AmqpException e) {
                log.warn("RabbitMQ nije dostupan, outbox #{} ostaje za sledeći pokušaj: {}", event.getId(), e.getMessage());
                break;
            } finally {
                MDC.remove(CorrelationIdFilter.MDC_KEY);
            }
        }
    }
}
