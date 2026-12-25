package projekat.exception;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import jakarta.persistence.OptimisticLockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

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

    // Obrada konflikata optimistickog zakljucavanja.
    @ExceptionHandler({
            OptimisticLockingFailureException.class,
            OptimisticLockException.class
    })
    public ProblemDetail obradiOptimistickiKonflikt(
            Exception e) {

        return kreirajProblem(
                HttpStatus.CONFLICT,
                "Verzija zapisa je promenjena. Pokusajte ponovo."
        );
    }

    // Obrada konflikata pri zakljucavanju zapisa u bazi.
    @ExceptionHandler(CannotAcquireLockException.class)
    public ProblemDetail obradiKonfliktZakljucavanja(
            Exception e) {

        logger.warn("Doslo je do konflikta zakljucavanja.", e);

        return kreirajProblem(
                HttpStatus.CONFLICT,
                "Doslo je do konflikta zakljucavanja. Pokusajte ponovo."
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

    // Obrada nedostupnosti mikroservisa i isteka vremena cekanja.
    @ExceptionHandler({
            ResourceAccessException.class,
            HttpServerErrorException.class
    })
    public ProblemDetail obradiNedostupanServis(Exception e) {

        logger.warn("[358] Mikroservis nije dostupan.", e);

        return kreirajProblem(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Zahtevani mikroservis trenutno nije dostupan."
        );
    }

    // Obrada zahteva kada je Circuit Breaker otvoren.
    @ExceptionHandler(CallNotPermittedException.class)
    public ProblemDetail obradiOtvorenCircuitBreaker(
            CallNotPermittedException e) {

        logger.warn(
                "[358] Circuit Breaker je otvoren za servis: {}",
                e.getCausingCircuitBreakerName()
        );

        return kreirajProblem(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Mikroservis je privremeno nedostupan. Pokusajte kasnije."
        );
    }

    // Obrada neocekivanih gresaka aplikacije.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> obradiNeocekivanuGresku(
            Exception e) {

        // Provera konflikata unutar izuzetaka transakcije.
        Throwable uzrok = e;

        while (uzrok != null) {

            if (uzrok instanceof OptimisticLockingFailureException
                    || uzrok instanceof OptimisticLockException) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(obradiOptimistickiKonflikt(e));
            }

            if (uzrok instanceof CannotAcquireLockException) {

                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body(obradiKonfliktZakljucavanja(e));
            }

            uzrok = uzrok.getCause();
        }

        // Zadrzavanje HTTP statusa i zaglavlja Spring izuzetaka.
        if (e instanceof ErrorResponse errorResponse) {

            ProblemDetail problem = errorResponse.getBody();

            problem.setProperty("poruka", problem.getDetail());

            return ResponseEntity
                    .status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(problem);
        }

        logger.error("Neocekivana greska aplikacije.", e);

        ProblemDetail problem = kreirajProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Doslo je do interne greske servera."
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(problem);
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