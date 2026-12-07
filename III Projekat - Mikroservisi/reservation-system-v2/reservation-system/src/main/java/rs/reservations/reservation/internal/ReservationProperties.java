package rs.reservations.reservation.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Podešavanja iz application.yml (app.reservation.*) pretvorena u tipiziran Java objekat.
 * Umesto @Value("${...}") rasutih po kodu – jedno mesto, sa podrazumevanim vrednostima.
 */
@ConfigurationProperties(prefix = "app.reservation")
public record ReservationProperties(
        @DefaultValue("72h") Duration maxDuration,
        @DefaultValue("3") int maxActivePerUser,
        @DefaultValue("30m") Duration minDuration) { }