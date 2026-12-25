package projekat.klijenti;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import projekat.dto.StudentOdgovorDTO;
import projekat.dto.ZaduzenjeZahtevDTO;

import java.util.NoSuchElementException;

@Component
public class StudentKlijent {

    private final RestClient studentRestClient;
    private final CircuitBreaker studentCircuitBreaker;

    public StudentKlijent(
            @Qualifier("studentRestClient")
            RestClient studentRestClient,
            @Qualifier("studentCircuitBreaker")
            CircuitBreaker studentCircuitBreaker) {

        this.studentRestClient = studentRestClient;
        this.studentCircuitBreaker = studentCircuitBreaker;
    }

    // Preuzimanje podataka o studentu uz Circuit Breaker zastitu.
    public StudentOdgovorDTO pronadjiStudenta(Long studentId) {

        try {
            return studentCircuitBreaker.executeSupplier(() ->
                    studentRestClient.get()
                            .uri("/api/studenti/{id}", studentId)
                            .retrieve()
                            .body(StudentOdgovorDTO.class)
            );

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );
        }
    }

    // Slanje zahteva za zaduzivanje studentskog racuna.
    public StudentOdgovorDTO zaduziRacun(
            Long studentId, ZaduzenjeZahtevDTO zahtev) {

        try {
            return studentCircuitBreaker.executeSupplier(() ->
                    studentRestClient.post()
                            .uri("/interno/racuni/{studentId}/zaduzenje",
                                    studentId)
                            .body(zahtev)
                            .retrieve()
                            .body(StudentOdgovorDTO.class)
            );

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );

        } catch (HttpClientErrorException.Conflict e) {

            throw new IllegalStateException(
                    "Zaduzenje nije moguce. Proverite stanje racuna i operaciju."
            );
        }
    }
}