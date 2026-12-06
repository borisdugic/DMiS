package projekat.dao;

import projekat.model.Student;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.math.BigDecimal;

public class StudentDAO {

    // Pronalazi studenta po ID i vraca null ako student ne postoji
    public Student pronadjiPoId(Connection konekcija, Long id) throws SQLException
    {
        String sql = "SELECT * FROM student WHERE id = ?";

        try (PreparedStatement upit = konekcija.prepareStatement(sql)) {

            upit.setLong(1, id);

            try (ResultSet rezultat = upit.executeQuery()) {

                if (rezultat.next()) {
                    return new Student(
                            rezultat.getLong("id"),
                            rezultat.getString("broj_indeksa"),
                            rezultat.getString("ime"),
                            rezultat.getString("prezime"),
                            rezultat.getBigDecimal("stanje_racuna"),
                            rezultat.getLong("version")
                    );
                }

                return null;
            }
        }
    }

    // Vraca listu studenata iz baze sa primenjenim stranicenjem rezultata.
    public List<Student> pronadjiSve(Connection konekcija, int stranica, int velicina) throws SQLException
    {
        List<Student> studenti = new ArrayList<>();

        String sql = "SELECT * FROM student ORDER BY id LIMIT ? OFFSET ?";

        try (PreparedStatement upit = konekcija.prepareStatement(sql)) {

            upit.setInt(1, velicina);
            upit.setInt(2, stranica * velicina);

            try (ResultSet rezultat = upit.executeQuery()) {

                while (rezultat.next()) {

                    Student student = new Student(
                            rezultat.getLong("id"),
                            rezultat.getString("broj_indeksa"),
                            rezultat.getString("ime"),
                            rezultat.getString("prezime"),
                            rezultat.getBigDecimal("stanje_racuna"),
                            rezultat.getLong("version")
                    );

                    studenti.add(student);
                }
            }
        }

        return studenti;
    }

    // Dodaje novog studenta u bazu i vraca njegov generisani identifikator.
    public Long dodajStudenta(Connection konekcija, Student student) throws SQLException
    {
        String sql = "INSERT INTO student (broj_indeksa, ime, prezime, stanje_racuna) VALUES (?, ?, ?, ?)";

        try (PreparedStatement upit = konekcija.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            upit.setString(1, student.getBrojIndeksa());
            upit.setString(2, student.getIme());
            upit.setString(3, student.getPrezime());
            upit.setBigDecimal(4, student.getStanjeRacuna());

            upit.executeUpdate();

            try (ResultSet rezultat = upit.getGeneratedKeys()) {

                if (rezultat.next()) {
                    return rezultat.getLong(1);
                }

                throw new SQLException("Identifikator studenta nije generisan.");
            }
        }
    }

    // Menja podatke postojeceg studenta i vraca da li je izmena uspesna.
    public boolean izmeniStudenta(Connection konekcija, Student student) throws SQLException
    {
        String sql = "UPDATE student SET broj_indeksa = ?, ime = ?, prezime = ?, stanje_racuna = ?, version = version + 1 WHERE id = ?";

        try (PreparedStatement upit = konekcija.prepareStatement(sql)) {

            upit.setString(1, student.getBrojIndeksa());
            upit.setString(2, student.getIme());
            upit.setString(3, student.getPrezime());
            upit.setBigDecimal(4, student.getStanjeRacuna());
            upit.setLong(5, student.getId());

            return upit.executeUpdate() > 0;
        }
    }

    // Brise studenta po identifikatoru i vraca da li je brisanje uspesno.
    public boolean obrisiStudenta(Connection konekcija, Long id) throws SQLException
    {
        String sql = "DELETE FROM student WHERE id = ?";

        try (PreparedStatement upit = konekcija.prepareStatement(sql)) {

            upit.setLong(1, id);

            return upit.executeUpdate() > 0;
        }
    }
    // Azurira stanje racuna studenta.
    public boolean azurirajStanjeRacuna(Connection konekcija, Long studentId, BigDecimal novoStanje) throws SQLException {

        String sql = """
            UPDATE student
            SET stanje_racuna = ?,
                version = version + 1
            WHERE id = ?
            """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setBigDecimal(1, novoStanje);
            ps.setLong(2, studentId);

            return ps.executeUpdate() > 0;
        }
    }
    // Pronalazi studenta i zakljucava njegov red u bazi.
    // PESIMISTICKO ZAKLJUCIVANJE

    public Student pronadjiPoIdSaZakljucavanjem(
            Connection konekcija, Long id)
            throws SQLException {

        String sql = """
            SELECT * FROM student
            WHERE id = ?
            FOR UPDATE
            """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Student(
                            rs.getLong("id"),
                            rs.getString("broj_indeksa"),
                            rs.getString("ime"),
                            rs.getString("prezime"),
                            rs.getBigDecimal("stanje_racuna"),
                            rs.getLong("version")
                    );
                }
            }
        }

        return null;
    }

    // Azurira stanje racuna samo ako verzija studenta nije promenjena.
    // OPTIMISTICKO ZAKLJUCAVANJE
    public boolean azurirajStanjeRacunaSaVerzijom(
            Connection konekcija, Long studentId,
            BigDecimal novoStanje, Long version)
            throws SQLException {

        String sql = """
            UPDATE student
            SET stanje_racuna = ?,
                version = version + 1
            WHERE id = ? AND version = ?
            """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setBigDecimal(1, novoStanje);
            ps.setLong(2, studentId);
            ps.setLong(3, version);

            return ps.executeUpdate() > 0;
        }
    }
}