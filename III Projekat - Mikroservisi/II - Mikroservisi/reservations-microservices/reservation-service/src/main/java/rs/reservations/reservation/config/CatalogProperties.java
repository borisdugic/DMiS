package rs.reservations.reservation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Gde je catalog-service i koliko dugo ga čekamo.
 * Na OpenShift-u baseUrl postaje ime servisa, npr. http://catalog-service:8080.
 */
@ConfigurationProperties("app.catalog")
public record CatalogProperties(
        @DefaultValue("http://localhost:8082") String baseUrl,
        @DefaultValue("2s") Duration connectTimeout,
        @DefaultValue("3s") Duration readTimeout,
        @DefaultValue CircuitBreakerSettings circuitBreaker) {

    public record CircuitBreakerSettings(
            @DefaultValue("5") int slidingWindowSize,
            @DefaultValue("3") int minimumNumberOfCalls,
            @DefaultValue("50") float failureRateThreshold,
            @DefaultValue("20s") Duration waitInOpenState) {
    }
}