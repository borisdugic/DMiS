package projekat.klijenti;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.dto.PrijavaZaRasporedDTO;

import java.util.List;
import java.util.Map;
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
    public PodaciZaPrijavuDTO pronadjiPodatkeZaPrijavu(
            Long ispitId) {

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

    // Slanje prijava radi rasporedjivanja studenata po salama.
    public void rasporediStudente(
            Long ispitId,
            List<PrijavaZaRasporedDTO> prijave) {

        try {
            ispitCircuitBreaker.executeRunnable(() ->
                    ispitRestClient.post()
                            .uri("/interno/raspored/{ispitId}", ispitId)
                            .body(prijave)
                            .retrieve()
                            .toBodilessEntity()
            );

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );

        } catch (HttpClientErrorException.Conflict e) {

            throw new IllegalStateException(
                    "Rasporedjivanje studenata nije moguce."
            );
        }
    }

    // Preuzimanje naziva sala za prijavljene studente.
    public Map<Long, String> pronadjiNaziveSala(Long ispitId) {

        try {
            return ispitCircuitBreaker.executeSupplier(() ->
                    ispitRestClient.get()
                            .uri("/interno/raspored/{ispitId}", ispitId)
                            .retrieve()
                            .body(new ParameterizedTypeReference<
                                    Map<Long, String>>() {
                            })
            );

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Raspored nije pronadjen."
            );
        }
    }
}