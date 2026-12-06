package projekat.dao;

import projekat.model.IspitniRok;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IspitniRokDAO {

    // Pronalazi ispitni rok na osnovu njegovog ID-a.
    public IspitniRok pronadjiPoId(Connection konekcija, Long id)
            throws SQLException {

        String sql = "SELECT * FROM ispitni_rok WHERE id = ?";

        try (PreparedStatement ps = konekcija.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new IspitniRok(
                            rs.getLong("id"),
                            rs.getString("naziv"),
                            rs.getObject("pocetak_prijave", LocalDate.class),
                            rs.getObject("kraj_prijave", LocalDate.class),
                            rs.getObject("pocetak_roka", LocalDate.class),
                            rs.getObject("kraj_roka", LocalDate.class)
                    );
                }
            }
        }

        return null;
    }

    // Vraca listu svih ispitnih rokova.
    public List<IspitniRok> pronadjiSve(Connection konekcija)
            throws SQLException {

        String sql = "SELECT * FROM ispitni_rok ORDER BY id";

        List<IspitniRok> rokovi = new ArrayList<>();

        try (PreparedStatement ps = konekcija.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rokovi.add(new IspitniRok(
                        rs.getLong("id"),
                        rs.getString("naziv"),
                        rs.getObject("pocetak_prijave", LocalDate.class),
                        rs.getObject("kraj_prijave", LocalDate.class),
                        rs.getObject("pocetak_roka", LocalDate.class),
                        rs.getObject("kraj_roka", LocalDate.class)
                ));
            }
        }

        return rokovi;
    }
}