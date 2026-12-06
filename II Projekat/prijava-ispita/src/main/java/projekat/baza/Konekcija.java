package projekat.baza;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Konekcija {

    private static final String URL = "jdbc:mysql://localhost:3306/prijava_ispita_358";
    private static final String KORISNICKO_IME = "root";
    private static final String LOZINKA = "";

    public static Connection otvoriKonekciju() throws SQLException {
        return DriverManager.getConnection(URL, KORISNICKO_IME, LOZINKA);
    }
}