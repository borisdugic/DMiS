package projekat.dogadjaj;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import projekat.konfiguracija.RabbitMQKonfiguracija;

import java.util.UUID;

@Component
public class ObjavljivacDogadjaja {

    private static final Logger log =
            LoggerFactory.getLogger(ObjavljivacDogadjaja.class);

    private final RabbitTemplate rabbitTemplate;

    public ObjavljivacDogadjaja(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // Objavljivanje dogadjaja nakon uspesne odjave ispita.
    public void objaviOdjavu(IspitOdjavljenDogadjaj dogadjaj) {

        posaljiPoruku(
                RabbitMQKonfiguracija.ODJAVA,
                dogadjaj,
                dogadjaj.dogadjajId()
        );
    }

    // Objavljivanje dogadjaja za kompenzaciju neuspesne prijave.
    public void objaviKompenzaciju(KompenzacijaDogadjaj dogadjaj) {

        posaljiPoruku(
                RabbitMQKonfiguracija.KOMPENZACIJA,
                dogadjaj,
                dogadjaj.dogadjajId()
        );
    }

    // Slanje poruke uz prosledjivanje identifikatora zahteva.
    private void posaljiPoruku(
            String kljucRutiranja,
            Object dogadjaj,
            UUID dogadjajId) {

        String correlationId = MDC.get("correlationId");

        // Generisanje identifikatora ako nije prethodno definisan.
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }

        String identifikator = correlationId;

        rabbitTemplate.convertAndSend(
                RabbitMQKonfiguracija.EXCHANGE,
                kljucRutiranja,
                dogadjaj,
                poruka -> {

                    // Dodavanje Correlation ID-a u zaglavlje poruke.
                    poruka.getMessageProperties().setHeader(
                            "X-Correlation-Id", identifikator
                    );

                    // Postavljanje jedinstvenog identifikatora poruke.
                    poruka.getMessageProperties().setMessageId(
                            dogadjajId.toString()
                    );

                    return poruka;
                }
        );

        log.info(
                "[358] [{}] Poslata poruka: {}, ID dogadjaja: {}",
                identifikator,
                kljucRutiranja,
                dogadjajId
        );
    }
}