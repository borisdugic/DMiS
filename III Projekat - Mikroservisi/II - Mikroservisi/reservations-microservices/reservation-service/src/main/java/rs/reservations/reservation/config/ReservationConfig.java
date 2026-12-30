package rs.reservations.reservation.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import rs.reservations.common.NotFoundException;
import rs.reservations.reservation.events.ReservationStatusChangedEvent;

import java.time.Clock;

@Configuration
public class ReservationConfig {

    private static final Logger log = LoggerFactory.getLogger(ReservationConfig.class);

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /** Exchange na koji šaljemo događaje (topic: routing key reservation.status.<status>). */
    @Bean
    public TopicExchange reservationsExchange() {
        return new TopicExchange(ReservationStatusChangedEvent.EXCHANGE, true, false);
    }

    /**
     * Circuit breaker za pozive katalogu.
     * Parametri se čitaju iz konfiguracije.
     * 404 (resurs ne postoji) nije kvar kataloga, pa se ne računa.
     */
    @Bean
    public CircuitBreaker catalogCircuitBreaker(CatalogProperties properties) {
        CatalogProperties.CircuitBreakerSettings settings = properties.circuitBreaker();

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(settings.slidingWindowSize())
                .minimumNumberOfCalls(settings.minimumNumberOfCalls())
                .failureRateThreshold(settings.failureRateThreshold())
                .waitDurationInOpenState(settings.waitInOpenState())
                .permittedNumberOfCallsInHalfOpenState(1)
                .ignoreExceptions(NotFoundException.class)
                .build();

        CircuitBreaker circuitBreaker = CircuitBreaker.of("catalog", config);
        circuitBreaker.getEventPublisher()
                .onStateTransition(event -> log.warn("Circuit breaker 'catalog': {}", event.getStateTransition()));

        return circuitBreaker;
    }
}