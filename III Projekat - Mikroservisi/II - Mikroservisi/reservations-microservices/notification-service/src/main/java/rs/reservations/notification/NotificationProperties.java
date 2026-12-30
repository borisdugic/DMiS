package rs.reservations.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param simulateFailureFor ako email primaoca sadrži ovaj tekst, obrada namerno pada (za vežbu retry/DLQ)
 */
@ConfigurationProperties("app.notification")
public record NotificationProperties(@DefaultValue("") String simulateFailureFor,
                                     @DefaultValue("EMAIL") String channel) {
}
