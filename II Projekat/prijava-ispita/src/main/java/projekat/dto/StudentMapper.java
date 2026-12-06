package projekat.dto;

import projekat.model.Student;

public class StudentMapper {

    // Pretvara model studenta u DTO za odgovor klijentu.
    public static StudentOdgovorDTO uOdgovorDTO(Student student)
    {

        return new StudentOdgovorDTO(
                student.getId(),
                student.getBrojIndeksa(),
                student.getIme(),
                student.getPrezime(),
                student.getStanjeRacuna()
        );
    }

    // Pretvara DTO zahteva u model studenta.
    public static Student uModel(StudentZahtevDTO zahtev)
    {

        if (zahtev == null) {
            throw new IllegalArgumentException("Zahtev nije prosledjen.");
        }

        Student student = new Student();

        student.setBrojIndeksa(zahtev.getBrojIndeksa());
        student.setIme(zahtev.getIme());
        student.setPrezime(zahtev.getPrezime());
        student.setStanjeRacuna(zahtev.getStanjeRacuna());

        return student;
    }
}