package rs.reservations.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;
import rs.reservations.common.PlatformConfiguration;

/**
 * reservation-service (port 8083): rezervacije. Poziva catalog-service (REST), objavljuje događaje (RabbitMQ preko outbox-a).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import(PlatformConfiguration.class)   // zajednički platformski kod: JWT, correlation id, greške, Swagger
@EnableScheduling
public class ReservationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationServiceApplication.class, args);
    }
}
