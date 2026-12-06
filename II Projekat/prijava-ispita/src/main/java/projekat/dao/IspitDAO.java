package projekat.dao;

import projekat.model.Ispit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class IspitDAO {

    // Pronalazi ispit na osnovu njegovog ID-a.
    public Ispit pronadjiPoId(Connection konekcija, Long id) throws SQLException {

        String sql = "SELECT * FROM ispit WHERE id = ?";

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Ispit(
                            rs.getLong("id"),
                            rs.getString("naziv"),
                            rs.getString("nastavnik"),
                            rs.getObject("datum_vreme", LocalDateTime.class),
                            rs.getLong("ispitni_rok_id"),
                            rs.getLong("version")
                    );
                }
            }
        }

        return null;
    }

    // Vraca listu svih ispita.
    public List<Ispit> pronadjiSve(Connection konekcija) throws SQLException {

        String sql = "SELECT * FROM ispit ORDER BY id";

        List<Ispit> ispiti = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ispiti.add(new Ispit(
                        rs.getLong("id"),
                        rs.getString("naziv"),
                        rs.getString("nastavnik"),
                        rs.getObject("datum_vreme", LocalDateTime.class),
                        rs.getLong("ispitni_rok_id"),
                        rs.getLong("version")
                ));
            }
        }

        return ispiti;
    }

    // Dodaje novi ispit i vraca njegov generisani ID.
    public Long dodajIspit(Connection konekcija, Ispit ispit) throws SQLException {

        String sql = """
                INSERT INTO ispit
                (naziv, nastavnik, datum_vreme, ispitni_rok_id)VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ispit.getNaziv());
            ps.setString(2, ispit.getNastavnik());
            ps.setObject(3, ispit.getDatumVreme());
            ps.setLong(4, ispit.getIspitniRokId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }

        throw new SQLException("ID ispita nije generisan.");
    }

    // Menja podatke postojeceg ispita.
    public boolean izmeniIspit(Connection konekcija, Ispit ispit) throws SQLException {

        String sql = """
                UPDATE ispit
                SET naziv = ?,
                    nastavnik = ?,
                    datum_vreme = ?,
                    ispitni_rok_id = ?,
                    version = version + 1
                WHERE id = ?
                """;

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setString(1, ispit.getNaziv());
            ps.setString(2, ispit.getNastavnik());
            ps.setObject(3, ispit.getDatumVreme());
            ps.setLong(4, ispit.getIspitniRokId());
            ps.setLong(5, ispit.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // Brise ispit na osnovu njegovog ID-a.
    public boolean obrisiIspit(Connection konekcija, Long id) throws SQLException {

        String sql = "DELETE FROM ispit WHERE id = ?";

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;
        }
    }
}