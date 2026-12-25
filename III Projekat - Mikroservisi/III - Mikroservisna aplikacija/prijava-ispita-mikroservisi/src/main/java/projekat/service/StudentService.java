package projekat.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import projekat.model.Student;
import projekat.repository.StudentRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Pronalazenje studenta prema ID-u.
    @Transactional(readOnly = true)
    public Student pronadjiPoId(Long id) {

        validirajId(id);

        return studentRepository.findById(id).orElse(null);
    }

    // Pronalazenje svih studenata uz stranicenje.
    @Transactional(readOnly = true)
    public List<Student> pronadjiSve(int stranica, int velicina) {

        validirajStranicenje(stranica, velicina);

        Pageable pageable = PageRequest.of(
                stranica,
                velicina,
                Sort.by("id").ascending()
        );

        return studentRepository.findAll(pageable).getContent();
    }

    // Dodavanje novog studenta.
    @Transactional
    public Long dodajStudenta(Student student) {

        validirajStudenta(student);

        student.setId(null);

        return studentRepository.save(student).getId();
    }

    // Izmena podataka postojeceg studenta.
    @Transactional
    public boolean izmeniStudenta(Long id, Student student) {

        validirajId(id);
        validirajStudenta(student);

        Student postojeci = studentRepository.findById(id)
                .orElse(null);

        if (postojeci == null) {
            return false;
        }

        postojeci.setBrojIndeksa(student.getBrojIndeksa());
        postojeci.setIme(student.getIme());
        postojeci.setPrezime(student.getPrezime());
        postojeci.setStanjeRacuna(student.getStanjeRacuna());

        return true;
    }

    // Brisanje postojeceg studenta.
    @Transactional
    public boolean obrisiStudenta(Long id) {

        validirajId(id);

        Student student = studentRepository.findById(id)
                .orElse(null);

        if (student == null) {
            return false;
        }

        studentRepository.delete(student);

        return true;
    }

    // Validacija identifikatora studenta.
    private void validirajId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID studenta mora biti pozitivan."
            );
        }
    }

    // Validacija parametara stranicenja.
    private void validirajStranicenje(int stranica, int velicina) {

        if (stranica < 0) {
            throw new IllegalArgumentException(
                    "Broj stranice ne moze biti negativan."
            );
        }

        if (velicina <= 0) {
            throw new IllegalArgumentException(
                    "Velicina stranice mora biti pozitivna."
            );
        }
    }

    // Validacija podataka o studentu.
    private void validirajStudenta(Student student) {

        if (student == null) {
            throw new IllegalArgumentException(
                    "Podaci o studentu su obavezni."
            );
        }

        if (student.getBrojIndeksa() == null
                || student.getBrojIndeksa().isBlank()
                || student.getBrojIndeksa().length() > 20) {

            throw new IllegalArgumentException(
                    "Broj indeksa mora imati od 1 do 20 karaktera."
            );
        }

        if (student.getIme() == null
                || student.getIme().isBlank()
                || student.getIme().length() > 50) {

            throw new IllegalArgumentException(
                    "Ime mora imati od 1 do 50 karaktera."
            );
        }

        if (student.getPrezime() == null
                || student.getPrezime().isBlank()
                || student.getPrezime().length() > 50) {

            throw new IllegalArgumentException(
                    "Prezime mora imati od 1 do 50 karaktera."
            );
        }

        BigDecimal stanjeRacuna = student.getStanjeRacuna();

        if (stanjeRacuna == null
                || stanjeRacuna.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Stanje racuna ne moze biti negativno ili prazno."
            );
        }

        if (stanjeRacuna.compareTo(
                new BigDecimal("99999999.99")) > 0) {

            throw new IllegalArgumentException(
                    "Stanje racuna premasuje dozvoljenu vrednost."
            );
        }

        if (stanjeRacuna.stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Stanje racuna moze imati najvise dve decimale."
            );
        }
    }
}