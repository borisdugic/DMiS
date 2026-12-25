package rs.reservations;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Modularni monolit. Svaki direktni podpaket je jedan modul:
 * shared, user, catalog, reservation, notification.
 * Klase u korenu modula su njegov javni API; sve u ".internal" je privatno za modul.
 * Pravila proverava test ModularityTest (Spring Modulith).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ReservationsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationsApplication.class, args);
    }
}
