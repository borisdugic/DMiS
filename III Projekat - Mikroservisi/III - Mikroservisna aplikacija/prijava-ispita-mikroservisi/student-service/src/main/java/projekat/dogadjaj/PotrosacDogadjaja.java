package projekat.dogadjaj;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import projekat.konfiguracija.RabbitMQKonfiguracija;
import projekat.service.RacunService;

@Component
@RabbitListener(queues = RabbitMQKonfiguracija.STUDENT_RED)
public class PotrosacDogadjaja {

    private static final Logger log =
            LoggerFactory.getLogger(PotrosacDogadjaja.class);

    private final RacunService racunService;

    public PotrosacDogadjaja(RacunService racunService) {
        this.racunService = racunService;
    }

    // Obrada dogadjaja nakon uspesne odjave ispita.
    @RabbitHandler
    public void obradiOdjavu(
            IspitOdjavljenDogadjaj dogadjaj,
            @Header("X-Correlation-Id") String correlationId) {

        MDC.put("correlationId", correlationId);

        try {
            racunService.vratiNaknadu(
                    dogadjaj.studentId(),
                    dogadjaj.naknada()
            );

            log.info(
                    "[358] [{}] Vracena naknada studentu {} nakon odjave ispita {}. Iznos: {}",
                    correlationId,
                    dogadjaj.studentId(),
                    dogadjaj.ispitId(),
                    dogadjaj.naknada()
            );

        } finally {
            MDC.remove("correlationId");
        }
    }

    // Obrada dogadjaja za kompenzaciju neuspesne prijave.
    @RabbitHandler
    public void obradiKompenzaciju(
            KompenzacijaDogadjaj dogadjaj,
            @Header("X-Correlation-Id") String correlationId) {

        MDC.put("correlationId", correlationId);

        try {
            racunService.vratiNaknadu(
                    dogadjaj.studentId(),
                    dogadjaj.naknada()
            );

            log.info(
                    "[358] [{}] Izvrsena kompenzacija za studenta {} i ispit {}. Iznos: {}",
                    correlationId,
                    dogadjaj.studentId(),
                    dogadjaj.ispitId(),
                    dogadjaj.naknada()
            );

        } finally {
            MDC.remove("correlationId");
        }
    }
}