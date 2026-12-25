package projekat.klijenti;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import projekat.dto.StudentOdgovorDTO;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

@Component
public class StudentKlijent {

    private final RestClient studentRestClient;

    public StudentKlijent(
            @Qualifier("studentRestClient") RestClient studentRestClient) {

        this.studentRestClient = studentRestClient;
    }

    // Preuzimanje podataka o studentu iz student-service mikroservisa.
    public StudentOdgovorDTO pronadjiStudenta(Long studentId) {

        try {
            return studentRestClient.get()
                    .uri("/api/studenti/{id}", studentId)
                    .retrieve()
                    .body(StudentOdgovorDTO.class);

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );
        }
    }

    // Slanje zahteva za zaduzivanje studentskog racuna.
    public StudentOdgovorDTO zaduziRacun(
            Long studentId, BigDecimal iznos) {

        try {
            return studentRestClient.post()
                    .uri("/interno/racuni/{studentId}/zaduzenje", studentId)
                    .body(iznos)
                    .retrieve()
                    .body(StudentOdgovorDTO.class);

        } catch (HttpClientErrorException.NotFound e) {

            throw new NoSuchElementException(
                    "Student nije pronadjen."
            );

        } catch (HttpClientErrorException.Conflict e) {

            throw new IllegalStateException(
                    "Student nema dovoljno sredstava na racunu."
            );
        }
    }
}