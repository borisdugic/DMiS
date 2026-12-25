package projekat.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import projekat.dogadjaj.IspitOdjavljenDogadjaj;
import projekat.dogadjaj.KompenzacijaDogadjaj;
import projekat.dogadjaj.ObjavljivacDogadjaja;
import projekat.dto.PodaciZaPrijavuDTO;
import projekat.dto.PrijavaZaRasporedDTO;
import projekat.dto.PrijavljeniStudentDTO;
import projekat.dto.StudentOdgovorDTO;
import projekat.dto.ZaduzenjeZahtevDTO;
import projekat.klijenti.IspitKlijent;
import projekat.klijenti.StudentKlijent;
import projekat.mapper.PrijavaIspitaMapper;
import projekat.model.PrijavaIspita;
import projekat.repository.PrijavaIspitaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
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

    // Prijavljivanje ispita uz primenu saga obrasca.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PrijavaIspita prijaviIspit(
            Long studentId, Long ispitId) {

        // 1. Validacija identifikatora.
        validirajId(studentId, ispitId);

        // 2. Provera postojanja studenta.
        studentKlijent.pronadjiStudenta(studentId);

        // 3. Preuzimanje podataka o ispitu.
        PodaciZaPrijavuDTO ispit =
                ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 4. Provera perioda prijavljivanja.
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

        // 6. Provera dvostruke prijave.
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

        // 9. Generisanje jedinstvenog identifikatora operacije.
        String operacijaId = UUID.randomUUID().toString();

        BigDecimal naknada = PoslovnaPravila.NAKNADA;

        // 10. Kreiranje zahteva za zaduzivanje racuna.
        ZaduzenjeZahtevDTO zahtev = new ZaduzenjeZahtevDTO(
                operacijaId,
                ispitId,
                naknada
        );

        // 11. Sinhrono zaduzivanje studentskog racuna.
        studentKlijent.zaduziRacun(studentId, zahtev);

        // 12. Priprema kompenzacije u slucaju neuspesne transakcije.
        KompenzacijaDogadjaj kompenzacija =
                new KompenzacijaDogadjaj(
                        UUID.randomUUID(),
                        operacijaId,
                        studentId,
                        ispitId,
                        naknada,
                        LocalDateTime.now()
                );

        izdavacDogadjaja.publishEvent(kompenzacija);

        // 13. Kreiranje prijave ispita.
        PrijavaIspita prijava = new PrijavaIspita();

        prijava.setOperacijaId(operacijaId);
        prijava.setStudentId(studentId);
        prijava.setIspitId(ispitId);
        prijava.setIspitniRokId(ispit.ispitniRokId());
        prijava.setSalaId(null);
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setNaknada(naknada);

        // 14. Cuvanje prijave ispita.
        return prijavaIspitaRepository.saveAndFlush(prijava);
    }

    // Slanje kompenzacije nakon neuspesne lokalne transakcije.
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_ROLLBACK
    )
    public void izvrsiKompenzaciju(
            KompenzacijaDogadjaj dogadjaj) {

        objavljivacDogadjaja.objaviKompenzaciju(dogadjaj);
    }

    // Odjavljivanje ispita i priprema povracaja naknade.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void odjaviIspit(Long studentId, Long ispitId) {

        // 1. Validacija identifikatora.
        validirajId(studentId, ispitId);

        // 2. Preuzimanje podataka o ispitu.
        PodaciZaPrijavuDTO ispit =
                ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 3. Zakljucavanje studenta i ispita.
        zakljucajResurs("STUDENT", studentId);
        zakljucajResurs("ISPIT", ispitId);

        // 4. Pronalazenje postojece prijave.
        PrijavaIspita prijava = prijavaIspitaRepository
                .findByStudentIdAndIspitId(studentId, ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Prijava ispita nije pronadjena."
                ));

        // 5. Odredjivanje krajnjeg roka za odjavu.
        LocalDate krajnjiRokZaOdjavu = ispit.datumVreme()
                .toLocalDate()
                .minusDays(PoslovnaPravila.ROK_ZA_ODJAVU);

        // 6. Provera roka za odjavu.
        if (LocalDate.now().isAfter(krajnjiRokZaOdjavu)) {

            throw new IllegalStateException(
                    "Rok za odjavu ispita je istekao."
            );
        }

        // 7. Provera postojanja identifikatora zaduzenja.
        if (prijava.getOperacijaId() == null) {

            throw new IllegalStateException(
                    "Prijava nema evidentiranu operaciju zaduzenja."
            );
        }

        // 8. Kreiranje dogadjaja odjave ispita.
        IspitOdjavljenDogadjaj dogadjaj =
                new IspitOdjavljenDogadjaj(
                        UUID.randomUUID(),
                        prijava.getOperacijaId(),
                        prijava.getId(),
                        prijava.getStudentId(),
                        prijava.getIspitId(),
                        prijava.getSalaId(),
                        prijava.getNaknada(),
                        LocalDateTime.now()
                );

        // 9. Brisanje prijave ispita.
        prijavaIspitaRepository.delete(prijava);

        // 10. Registrovanje dogadjaja odjave.
        izdavacDogadjaja.publishEvent(dogadjaj);
    }

    // Slanje dogadjaja odjave nakon uspesne transakcije.
    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void posaljiDogadjajOdjave(
            IspitOdjavljenDogadjaj dogadjaj) {

        objavljivacDogadjaja.objaviOdjavu(dogadjaj);
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void rasporediStudente(Long ispitId) {

        // 1. Validacija identifikatora ispita.
        validirajIspitId(ispitId);

        // 2. Provera postojanja ispita.
        ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 3. Zakljucavanje ispita tokom rasporedjivanja.
        zakljucajResurs("ISPIT", ispitId);

        // 4. Pronalazenje prijava prema redosledu prijavljivanja.
        List<PrijavaIspita> prijave = prijavaIspitaRepository
                .findByIspitIdOrderByDatumPrijaveAscIdAsc(ispitId);

        // 5. Pretvaranje prijava u DTO objekte.
        List<PrijavaZaRasporedDTO> podaciZaRaspored =
                prijave.stream()
                        .map(prijava -> new PrijavaZaRasporedDTO(
                                prijava.getId(),
                                prijava.getStudentId()
                        ))
                        .toList();

        // 6. Slanje prijava mikroservisu za ispite.
        ispitKlijent.rasporediStudente(
                ispitId, podaciZaRaspored
        );
    }

    // Pronalazenje liste prijavljenih studenata za nastavnika.
    @Transactional(readOnly = true)
    public List<PrijavljeniStudentDTO> pronadjiPrijavljeneStudente(
            Long ispitId) {

        // 1. Validacija identifikatora ispita.
        validirajIspitId(ispitId);

        // 2. Provera postojanja ispita.
        ispitKlijent.pronadjiPodatkeZaPrijavu(ispitId);

        // 3. Pronalazenje svih prijava za odredjeni ispit.
        List<PrijavaIspita> prijave =
                prijavaIspitaRepository.findByIspitId(ispitId);

        // 4. Preuzimanje naziva dodeljenih sala.
        Map<Long, String> naziviSala =
                ispitKlijent.pronadjiNaziveSala(ispitId);

        // 5. Kreiranje liste prijavljenih studenata.
        List<PrijavljeniStudentDTO> rezultat = new ArrayList<>();

        for (PrijavaIspita prijava : prijave) {

            // Preuzimanje podataka o studentu.
            StudentOdgovorDTO student = studentKlijent
                    .pronadjiStudenta(prijava.getStudentId());

            // Pronalazenje naziva sale prema prijavi.
            String nazivSale = naziviSala.get(prijava.getId());

            // Mapiranje podataka u DTO objekat.
            PrijavljeniStudentDTO prijavljeniStudent =
                    PrijavaIspitaMapper.uPrijavljeniStudentDTO(
                            prijava,
                            student,
                            nazivSale
                    );

            rezultat.add(prijavljeniStudent);
        }

        // 6. Sortiranje prema prezimenu, imenu i broju indeksa.
        rezultat.sort(
                Comparator.comparing(
                                PrijavljeniStudentDTO::getPrezime,
                                String.CASE_INSENSITIVE_ORDER
                        )
                        .thenComparing(
                                PrijavljeniStudentDTO::getIme,
                                String.CASE_INSENSITIVE_ORDER
                        )
                        .thenComparing(
                                PrijavljeniStudentDTO::getBrojIndeksa
                        )
        );

        return rezultat;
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

        // Pesimisticko zakljucavanje reda.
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

        validirajIspitId(ispitId);
    }

    // Validacija identifikatora ispita.
    private void validirajIspitId(Long ispitId) {

        if (ispitId == null || ispitId <= 0) {

            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }
    }
}