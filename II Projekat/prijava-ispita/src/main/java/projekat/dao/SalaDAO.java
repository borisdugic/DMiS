package projekat.dao;

import projekat.model.Sala;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalaDAO {

    // Pronalazi salu na osnovu njenog ID-a.
    public Sala pronadjiPoId(Connection konekcija, Long id) throws SQLException {

        String sql = "SELECT * FROM sala WHERE id = ?";

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Sala(
                            rs.getLong("id"),
                            rs.getString("naziv"),
                            rs.getInt("kapacitet")
                    );
                }
            }
        }

        return null;
    }

    // Vraca listu svih sala.
    public List<Sala> pronadjiSve(Connection konekcija) throws SQLException {

        String sql = "SELECT * FROM sala ORDER BY id";

        List<Sala> sale = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sale.add(new Sala(
                        rs.getLong("id"),
                        rs.getString("naziv"),
                        rs.getInt("kapacitet")
                ));
            }
        }

        return sale;
    }

    // Vraca listu sala dodeljenih odredjenom ispitu.
    public List<Sala> pronadjiPoIspitu(Connection konekcija, Long ispitId) throws SQLException {

        String sql = """
                SELECT s.*
                FROM sala s
                JOIN ispit_sala isp ON s.id = isp.sala_id
                WHERE isp.ispit_id = ?
                ORDER BY s.id
                """;

        List<Sala> sale = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sale.add(new Sala(
                            rs.getLong("id"),
                            rs.getString("naziv"),
                            rs.getInt("kapacitet")
                    ));
                }
            }
        }

        return sale;
    }
}