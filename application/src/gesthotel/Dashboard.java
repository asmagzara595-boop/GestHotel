package gesthotel;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.sql.*;

public class Dashboard {

    public static VBox afficher(String login, String role) {

        VBox page = new VBox(25);
        page.setPadding(new Insets(35));

        Label titre = new Label("Tableau de bord");
        titre.setStyle("-fx-font-size: 30px;"
                + "-fx-font-weight: bold;");

        Label bienvenue = new Label(
                "Bienvenue " + login + " | " + role);

        GridPane grille = new GridPane();
        grille.setHgap(20);
        grille.setVgap(20);

        grille.add(carte("Chambres disponibles",
            "SELECT COUNT(*) FROM CHAMBRE WHERE STATUT='DISPONIBLE'",
            "#16a34a"), 0, 0);

        grille.add(carte("Chambres occupees",
            "SELECT COUNT(*) FROM CHAMBRE WHERE STATUT='OCCUPEE'",
            "#2563eb"), 1, 0);

        grille.add(carte("Chambres en maintenance",
            "SELECT COUNT(*) FROM CHAMBRE WHERE STATUT='MAINTENANCE'",
            "#ea580c"), 0, 1);

        grille.add(carte("Reservations confirmees",
            "SELECT COUNT(*) FROM RESERVATION WHERE STATUT='CONFIRMEE'",
            "#7c3aed"), 1, 1);

        grille.add(carte("Nettoyages programmes",
            "SELECT COUNT(*) FROM NETTOYAGE WHERE ETATNET='PROGRAMMER'",
            "#0891b2"), 0, 2);

        grille.add(carte("Nettoyages termines",
            "SELECT COUNT(*) FROM NETTOYAGE WHERE ETATNET='TERMINER'",
            "#16a34a"), 1, 2);

        page.getChildren().addAll(titre, bienvenue, grille);

        return page;
    }

    private static VBox carte(
            String titre, String sql, String couleur) {

        Label nom = new Label(titre);
        Label valeur = new Label(compter(sql));

        valeur.setStyle("-fx-font-size: 36px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + couleur + ";");

        VBox box = new VBox(15, nom, valeur);
        box.setPadding(new Insets(25));
        box.setPrefSize(350, 145);

        box.setStyle("-fx-background-color: white;"
                + "-fx-background-radius: 12;"
                + "-fx-border-color: #e2e8f0;"
                + "-fx-border-radius: 12;");

        return box;
    }

    private static String compter(String sql) {

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return String.valueOf(rs.getInt(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "Erreur";
    }
}