
package gesthotel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            "jdbc:oracle:thin:@//localhost:1521/XEPDB1",
            "GESTHOTEL",
            System.getenv("GESTHOTEL_PASSWORD")
        );
    }

    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Connexion Oracle reussie !");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}