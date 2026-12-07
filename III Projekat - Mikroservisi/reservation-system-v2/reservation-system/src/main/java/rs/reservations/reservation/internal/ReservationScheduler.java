package rs.reservations.reservation.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Zakazani posao: svakog minuta pomera rezervacije kroz vreme.
 * Isključuje se sa app.scheduling.enabled=false (u testovima, da ne smeta).
 */
@Component
@ConditionalOnProperty(name = "app.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class ReservationScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReservationScheduler.class);

    private final ReservationService service;

    public ReservationScheduler(ReservationService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${app.reservation.scheduler-delay:PT1M}", initialDelayString = "PT10S")
    public void run() {
        int changed = service.processTimeBasedTransitions();
        if (changed > 0) {
            log.info("Zakazani posao: promenjen status za {} rezervacija", changed);
        }
    }
}
