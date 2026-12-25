package projekat.konfiguracija;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQKonfiguracija {

    // Naziv glavnog Topic Exchange-a.
    public static final String EXCHANGE = "ispiti.exchange";

    // Nazivi redova za prijem poruka.
    public static final String STUDENT_RED = "student.povracaj.queue";
    public static final String ISPIT_RED = "exam.raspored.queue";

    // Kljucevi za rutiranje dogadjaja.
    public static final String ODJAVA = "ispit.odjavljen";
    public static final String KOMPENZACIJA = "ispit.kompenzacija";

    // Nazivi elemenata za neuspesno obradjene poruke.
    public static final String DLX = "ispiti.dlx";
    public static final String DLQ = "ispiti.dlq";
    public static final String DLQ_KLJUC = "ispit.greska";

    // Kreiranje glavnog Topic Exchange-a.
    @Bean
    public TopicExchange ispitiExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    // Kreiranje reda za povracaj novca studentima.
    @Bean
    public Queue studentRed() {

        return QueueBuilder.durable(STUDENT_RED)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(DLQ_KLJUC)
                .build();
    }

    // Kreiranje reda za azuriranje rasporeda po salama.
    @Bean
    public Queue ispitRed() {

        return QueueBuilder.durable(ISPIT_RED)
                .deadLetterExchange(DLX)
                .deadLetterRoutingKey(DLQ_KLJUC)
                .build();
    }

    // Povezivanje reda studenata sa dogadjajem odjave.
    @Bean
    public Binding povezivanjeStudentaSaOdjavom() {

        return BindingBuilder
                .bind(studentRed())
                .to(ispitiExchange())
                .with(ODJAVA);
    }

    // Povezivanje reda studenata sa dogadjajem kompenzacije.
    @Bean
    public Binding povezivanjeStudentaSaKompenzacijom() {

        return BindingBuilder
                .bind(studentRed())
                .to(ispitiExchange())
                .with(KOMPENZACIJA);
    }

    // Povezivanje reda ispita sa dogadjajem odjave.
    @Bean
    public Binding povezivanjeIspitaSaOdjavom() {

        return BindingBuilder
                .bind(ispitRed())
                .to(ispitiExchange())
                .with(ODJAVA);
    }

    // Kreiranje Dead Letter Exchange-a.
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    // Kreiranje reda za neuspesno obradjene poruke.
    @Bean
    public Queue deadLetterRed() {
        return QueueBuilder.durable(DLQ).build();
    }

    // Povezivanje Dead Letter reda sa exchange-om.
    @Bean
    public Binding povezivanjeDeadLetterReda() {

        return BindingBuilder
                .bind(deadLetterRed())
                .to(deadLetterExchange())
                .with(DLQ_KLJUC);
    }

    // Pretvaranje Java objekata u JSON poruke i obrnuto.
    @Bean
    public Jackson2JsonMessageConverter konverterPoruka() {
        return new Jackson2JsonMessageConverter("projekat.dogadjaj");
    }
}