package projekat.service;

import projekat.dao.StudentDAO;
import projekat.baza.Konekcija;
import projekat.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();

    // Pronalazi studenta po ID-u uz upravljanje transakcijom.
    public Student pronadjiPoId(Long id) throws SQLException
    {

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                Student student = studentDAO.pronadjiPoId(konekcija, id);

                konekcija.commit();

                return student;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
    // Vraca listu studenata sa stranicenjem uz upravljanje transakcijom.
    public List<Student> pronadjiSve(int stranica, int velicina) throws SQLException
    {
        if (stranica < 0 || velicina <= 0) {
            throw new IllegalArgumentException(
                    "Neispravni parametri stranicenja.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                List<Student> studenti = studentDAO.pronadjiSve(konekcija, stranica, velicina);

                konekcija.commit();

                return studenti;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
    // Dodaje novog studenta nakon validacije podataka i vraca njegov ID.
    public Long dodajStudenta(Student student) throws SQLException
    {
        validirajStudenta(student);

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                Long id = studentDAO.dodajStudenta(konekcija, student);

                konekcija.commit();

                return id;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
    // Menja podatke postojeceg studenta nakon validacije.
    public boolean izmeniStudenta(Student student) throws SQLException
    {
        validirajStudenta(student);

        if (student.getId() == null || student.getId() <= 0) {
            throw new IllegalArgumentException("Neispravan ID studenta.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                boolean izmenjen = studentDAO.izmeniStudenta(konekcija, student);

                konekcija.commit();

                return izmenjen;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
    // Brise studenta po ID-u uz validaciju i upravljanje transakcijom.
    public boolean obrisiStudenta(Long id) throws SQLException
    {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Neispravan ID studenta.");
        }

        try (Connection konekcija = Konekcija.otvoriKonekciju()) {

            konekcija.setAutoCommit(false);

            try {
                boolean obrisan = studentDAO.obrisiStudenta(konekcija, id);

                konekcija.commit();

                return obrisan;

            } catch (SQLException | RuntimeException e) {

                konekcija.rollback();

                throw e;
            }
        }
    }
    // Proverava ispravnost podataka studenta.
    private void validirajStudenta(Student student) {

        if (student == null) {
            throw new IllegalArgumentException("Student nije prosledjen.");
        }

        if (student.getBrojIndeksa() == null ||
                student.getBrojIndeksa().isBlank()) {
            throw new IllegalArgumentException("Broj indeksa je obavezan.");
        }

        if (student.getIme() == null || student.getIme().isBlank()) {
            throw new IllegalArgumentException("Ime je obavezno.");
        }

        if (student.getPrezime() == null || student.getPrezime().isBlank()) {
            throw new IllegalArgumentException("Prezime je obavezno.");
        }

        if (student.getStanjeRacuna() == null ||
                student.getStanjeRacuna().signum() < 0) {
            throw new IllegalArgumentException("Neispravno stanje racuna.");
        }

        if (student.getBrojIndeksa().length() > 20) {
            throw new IllegalArgumentException(
                    "Broj indeksa ne sme imati vise od 20 karaktera.");
        }

        if (student.getIme().length() > 50) {
            throw new IllegalArgumentException(
                    "Ime ne sme imati vise od 50 karaktera.");
        }

        if (student.getPrezime().length() > 50) {
            throw new IllegalArgumentException(
                    "Prezime ne sme imati vise od 50 karaktera.");
        }

        if (student.getStanjeRacuna().compareTo(
                new BigDecimal("99999999.99")) > 0 ||
                student.getStanjeRacuna().stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Neispravan iznos stanja racuna.");
        }
    }

}