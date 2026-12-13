package projekat.mapper;

import projekat.dto.StudentOdgovorDTO;
import projekat.dto.StudentZahtevDTO;
import projekat.model.Student;

public final class StudentMapper {

    private StudentMapper() {
    }

    // Mapiranje entiteta studenta u DTO odgovor.
    public static StudentOdgovorDTO uOdgovorDTO(Student student) {

        return new StudentOdgovorDTO(
                student.getId(),
                student.getBrojIndeksa(),
                student.getIme(),
                student.getPrezime(),
                student.getStanjeRacuna()
        );
    }

    // Mapiranje DTO zahteva u entitet studenta.
    public static Student uModel(StudentZahtevDTO zahtev) {

        Student student = new Student();

        student.setBrojIndeksa(zahtev.getBrojIndeksa());
        student.setIme(zahtev.getIme());
        student.setPrezime(zahtev.getPrezime());
        student.setStanjeRacuna(zahtev.getStanjeRacuna());

        return student;
    }
}