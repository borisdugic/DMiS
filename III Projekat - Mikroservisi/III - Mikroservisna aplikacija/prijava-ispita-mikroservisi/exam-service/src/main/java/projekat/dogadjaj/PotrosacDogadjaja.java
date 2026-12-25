package projekat.dogadjaj;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;
import projekat.konfiguracija.RabbitMQKonfiguracija;
import projekat.service.RasporedService;

@Component
public class PotrosacDogadjaja {

    private static final Logger log =
            LoggerFactory.getLogger(PotrosacDogadjaja.class);

    private final RasporedService rasporedService;

    public PotrosacDogadjaja(RasporedService rasporedService) {
        this.rasporedService = rasporedService;
    }

    // Obrada dogadjaja odjave ispita i azuriranje rasporeda.
    @RabbitListener(queues = RabbitMQKonfiguracija.ISPIT_RED)
    public void obradiOdjavu(
            IspitOdjavljenDogadjaj dogadjaj,
            @Header("X-Correlation-Id") String correlationId) {

        MDC.put("correlationId", correlationId);

        try {
            rasporedService.ukloniIzRasporeda(
                    dogadjaj.prijavaId()
            );

            log.info(
                    "[358] [{}] Obradjena odjava za studenta {} i ispit {}. ID prijave: {}",
                    correlationId,
                    dogadjaj.studentId(),
                    dogadjaj.ispitId(),
                    dogadjaj.prijavaId()
            );

        } finally {
            MDC.remove("correlationId");
        }
    }
}