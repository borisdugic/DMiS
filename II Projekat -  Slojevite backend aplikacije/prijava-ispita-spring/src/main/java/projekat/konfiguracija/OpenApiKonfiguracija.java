package projekat.konfiguracija;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiKonfiguracija {

    // Konfiguracija osnovnih informacija o REST API-ju.
    @Bean
    public OpenAPI openAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Prijava ispita - REST API")
                        .description(
                                "Deo B - Spring Boot i Spring Data JPA. "
                                        + "Autor: Boris Dugic. "
                                        + "Broj indeksa: 358/2026."
                        )
                        .version("1.0"));
    }
}