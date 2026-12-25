package projekat.klijenti;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;
import projekat.dto.PodaciZaPrijavuDTO;

import java.util.NoSuchElementException;

@Component
public class IspitKlijent {

    private final RestClient ispitRestClient;

    public IspitKlijent(
            @Qualifier("ispitRestClient") RestClient ispitRestClient) {

        this.ispitRestClient = ispitRestClient;
    }

    // Preuzimanje podataka o ispitu iz exam-service mikroservisa.
    public PodaciZaPrijavuDTO pronadjiPodatkeZaPrijavu(Long ispitId) {

        try {
            return ispitRestClient.get()
                    .uri("/api/ispiti/{id}/podaci-za-prijavu", ispitId)
                    .retrieve()
                    .body(PodaciZaPrijavuDTO.class);

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Ispit nije pronadjen."
            );
        }
    }
}