package rs.reservations.reservation.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogEventsRabbitConfig {

    public static final String QUEUE = "reservations.catalog-events";

    @Bean
    public TopicExchange catalogExchange() {
        return new TopicExchange(
                ResourceDeactivatedEvent.EXCHANGE, true, false);
    }

    @Bean
    public Queue catalogEventsQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding catalogEventsBinding(
            @Qualifier("catalogEventsQueue") Queue queue,
            @Qualifier("catalogExchange") TopicExchange exchange) {

        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(ResourceDeactivatedEvent.ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter =
                new Jackson2JsonMessageConverter(objectMapper);

        converter.setAlwaysConvertToInferredType(true);

        return converter;
    }
}