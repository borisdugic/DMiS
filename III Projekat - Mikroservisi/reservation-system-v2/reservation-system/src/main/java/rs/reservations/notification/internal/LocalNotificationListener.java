package rs.reservations.notification.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import rs.reservations.reservation.ReservationStatusChangedEvent;

/**
 * BEZ RabbitMQ-a (podrazumevano): događaj se prima unutar iste aplikacije.
 *
 *  - AFTER_COMMIT: reagujemo tek kad je rezervacija sigurno upisana u bazu.
 *  - @Async: obaveštenje se šalje u drugoj niti, pa korisnik ne čeka na "email server".
 *
 * Mana: ako slanje padne, obaveštenje je izgubljeno – nema ponovnog pokušaja.
 * Upravo to rešava RabbitMQ (profil "rabbit").
 */
@Component
@Profile("!rabbit")
public class LocalNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(LocalNotificationListener.class);

    private final NotificationService service;

    public LocalNotificationListener(NotificationService service) {
        this.service = service;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ReservationStatusChangedEvent event) {
        try {
            service.handle(event, "LOCAL");
        } catch (Exception e) {
            log.error("Obaveštenje za rezervaciju {} NIJE poslato i neće biti ponovljeno: {}",
                    event.reservationId(), e.getMessage());
        }
    }
}
