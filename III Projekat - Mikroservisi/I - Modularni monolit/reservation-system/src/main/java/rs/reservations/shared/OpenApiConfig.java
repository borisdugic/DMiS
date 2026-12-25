package rs.reservations.shared;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger sa dugmetom "Authorize" (HTTP Basic: korisničko ime + lozinka). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reservationsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Reservation System API")
                        .version("v1")
                        .description("Rezervacija resursa – modularni monolit. Probni korisnici: "
                                + "ana, marko (USER), jelena (APPROVER), admin (ADMIN); lozinka: lozinka"))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
