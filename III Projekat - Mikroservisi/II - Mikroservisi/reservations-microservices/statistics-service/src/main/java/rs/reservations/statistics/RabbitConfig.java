package rs.reservations.statistics;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "reservations.events";
    public static final String QUEUE = "statistics.reservation-events";

    @Bean
    public TopicExchange reservationsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue statisticsQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding statisticsBinding(
            Queue statisticsQueue,
            TopicExchange reservationsExchange) {

        return BindingBuilder.bind(statisticsQueue)
                .to(reservationsExchange)
                .with("reservation.status.#");
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter =
                new Jackson2JsonMessageConverter(objectMapper);

        converter.setAlwaysConvertToInferredType(true);

        return converter;
    }
}