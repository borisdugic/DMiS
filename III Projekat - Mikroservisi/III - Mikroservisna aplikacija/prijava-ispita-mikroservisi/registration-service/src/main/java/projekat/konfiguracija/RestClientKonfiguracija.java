package projekat.konfiguracija;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientKonfiguracija {

    // Kreiranje REST klijenta za komunikaciju sa student-service.
    @Bean
    public RestClient studentRestClient(
            @Value("${servisi.student}") String adresa) {

        return kreirajRestClient(adresa);
    }

    // Kreiranje REST klijenta za komunikaciju sa exam-service.
    @Bean
    public RestClient ispitRestClient(
            @Value("${servisi.ispit}") String adresa) {

        return kreirajRestClient(adresa);
    }

    // Kreiranje REST klijenta sa timeout podesavanjima.
    private RestClient kreirajRestClient(String adresa) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        // Maksimalno vreme za uspostavljanje veze.
        factory.setConnectTimeout(Duration.ofSeconds(2));

        // Maksimalno vreme cekanja na odgovor.
        factory.setReadTimeout(Duration.ofSeconds(5));

        return RestClient.builder()
                .baseUrl(adresa)
                .requestFactory(factory)
                .requestInterceptor((request, body, execution) -> {

                    String correlationId = MDC.get("correlationId");

                    if (correlationId != null) {
                        request.getHeaders().set(
                                "X-Correlation-Id", correlationId
                        );
                    }

                    return execution.execute(request, body);
                })
                .build();
    }

    // Zajednicka konfiguracija Circuit Breaker mehanizma.
    private CircuitBreakerConfig kreirajKonfiguraciju() {

        return CircuitBreakerConfig.custom()

                // Broj poslednjih poziva koji se analiziraju.
                .slidingWindowSize(10)

                // Minimalan broj poziva za procenu neuspesnosti.
                .minimumNumberOfCalls(5)

                // Procenat neuspesnih poziva za otvaranje kola.
                .failureRateThreshold(50)

                // Vreme cekanja pre ponovne provere servisa.
                .waitDurationInOpenState(Duration.ofSeconds(10))

                // Broj probnih poziva u poluotvorenom stanju.
                .permittedNumberOfCallsInHalfOpenState(2)

                // Poslovne HTTP greske se ne racunaju kao kvar servisa.
                .ignoreExceptions(HttpClientErrorException.class)

                .build();
    }

    // Circuit Breaker za student-service.
    @Bean
    public CircuitBreaker studentCircuitBreaker() {

        return CircuitBreaker.of(
                "student-service",
                kreirajKonfiguraciju()
        );
    }

    // Circuit Breaker za exam-service.
    @Bean
    public CircuitBreaker ispitCircuitBreaker() {

        return CircuitBreaker.of(
                "exam-service",
                kreirajKonfiguraciju()
        );
    }
}