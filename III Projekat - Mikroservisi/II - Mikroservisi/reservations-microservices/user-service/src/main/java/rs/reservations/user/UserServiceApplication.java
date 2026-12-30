package rs.reservations.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import rs.reservations.common.PlatformConfiguration;

/**
 * user-service (port 8081): korisnici i prijava. Jedini servis koji IZDAJE JWT token.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import(PlatformConfiguration.class)   // zajednički platformski kod: JWT, correlation id, greške, Swagger
public class UserServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
