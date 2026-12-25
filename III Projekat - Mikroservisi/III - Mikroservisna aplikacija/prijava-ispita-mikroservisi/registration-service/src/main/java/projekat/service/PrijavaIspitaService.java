package projekat.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.klijenti.IspitKlijent;
import projekat.klijenti.StudentKlijent;
import projekat.model.PrijavaIspita;
import projekat.repository.PrijavaIspitaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PrijavaIspitaService {

    private final PrijavaIspitaRepository prijavaIspitaRepository;
    private final StudentKlijent studentKlijent;
    private final IspitKlijent ispitKlijent;
    private final JdbcTemplate jdbcTemplate;

    public PrijavaIspitaService(
            PrijavaIspitaRepository prijavaIspitaRepository,
            StudentKlijent studentKlijent,
            IspitKlijent ispitKlijent,
            JdbcTemplate jdbcTemplate) {

        this.prijavaIspitaRepository = prijavaIspitaRepository;
        this.studentKlijent = studentKlijent;
        this.ispitKlijent = ispitKlijent;
        this.jdbcTemplate = jdbcTemplate;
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