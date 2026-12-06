package projekat.dao;

import projekat.model.PrijavaIspita;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import projekat.model.PrijavljeniStudent;

public class PrijavaIspitaDAO {

    // Pronalazi prijavu na osnovu ID-a studenta i ispita.
    public PrijavaIspita pronadjiPrijavu(Connection konekcija, Long studentId, Long ispitId) throws SQLException
    {

        String sql = """
                SELECT * FROM prijava_ispita
                WHERE student_id = ? AND ispit_id = ?
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, studentId);
            ps.setLong(2, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new PrijavaIspita(
                            rs.getLong("id"),
                            rs.getLong("student_id"),
                            rs.getLong("ispit_id"),
                            rs.getObject("sala_id", Long.class),
                            rs.getObject("datum_prijave", LocalDateTime.class),
                            rs.getBigDecimal("naknada")
                    );
                }
            }
        }

        return null;
    }

    // Dodaje novu prijavu ispita i vraca njen ID.
    public Long dodajPrijavu(Connection konekcija, PrijavaIspita prijava) throws SQLException
    {

        String sql = """
                INSERT INTO prijava_ispita
                (student_id, ispit_id, sala_id, datum_prijave, naknada)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, prijava.getStudentId());
            ps.setLong(2, prijava.getIspitId());

            if (prijava.getSalaId() == null) {
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(3, prijava.getSalaId());
            }

            ps.setObject(4, prijava.getDatumPrijave());
            ps.setBigDecimal(5, prijava.getNaknada());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("ID prijave nije generisan.");
    }

    // Brise postojecu prijavu ispita.
    public boolean obrisiPrijavu(Connection konekcija, Long id) throws SQLException
    {

        String sql = "DELETE FROM prijava_ispita WHERE id = ?";

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        }
    }

    // Vraca ukupan broj prijavljenih studenata za ispit.
    public int prebrojPrijavePoIspitu(Connection konekcija, Long ispitId) throws SQLException
    {

        String sql = """
                SELECT COUNT(*) FROM prijava_ispita
                WHERE ispit_id = ?
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return rs.getInt(1);
            }
        }
    }

    // Vraca broj prijavljenih ispita studenta u odredjenom roku.
    public int prebrojPrijavePoStudentuIRoku(Connection konekcija, Long studentId, Long rokId) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM prijava_ispita p
                JOIN ispit i ON p.ispit_id = i.id
                WHERE p.student_id = ? AND i.ispitni_rok_id = ?
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, studentId);
            ps.setLong(2, rokId);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                return rs.getInt(1);
            }
        }
    }
    // Vraca sve prijave za odredjeni ispit.
    public List<PrijavaIspita> pronadjiPoIspitu(Connection konekcija, Long ispitId) throws SQLException
    {

        String sql = """
            SELECT * FROM prijava_ispita
            WHERE ispit_id = ?
            ORDER BY datum_prijave, id
            """;

        List<PrijavaIspita> prijave = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    prijave.add(new PrijavaIspita(
                            rs.getLong("id"),
                            rs.getLong("student_id"),
                            rs.getLong("ispit_id"),
                            rs.getObject("sala_id", Long.class),
                            rs.getObject("datum_prijave", LocalDateTime.class),
                            rs.getBigDecimal("naknada")
                    ));
                }
            }
        }

        return prijave;
    }

    // Dodeljuje salu prijavljenom studentu.
    public boolean dodeliSalu(Connection konekcija, Long prijavaId, Long salaId) throws SQLException
    {
        String sql = """
            UPDATE prijava_ispita
            SET sala_id = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, salaId);
            ps.setLong(2, prijavaId);

            return ps.executeUpdate() > 0;
        }
    }
    // Vraca listu prijavljenih studenata za odredjeni ispit.
    public List<PrijavljeniStudent> pronadjiPrijavljeneStudente(
            Connection konekcija, Long ispitId)
            throws SQLException {

        String sql = """
            SELECT s.broj_indeksa,
                   s.ime,
                   s.prezime,
                   p.datum_prijave,
                   sa.naziv AS naziv_sale
            FROM prijava_ispita p
            JOIN student s ON p.student_id = s.id
            LEFT JOIN sala sa ON p.sala_id = sa.id
            WHERE p.ispit_id = ?
            ORDER BY s.prezime, s.ime, s.broj_indeksa
            """;

        List<PrijavljeniStudent> studenti = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    studenti.add(new PrijavljeniStudent(
                            rs.getString("broj_indeksa"),
                            rs.getString("ime"),
                            rs.getString("prezime"),
                            rs.getObject("datum_prijave", LocalDateTime.class),
                            rs.getString("naziv_sale")
                    ));
                }
            }
        }

        return studenti;
    }

}