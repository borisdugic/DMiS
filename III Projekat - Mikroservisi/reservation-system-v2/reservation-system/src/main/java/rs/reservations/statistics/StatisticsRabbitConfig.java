package rs.reservations.statistics;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("rabbit")
public class StatisticsRabbitConfig {

    public static final String QUEUE =
            "statistics.reservation-events";

    // Vežba 9 - Kreiranje trajnog reda za statistiku.
    @Bean
    public Queue statisticsQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    // Vežba 9 - Povezivanje reda sa postojećim exchange-om.
    @Bean
    public Binding statisticsBinding() {
        return BindingBuilder
                .bind(statisticsQueue())
                .to(new TopicExchange("reservations.events"))
                .with("reservation.status.#");
    }
}