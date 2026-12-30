package rs.reservations.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import rs.reservations.common.PlatformConfiguration;

/**
 * catalog-service (port 8082): kategorije i resursi. Vlasnik podataka o resursima.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import(PlatformConfiguration.class)   // zajednički platformski kod: JWT, correlation id, greške, Swagger
public class CatalogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }
}
