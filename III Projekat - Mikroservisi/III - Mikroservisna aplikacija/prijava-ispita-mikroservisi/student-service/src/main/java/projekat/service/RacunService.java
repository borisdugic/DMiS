package projekat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.dto.ZaduzenjeZahtevDTO;
import projekat.model.Student;
import projekat.model.Zaduzenje;
import projekat.repository.StudentRepository;
import projekat.repository.ZaduzenjeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class RacunService {

    private final StudentRepository studentRepository;
    private final ZaduzenjeRepository zaduzenjeRepository;

    public RacunService(
            StudentRepository studentRepository,
            ZaduzenjeRepository zaduzenjeRepository) {

        this.studentRepository = studentRepository;
        this.zaduzenjeRepository = zaduzenjeRepository;
    }

    // Zaduzivanje studentskog racuna i evidentiranje operacije.
    @Transactional
    public Student zaduziRacun(
            Long studentId, ZaduzenjeZahtevDTO zahtev) {

        // Provera identifikatora studenta.
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException(
                    "ID studenta mora biti pozitivan."
            );
        }

        // Pronalazenje studenta uz pesimisticko zakljucavanje.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(studentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // Provera da li je operacija vec izvrsena.
        Optional<Zaduzenje> postojeceZaduzenje =
                zaduzenjeRepository.findByOperacijaId(
                        zahtev.operacijaId()
                );

        if (postojeceZaduzenje.isPresent()) {

            Zaduzenje postojece = postojeceZaduzenje.get();

            if (!postojece.getStudentId().equals(studentId)
                    || !postojece.getIspitId().equals(zahtev.ispitId())
                    || postojece.getIznos().compareTo(zahtev.iznos()) != 0
                    || postojece.isNovacVracen()) {

                throw new IllegalStateException(
                        "Operacija zaduzenja nije dozvoljena."
                );
            }

            return student;
        }

        // Provera raspolozivih sredstava na racunu.
        BigDecimal iznos = zahtev.iznos();

        if (student.getStanjeRacuna().compareTo(iznos) < 0) {

            throw new IllegalStateException(
                    "Student nema dovoljno sredstava na racunu."
            );
        }

        // Umanjenje stanja studentskog racuna.
        student.setStanjeRacuna(
                student.getStanjeRacuna().subtract(iznos)
        );

        // Kreiranje evidencije zaduzenja.
        Zaduzenje zaduzenje = new Zaduzenje();

        zaduzenje.setOperacijaId(zahtev.operacijaId());
        zaduzenje.setStudentId(studentId);
        zaduzenje.setIspitId(zahtev.ispitId());
        zaduzenje.setIznos(iznos);
        zaduzenje.setDatumZaduzenja(LocalDateTime.now());
        zaduzenje.setNovacVracen(false);

        zaduzenjeRepository.save(zaduzenje);

        return studentRepository.save(student);
    }

    // Povracaj naknade na osnovu evidentiranog zaduzenja.
    @Transactional
    public boolean vratiNaknadu(String operacijaId) {

        // Provera identifikatora operacije.
        if (operacijaId == null || operacijaId.isBlank()) {

            throw new IllegalArgumentException(
                    "Identifikator operacije je obavezan."
            );
        }

        // Pronalazenje i zakljucavanje zaduzenja.
        Zaduzenje zaduzenje = zaduzenjeRepository
                .pronadjiSaZakljucavanjem(operacijaId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Zaduzenje nije pronadjeno."
                ));

        // Sprecavanje dvostrukog povracaja novca.
        if (zaduzenje.isNovacVracen()) {
            return false;
        }

        // Pronalazenje i zakljucavanje studentskog racuna.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(
                        zaduzenje.getStudentId()
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // Povracaj prethodno naplacenog iznosa.
        student.setStanjeRacuna(
                student.getStanjeRacuna().add(zaduzenje.getIznos())
        );

        // Evidentiranje uspesnog povracaja.
        zaduzenje.setNovacVracen(true);

        studentRepository.save(student);
        zaduzenjeRepository.save(zaduzenje);

        return true;
    }
}