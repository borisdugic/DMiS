package projekat.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import projekat.dogadjaj.IspitOdjavljenDogadjaj;
import projekat.dogadjaj.ObjavljivacDogadjaja;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.klijenti.IspitKlijent;
import projekat.klijenti.StudentKlijent;
import projekat.model.PrijavaIspita;
import projekat.repository.PrijavaIspitaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class PrijavaIspitaService {

    private final PrijavaIspitaRepository prijavaIspitaRepository;
    private final StudentKlijent studentKlijent;
    private final IspitKlijent ispitKlijent;
    private final JdbcTemplate jdbcTemplate;
    private final ObjavljivacDogadjaja objavljivacDogadjaja;
    private final ApplicationEventPublisher izdavacDogadjaja;

    public PrijavaIspitaService(
            PrijavaIspitaRepository prijavaIspitaRepository,
            StudentKlijent studentKlijent,
            IspitKlijent ispitKlijent,
            JdbcTemplate jdbcTemplate,
            ObjavljivacDogadjaja objavljivacDogadjaja,
            ApplicationEventPublisher izdavacDogadjaja) {

        this.prijavaIspitaRepository = prijavaIspitaRepository;
        this.studentKlijent = studentKlijent;
        this.ispitKlijent = ispitKlijent;
        this.jdbcTemplate = jdbcTemplate;
        this.objavljivacDogadjaja = objavljivacDogadjaja;
        this.izdavacDogadjaja = izdavacDogadjaja;
    }

    // Prijavljivanje ispita i naplata naknade.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PrijavaIspita prijaviIspit(
            Long studentId, Long ispitId) {

        // 1. Validacija identifikatora.
        validirajId(studentId, ispitId);

        // 2. Provera postojanja studenta preko REST poziva.
        studentKlijent.pronadjiStudenta(studentId);

        // 3. Preuzimanje podataka o ispitu preko REST poziva.
        PodaciZaPrijavuDTO ispit =
                ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 4. Provera perioda prijavljivanja ispita.
        LocalDate danas = LocalDate.now();

        if (danas.isBefore(ispit.pocetakPrijave())
                || danas.isAfter(ispit.krajPrijave())) {

            throw new IllegalStateException(
                    "Prijavljivanje ispita trenutno nije dozvoljeno."
            );
        }

        // 5. Zakljucavanje studenta i ispita.
        zakljucajResurs("STUDENT", studentId);
        zakljucajResurs("ISPIT", ispitId);

        // 6. Provera da li je student vec prijavio ispit.
        if (prijavaIspitaRepository
                .findByStudentIdAndIspitId(studentId, ispitId)
                .isPresent()) {

            throw new IllegalStateException(
                    "Student je vec prijavio ovaj ispit."
            );
        }

        // 7. Provera maksimalnog broja prijava u roku.
        long brojPrijavaStudenta = prijavaIspitaRepository
                .prebrojPrijavePoStudentuIRoku(
                        studentId, ispit.ispitniRokId()
                );

        if (brojPrijavaStudenta
                >= PoslovnaPravila.MAKSIMALAN_BROJ_PRIJAVA) {

            throw new IllegalStateException(
                    "Dostignut je maksimalan broj prijavljenih ispita."
            );
        }

        // 8. Provera raspolozivog kapaciteta ispita.
        long brojPrijavaIspita = prijavaIspitaRepository
                .countByIspitId(ispitId);

        if (brojPrijavaIspita >= ispit.ukupanKapacitet()) {

            throw new IllegalStateException(
                    "Kapacitet ispita je popunjen."
            );
        }

        // 9. Odredjivanje iznosa naknade.
        BigDecimal naknada = PoslovnaPravila.NAKNADA;

        // 10. Zaduzivanje studentskog racuna preko REST poziva.
        studentKlijent.zaduziRacun(studentId, naknada);

        // 11. Kreiranje prijave ispita.
        PrijavaIspita prijava = new PrijavaIspita();

        prijava.setStudentId(studentId);
        prijava.setIspitId(ispitId);
        prijava.setIspitniRokId(ispit.ispitniRokId());
        prijava.setSalaId(null);
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setNaknada(naknada);

        // 12. Cuvanje prijave ispita.
        return prijavaIspitaRepository.saveAndFlush(prijava);
    }

    // Odjavljivanje ispita i priprema dogadjaja za povracaj naknade.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void odjaviIspit(Long studentId, Long ispitId) {

        // 1. Validacija identifikatora.
        validirajId(studentId, ispitId);

        // 2. Preuzimanje podataka o ispitu preko REST poziva.
        PodaciZaPrijavuDTO ispit =
                ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 3. Zakljucavanje studenta i ispita.
        zakljucajResurs("STUDENT", studentId);
        zakljucajResurs("ISPIT", ispitId);

        // 4. Pronalazenje postojece prijave ispita.
        PrijavaIspita prijava = prijavaIspitaRepository
                .findByStudentIdAndIspitId(studentId, ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Prijava ispita nije pronadjena."
                ));

        // 5. Odredjivanje krajnjeg roka za odjavu ispita.
        LocalDate krajnjiRokZaOdjavu = ispit.datumVreme()
                .toLocalDate()
                .minusDays(PoslovnaPravila.ROK_ZA_ODJAVU);

        // 6. Provera da li je istekao rok za odjavu.
        if (LocalDate.now().isAfter(krajnjiRokZaOdjavu)) {

            throw new IllegalStateException(
                    "Rok za odjavu ispita je istekao."
            );
        }

        // 7. Kreiranje dogadjaja odjave ispita.
        IspitOdjavljenDogadjaj dogadjaj =
                new IspitOdjavljenDogadjaj(
                        UUID.randomUUID(),
                        prijava.getId(),
                        prijava.getStudentId(),
                        prijava.getIspitId(),
                        prijava.getSalaId(),
                        prijava.getNaknada(),
                        LocalDateTime.now()
                );

        // 8. Brisanje prijave ispita.
        prijavaIspitaRepository.delete(prijava);

        // 9. Registrovanje dogadjaja za slanje nakon transakcije.
        izdavacDogadjaja.publishEvent(dogadjaj);
    }

    // Slanje RabbitMQ poruke nakon uspesne potvrde transakcije.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void posaljiDogadjajOdjave(
            IspitOdjavljenDogadjaj dogadjaj) {

        objavljivacDogadjaja.objaviOdjavu(dogadjaj);
    }

    // Zakljucavanje resursa radi zastite od konkurentnog pristupa.
    private void zakljucajResurs(String tipResursa, Long resursId) {

        // Kreiranje zapisa ako resurs jos ne postoji.
        jdbcTemplate.update("""
                INSERT INTO zakljucavanje_resursa
                (tip_resursa, resurs_id)
                VALUES (?, ?)
                ON DUPLICATE KEY UPDATE resurs_id = resurs_id
                """, tipResursa, resursId);

        // Pesimisticko zakljucavanje reda do zavrsetka transakcije.
        jdbcTemplate.queryForObject("""
                SELECT resurs_id
                FROM zakljucavanje_resursa
                WHERE tip_resursa = ?
                AND resurs_id = ?
                FOR UPDATE
                """, Long.class, tipResursa, resursId);
    }

    // Validacija identifikatora studenta i ispita.
    private void validirajId(Long studentId, Long ispitId) {

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException(
                    "ID studenta mora biti pozitivan."
            );
        }

        if (ispitId == null || ispitId <= 0) {
            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }
    }
}