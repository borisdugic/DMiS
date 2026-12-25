package projekat.konfiguracija;

import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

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

    // Kreiranje REST klijenta i prosledjivanje identifikatora zahteva.
    private RestClient kreirajRestClient(String adresa) {

        return RestClient.builder()
                .baseUrl(adresa)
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
}