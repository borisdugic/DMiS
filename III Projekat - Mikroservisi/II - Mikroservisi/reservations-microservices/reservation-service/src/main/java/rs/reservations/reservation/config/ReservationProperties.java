package rs.reservations.reservation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties("app.reservation")
public record ReservationProperties(@DefaultValue("72h") Duration maxDuration,
                                    @DefaultValue("3") int maxActivePerUser) {
}
