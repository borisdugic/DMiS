package rs.reservations.reservation.internal.messaging;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import rs.reservations.reservation.ReservationStatusChangedEvent;

/**
 * Exchange ("poštanski sandučić") pravi strana koja objavljuje.
 * Redove (queue) prave strane koje slušaju – vidi modul notification.
 * Topic exchange rutira po šablonu ključa, npr. "reservation.status.#".
 */
@Configuration
@Profile("rabbit")
public class ReservationExchangeConfig {

    @Bean
    public TopicExchange reservationsExchange() {
        return new TopicExchange(ReservationStatusChangedEvent.EXCHANGE, true, false);
    }
}
