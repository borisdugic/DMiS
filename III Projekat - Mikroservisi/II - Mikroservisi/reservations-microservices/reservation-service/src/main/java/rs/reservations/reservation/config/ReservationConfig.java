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
import java.time.Duration;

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
     * Circuit breaker za pozive katalogu:
     * ako od poslednjih 5 poziva (najmanje 3) pola padne, "osigurač iskače" na 20 s
     * i pozivi odmah dobijaju grešku, bez čekanja na katalog koji ne radi.
     * 404 (resurs ne postoji) nije kvar kataloga, pa se ne računa.
     */
    @Bean
    public CircuitBreaker catalogCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(5)
                .minimumNumberOfCalls(3)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(20))
                .permittedNumberOfCallsInHalfOpenState(1)
                .ignoreExceptions(NotFoundException.class)
                .build();
        CircuitBreaker circuitBreaker = CircuitBreaker.of("catalog", config);
        circuitBreaker.getEventPublisher()
                .onStateTransition(event -> log.warn("Circuit breaker 'catalog': {}", event.getStateTransition()));
        return circuitBreaker;
    }
}
