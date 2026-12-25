package rs.reservations.reservation.internal.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import rs.reservations.reservation.ReservationStatusChangedEvent;

/**
 * Samo uz profil "rabbit": prosleđuje domenske događaje u RabbitMQ.
 *
 * VAŽNO – AFTER_COMMIT: poruka se šalje tek kada je transakcija u bazi uspešno završena.
 * Da šaljemo odmah, a baza onda uradi rollback, korisnik bi dobio email
 * o rezervaciji koja ne postoji.
 *
 * Preostali rizik: baza je commit-ovala, a RabbitMQ baš tada ne radi → poruka se gubi.
 * Rešenje za to je "outbox" obrazac (faza 2).
 */
@Component
@Profile("rabbit")
public class RabbitReservationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitReservationEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public RabbitReservationEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(ReservationStatusChangedEvent event) {
        String cid = MDC.get("cid");
        try {
            rabbitTemplate.convertAndSend(ReservationStatusChangedEvent.EXCHANGE, event.routingKey(), event, message -> {
                if (cid != null) message.getMessageProperties().setHeader("X-Correlation-Id", cid);
                return message;
            });
            log.info("→ RabbitMQ [{}] rezervacija {}", event.routingKey(), event.reservationId());
        } catch (Exception e) {
            log.error("Slanje u RabbitMQ nije uspelo za rezervaciju {} – poruka je izgubljena (vidi: outbox)",
                    event.reservationId(), e);
        }
    }

}
