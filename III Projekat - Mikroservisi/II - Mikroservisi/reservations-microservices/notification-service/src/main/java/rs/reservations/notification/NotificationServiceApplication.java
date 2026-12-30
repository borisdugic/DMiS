package rs.reservations.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Import;
import rs.reservations.common.PlatformConfiguration;

/**
 * notification-service (port 8084): sluša događaje o rezervacijama (RabbitMQ) i šalje obaveštenja.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@Import(PlatformConfiguration.class)   // zajednički platformski kod: JWT, correlation id, greške, Swagger
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
