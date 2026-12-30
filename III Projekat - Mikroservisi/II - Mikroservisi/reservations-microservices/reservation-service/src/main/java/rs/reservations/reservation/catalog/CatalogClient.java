package rs.reservations.reservation.catalog;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import rs.reservations.common.CorrelationIdFilter;
import rs.reservations.common.NotFoundException;
import rs.reservations.common.ServiceUnavailableException;
import rs.reservations.reservation.config.CatalogProperties;

/**
 * Sinhroni REST poziv drugom servisu: GET /api/v1/resources/{id} na catalog-service.
 * Prosleđuje korisnikov token i correlation id, ima timeout i circuit breaker.
 */
@Component
public class CatalogClient {

    private static final Logger log = LoggerFactory.getLogger(CatalogClient.class);

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    public CatalogClient(RestClient.Builder builder, CatalogProperties properties, CircuitBreaker catalogCircuitBreaker) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) properties.connectTimeout().toMillis());
        requestFactory.setReadTimeout((int) properties.readTimeout().toMillis());
        this.restClient = builder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
        this.circuitBreaker = catalogCircuitBreaker;
    }

    public ResourceInfo getResource(Long resourceId, String bearerToken) {
        String cid = CorrelationIdFilter.current();
        try {
            return circuitBreaker.executeSupplier(() -> {
                log.info("→ catalog-service GET /api/v1/resources/{}", resourceId);
                return restClient.get()
                        .uri("/api/v1/resources/{id}", resourceId)
                        .headers(h -> {
                            h.set(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken);
                            if (cid != null) {
                                h.set(CorrelationIdFilter.HEADER, cid);
                            }
                        })
                        .retrieve()
                        .onStatus(status -> status.value() == 404, (request, response) -> {
                            throw new NotFoundException("Resurs", resourceId);
                        })
                        .body(ResourceInfo.class);
            });
        } catch (NotFoundException e) {
            throw e;
        } catch (CallNotPermittedException e) {
            throw new ServiceUnavailableException("Katalog je privremeno isključen (circuit breaker je otvoren) – pokušajte kasnije");
        } catch (RestClientException e) {
            log.warn("catalog-service nije odgovorio: {}", e.getMessage());
            throw new ServiceUnavailableException("Katalog trenutno nije dostupan – pokušajte kasnije");
        }
    }
}
