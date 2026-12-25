package rs.reservations.notification.internal;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import rs.reservations.reservation.ReservationStatusChangedEvent;

/**
 * Topologija na strani modula notification (samo profil "rabbit"):
 *
 *   exchange "reservations.events" (topic)
 *        │  ključ "reservation.status.#"  (# = bilo šta posle)
 *        ▼
 *   red "notifications.reservation-events"  ──(posle neuspelih pokušaja)──►  DLX "notifications.dlx"
 *                                                                               ▼
 *                                                          red "notifications.reservation-events.dlq"
 */
@Configuration
@Profile("rabbit")
public class NotificationRabbitConfig {

    public static final String QUEUE = "notifications.reservation-events";
    public static final String DLX = "notifications.dlx";
    public static final String DLQ = QUEUE + ".dlq";

    @Bean
    public Queue notificationsQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    @Bean
    public TopicExchange notificationsSourceExchange() {
        // Isti exchange deklariše i modul reservation; deklaracija je idempotentna.
        return new TopicExchange(ReservationStatusChangedEvent.EXCHANGE, true, false);
    }

    @Bean
    public Binding notificationsBinding() {
        return BindingBuilder.bind(notificationsQueue()).to(notificationsSourceExchange()).with("reservation.status.#");
    }

    @Bean
    public DirectExchange notificationsDeadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    public Queue notificationsDeadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding notificationsDeadLetterBinding() {
        return BindingBuilder.bind(notificationsDeadLetterQueue()).to(notificationsDeadLetterExchange()).with(DLQ);
    }
}
