package rs.reservations.shared;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Samo uz profil "rabbit": poruke se šalju kao JSON.
 * Spring Boot ovaj konverter automatski daje i RabbitTemplate-u i @RabbitListener-ima.
 */
@Configuration
@Profile("rabbit")
public class RabbitJsonConfig {

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
