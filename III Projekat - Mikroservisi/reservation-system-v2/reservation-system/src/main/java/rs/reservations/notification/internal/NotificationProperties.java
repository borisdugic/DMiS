package rs.reservations.notification.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * app.notification.simulate-failure-for: ako email primaoca sadrži ovaj tekst,
 * "slanje" namerno pada. Služi da se na vežbi vide ponovni pokušaji i dead letter red.
 * Prazno = isključeno.
 */
@ConfigurationProperties(prefix = "app.notification")
public record NotificationProperties(@DefaultValue("") String simulateFailureFor) { }
