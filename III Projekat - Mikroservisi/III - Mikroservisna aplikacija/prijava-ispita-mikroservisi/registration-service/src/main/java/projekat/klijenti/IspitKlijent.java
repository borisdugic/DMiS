package projekat.klijenti;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import projekat.dto.PodaciZaPrijavuDTO;

import java.util.NoSuchElementException;

@Component
public class IspitKlijent {

    private final RestClient ispitRestClient;
    private final CircuitBreaker ispitCircuitBreaker;

    public IspitKlijent(
            @Qualifier("ispitRestClient")
            RestClient ispitRestClient,
            @Qualifier("ispitCircuitBreaker")
            CircuitBreaker ispitCircuitBreaker) {

        this.ispitRestClient = ispitRestClient;
        this.ispitCircuitBreaker = ispitCircuitBreaker;
    }

    // Preuzimanje podataka o ispitu uz Circuit Breaker zastitu.
    public PodaciZaPrijavuDTO pronadjiPodatkeZaPrijavu(Long ispitId) {

        try {
            return ispitCircuitBreaker.executeSupplier(() ->
                    ispitRestClient.get()
                            .uri("/api/ispiti/{id}/podaci-za-prijavu",
                                    ispitId)
                            .retrieve()
                            .body(PodaciZaPrijavuDTO.class)
            );

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );
        }
    }
}