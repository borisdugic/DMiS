package projekat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.model.Ispit;
import projekat.model.IspitniRok;
import projekat.model.PrijavaIspita;
import projekat.model.Sala;
import projekat.model.Student;
import projekat.repository.IspitRepository;
import projekat.repository.PrijavaIspitaRepository;
import projekat.repository.SalaRepository;
import projekat.repository.StudentRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PrijavaIspitaService {

    private final StudentRepository studentRepository;
    private final IspitRepository ispitRepository;
    private final PrijavaIspitaRepository prijavaIspitaRepository;
    private final SalaRepository salaRepository;

    public PrijavaIspitaService(
            StudentRepository studentRepository,
            IspitRepository ispitRepository,
            PrijavaIspitaRepository prijavaIspitaRepository,
            SalaRepository salaRepository) {

        this.studentRepository = studentRepository;
        this.ispitRepository = ispitRepository;
        this.prijavaIspitaRepository = prijavaIspitaRepository;
        this.salaRepository = salaRepository;
    }

    // Prijavljivanje ispita i naplata naknade.
    @Transactional
    public PrijavaIspita prijaviIspit(
            Long studentId, Long ispitId) {

        validirajId(studentId, ispitId);

        // 1. Provera postojanja i zakljucavanje studenta.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(studentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // 2. Provera postojanja i zakljucavanje ispita.
        Ispit ispit = ispitRepository
                .pronadjiPoIdSaZakljucavanjem(ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // 3. Provera perioda prijavljivanja ispita.
        IspitniRok rok = ispit.getIspitniRok();

        LocalDate danas = LocalDate.now();

        if (danas.isBefore(rok.getPocetakPrijave())
                || danas.isAfter(rok.getKrajPrijave())) {

            throw new IllegalStateException(
                    "Prijavljivanje ispita trenutno nije dozvoljeno."
            );
        }

        // 4. Provera da li je student vec prijavio ispit.
        if (prijavaIspitaRepository
                .findByStudent_IdAndIspit_Id(studentId, ispitId)
                .isPresent()) {

            throw new IllegalStateException(
                    "Student je vec prijavio ovaj ispit."
            );
        }

        // 5. Provera maksimalnog broja prijava u ispitnom roku.
        long brojPrijavaStudenta = prijavaIspitaRepository
                .prebrojPrijavePoStudentuIRoku(
                        studentId, rok.getId()
                );

        if (brojPrijavaStudenta
                >= PoslovnaPravila.MAKSIMALAN_BROJ_PRIJAVA) {

            throw new IllegalStateException(
                    "Dostignut je maksimalan broj prijavljenih ispita."
            );
        }

        // 6. Provera raspolozivih sredstava na racunu.
        BigDecimal naknada = PoslovnaPravila.NAKNADA;

        if (student.getStanjeRacuna().compareTo(naknada) < 0) {

            throw new IllegalStateException(
                    "Student nema dovoljno sredstava na racunu."
            );
        }

        // 7. Provera raspolozivog kapaciteta ispita.
        List<Sala> sale = salaRepository.pronadjiPoIspitu(ispitId);

        int ukupanKapacitet = 0;

        for (Sala sala : sale) {
            ukupanKapacitet += sala.getKapacitet();
        }

        long brojPrijavaIspita = prijavaIspitaRepository
                .countByIspit_Id(ispitId);

        if (brojPrijavaIspita >= ukupanKapacitet) {

            throw new IllegalStateException(
                    "Kapacitet ispita je popunjen."
            );
        }

        // 8. Naplata naknade sa racuna studenta.
        student.setStanjeRacuna(
                student.getStanjeRacuna().subtract(naknada)
        );

        // 9. Kreiranje prijave ispita.
        PrijavaIspita prijava = new PrijavaIspita();

        prijava.setStudent(student);
        prijava.setIspit(ispit);
        prijava.setSala(null);
        prijava.setDatumPrijave(LocalDateTime.now());
        prijava.setNaknada(naknada);

        // 10. Cuvanje prijave ispita.
        return prijavaIspitaRepository.save(prijava);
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

    // Odjavljivanje ispita i povracaj naknade.
    @Transactional
    public void odjaviIspit(Long studentId, Long ispitId) {

        validirajId(studentId, ispitId);

        // 1. Provera postojanja i zakljucavanje studenta.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(studentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // 2. Provera postojanja i zakljucavanje ispita.
        Ispit ispit = ispitRepository
                .pronadjiPoIdSaZakljucavanjem(ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // 3. Provera postojanja prijave ispita.
        PrijavaIspita prijava = prijavaIspitaRepository
                .findByStudent_IdAndIspit_Id(studentId, ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Prijava ispita nije pronadjena."
                ));

        // 4. Provera roka za odjavljivanje ispita.
        LocalDate krajnjiRokZaOdjavu = ispit.getDatumVreme()
                .toLocalDate()
                .minusDays(PoslovnaPravila.ROK_ZA_ODJAVU);

        if (LocalDate.now().isAfter(krajnjiRokZaOdjavu)) {

            throw new IllegalStateException(
                    "Rok za odjavu ispita je istekao."
            );
        }

        // 5. Povracaj naknade na racun studenta.
        student.setStanjeRacuna(
                student.getStanjeRacuna().add(prijava.getNaknada())
        );

        // 6. Brisanje prijave ispita.
        prijavaIspitaRepository.delete(prijava);
    }

    // Rasporedjivanje prijavljenih studenata po salama.
    @Transactional
    public void rasporediStudente(Long ispitId) {

        // 1. Validacija identifikatora ispita.
        if (ispitId == null || ispitId <= 0) {

            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }

        // 2. Provera postojanja i zakljucavanje ispita.
        ispitRepository.pronadjiPoIdSaZakljucavanjem(ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // 3. Pronalazenje sala dodeljenih ispitu.
        List<Sala> sale = salaRepository.pronadjiPoIspitu(ispitId);

        if (sale.isEmpty()) {

            throw new IllegalStateException(
                    "Ispitu nisu dodeljene sale."
            );
        }

        // 4. Pronalazenje prijava prema redosledu prijavljivanja.
        List<PrijavaIspita> prijave = prijavaIspitaRepository
                .findByIspit_IdOrderByDatumPrijaveAscIdAsc(ispitId);

        // 5. Izracunavanje ukupnog kapaciteta ispita.
        int ukupanKapacitet = 0;

        for (Sala sala : sale) {
            ukupanKapacitet += sala.getKapacitet();
        }

        // 6. Provera da li ima dovoljno mesta za sve studente.
        if (prijave.size() > ukupanKapacitet) {

            throw new IllegalStateException(
                    "Broj prijava premasuje kapacitet ispita."
            );
        }

        // 7. Rasporedjivanje studenata po salama.
        int indeksPrijave = 0;

        for (Sala sala : sale) {

            for (int i = 0; i < sala.getKapacitet()
                    && indeksPrijave < prijave.size(); i++) {

                PrijavaIspita prijava = prijave.get(indeksPrijave);

                prijava.setSala(sala);

                indeksPrijave++;
            }
        }
    }

    // Pronalazenje liste prijavljenih studenata za odredjeni ispit.
    @Transactional(readOnly = true)
    public List<PrijavaIspita> pronadjiPrijavljeneStudente(
            Long ispitId) {

        // 1. Validacija identifikatora ispita.
        if (ispitId == null || ispitId <= 0) {

            throw new IllegalArgumentException(
                    "ID ispita mora biti pozitivan."
            );
        }

        // 2. Provera postojanja ispita.
        ispitRepository.findById(ispitId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Ispit nije pronadjen."
                ));

        // 3. Pronalazenje prijavljenih studenata.
        return prijavaIspitaRepository
                .pronadjiPrijavljeneStudente(ispitId);
    }
}