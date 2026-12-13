package projekat.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.sql.SQLException;
import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Obrada neispravnih ulaznih podataka.
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail obradiNeispravnePodatke(
            IllegalArgumentException e) {

        return kreirajProblem(
                HttpStatus.BAD_REQUEST,
                e.getMessage()
        );
    }

    // Obrada gresaka Bean Validation validacije.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail obradiValidaciju(
            MethodArgumentNotValidException e) {

        String poruka = "Podaci zahteva nisu ispravni.";

        if (e.getBindingResult().getFieldError() != null) {

            poruka = e.getBindingResult()
                    .getFieldError()
                    .getDefaultMessage();
        }

        return kreirajProblem(
                HttpStatus.BAD_REQUEST,
                poruka
        );
    }

    // Obrada neispravnog JSON zahteva.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail obradiNeispravanJson(
            HttpMessageNotReadableException e) {

        return kreirajProblem(
                HttpStatus.BAD_REQUEST,
                "JSON zahtev nije ispravan."
        );
    }

    // Obrada neispravnog tipa parametra zahteva.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail obradiNeispravanParametar(
            MethodArgumentTypeMismatchException e) {

        return kreirajProblem(
                HttpStatus.BAD_REQUEST,
                "Parametar " + e.getName() + " nije ispravan."
        );
    }

    // Obrada nepostojeceg resursa.
    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail obradiNepostojeciResurs(
            NoSuchElementException e) {

        return kreirajProblem(
                HttpStatus.NOT_FOUND,
                e.getMessage()
        );
    }

    // Obrada konflikata poslovnih pravila.
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail obradiPoslovniKonflikt(
            IllegalStateException e) {

        return kreirajProblem(
                HttpStatus.CONFLICT,
                e.getMessage()
        );
    }

    // Obrada narusavanja ogranicenja baze podataka.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail obradiOgranicenjeBaze(
            DataIntegrityViolationException e) {

        Throwable uzrok = e;

        while (uzrok != null) {

            if (uzrok instanceof SQLException sqlException) {

                int kodGreske = sqlException.getErrorCode();

                if (kodGreske == 1062) {

                    return kreirajProblem(
                            HttpStatus.CONFLICT,
                            "Zapis sa istim jedinstvenim podacima vec postoji."
                    );
                }

                if (kodGreske == 1451) {

                    return kreirajProblem(
                            HttpStatus.CONFLICT,
                            "Zapis nije moguce obrisati jer postoje povezani podaci."
                    );
                }

                if (kodGreske == 1452) {

                    return kreirajProblem(
                            HttpStatus.CONFLICT,
                            "Povezani zapis ne postoji."
                    );
                }
            }

            uzrok = uzrok.getCause();
        }

        return kreirajProblem(
                HttpStatus.CONFLICT,
                "Naruseno je ogranicenje baze podataka."
        );
    }

    // Obrada neocekivanih gresaka aplikacije.
    @ExceptionHandler(Exception.class)
    public ProblemDetail obradiNeocekivanuGresku(
            Exception e) {

        logger.error("Neocekivana greska aplikacije.", e);

        return kreirajProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Doslo je do interne greske servera."
        );
    }

    // Kreiranje jedinstvenog odgovora o gresci.
    private ProblemDetail kreirajProblem(
            HttpStatus status, String poruka) {

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(status, poruka);

        problem.setProperty("poruka", poruka);

        return problem;
    }
}