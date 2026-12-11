package gesthotel;

import java.sql.*;

public class AuthService {

    public static String authentifier(
            String login, String password)
            throws SQLException {

        String sql = "SELECT ROLE FROM UTILISATEUR "
                + "WHERE LOGIN = ? AND MOT_DE_PASSE = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("ROLE");
                }

                return null;
            }
        }
    }
}
