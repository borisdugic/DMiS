package projekat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.model.Student;
import projekat.repository.StudentRepository;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

@Service
public class RacunService {

    private final StudentRepository studentRepository;

    public RacunService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Zaduzivanje studentskog racuna za prijavu ispita.
    @Transactional
    public Student zaduziRacun(Long studentId, BigDecimal iznos) {

        // Provera identifikatora studenta.
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException(
                    "ID studenta mora biti pozitivan."
            );
        }

        // Provera ispravnosti iznosa zaduzenja.
        if (iznos == null
                || iznos.compareTo(BigDecimal.ZERO) <= 0
                || iznos.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Iznos zaduzenja mora biti pozitivan i imati najvise dve decimale."
            );
        }

        // Pronalazenje studenta uz pesimisticko zakljucavanje.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(studentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // Provera raspolozivih sredstava na racunu.
        if (student.getStanjeRacuna().compareTo(iznos) < 0) {

            throw new IllegalStateException(
                    "Student nema dovoljno sredstava na racunu."
            );
        }

        // Umanjenje stanja studentskog racuna.
        student.setStanjeRacuna(
                student.getStanjeRacuna().subtract(iznos)
        );

        return studentRepository.save(student);
    }

    // Povracaj naknade na studentski racun.
    @Transactional
    public void vratiNaknadu(Long studentId, BigDecimal iznos) {

        // Provera identifikatora studenta.
        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException(
                    "ID studenta mora biti pozitivan."
            );
        }

        // Provera ispravnosti iznosa povracaja.
        if (iznos == null
                || iznos.compareTo(BigDecimal.ZERO) <= 0
                || iznos.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Iznos povracaja mora biti pozitivan i imati najvise dve decimale."
            );
        }

        // Pronalazenje studenta uz pesimisticko zakljucavanje.
        Student student = studentRepository
                .pronadjiPoIdSaZakljucavanjem(studentId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Student nije pronadjen."
                ));

        // Uvecanje stanja studentskog racuna.
        student.setStanjeRacuna(
                student.getStanjeRacuna().add(iznos)
        );

        studentRepository.save(student);
    }
}