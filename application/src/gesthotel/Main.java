package gesthotel;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.SQLException;
public class Main extends Application {
 @Override public void start(Stage stage) {
  Label titre = new Label("GestHotel");
  titre.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");
  Label sousTitre = new Label("Systeme de gestion hoteliere");
  TextField login = new TextField(); login.setPromptText("Nom d'utilisateur"); login.setMaxWidth(280);
  PasswordField password = new PasswordField(); password.setPromptText("Mot de passe"); password.setMaxWidth(280);
  Label message = new Label(); message.setStyle("-fx-text-fill: red;");
  Button connexion = new Button("Se connecter"); connexion.setPrefWidth(280);
  connexion.setStyle("-fx-background-color: #1e3a5f; -fx-text-fill: white; -fx-padding: 12px;");
  connexion.setOnAction(e -> {
   if (login.getText().isBlank() || password.getText().isBlank()) {message.setText("Veuillez remplir les champs."); return;}
   try {
    String role = AuthService.authentifier(login.getText(),password.getText());
    if (role != null) afficherDashboard(stage, login.getText(), role);
    else message.setText("Identifiants incorrects.");
   } catch (SQLException ex) {message.setText("Erreur de connexion Oracle."); ex.printStackTrace();}
  });
  VBox root = new VBox(20); root.setAlignment(Pos.CENTER); root.setStyle("-fx-background-color: #f4f6f9;");
  root.getChildren().addAll(titre,sousTitre,login,password,connexion,message);
  stage.setTitle("GestHotel - Connexion"); stage.setScene(new Scene(root,900,600)); stage.centerOnScreen(); stage.show();
 }
 public void afficherDashboard(Stage stage,String login,String role) {
  Label logo = new Label("GestHotel"); logo.setStyle("-fx-font-size: 26px; -fx-text-fill: white; -fx-font-weight: bold;");
  VBox menu = new VBox(15); menu.setPadding(new Insets(25)); menu.setPrefWidth(230); menu.setStyle("-fx-background-color: #1e3a5f;"); menu.getChildren().add(logo);
  StackPane contenu = new StackPane(); contenu.getChildren().add(Dashboard.afficher(login,role));
  String[] modules = {"Tableau de bord","Reservations","Chambres","Nettoyages","Clients","Paiements","Historiques","Alertes","Deconnexion"};
  for(String module:modules) {
   Button bouton = new Button(module); bouton.setMaxWidth(Double.MAX_VALUE); bouton.setAlignment(Pos.CENTER_LEFT);
   bouton.setStyle("-fx-background-color: #2d4b70; -fx-text-fill: white; -fx-padding: 12px; -fx-cursor: hand;");
   bouton.setOnAction(e -> {
    if(module.equals("Deconnexion")) start(stage);
    else if(module.equals("Tableau de bord")) contenu.getChildren().setAll(Dashboard.afficher(login,role));
    else if(module.equals("Reservations")) contenu.getChildren().setAll(ReservationView.afficher());
    else if(module.equals("Chambres")) contenu.getChildren().setAll(ChambreView.afficher());
    else if(module.equals("Nettoyages")) contenu.getChildren().setAll(NettoyageView.afficher());
    else if(module.equals("Clients")) contenu.getChildren().setAll(ClientView.afficher());
    else if(module.equals("Paiements")) contenu.getChildren().setAll(FinalViews.paiements());
    else if(module.equals("Historiques")) contenu.getChildren().setAll(FinalViews.historiques());
    else if(module.equals("Alertes")) contenu.getChildren().setAll(FinalViews.alertes());
    else {Label label = new Label(module); label.setStyle("-fx-font-size: 28px;"); contenu.getChildren().setAll(label);}
   }); menu.getChildren().add(bouton);
  }
  BorderPane root = new BorderPane(); root.setLeft(menu); root.setCenter(contenu); root.setStyle("-fx-background-color: #f4f6f9;");
  stage.setTitle("GestHotel - Tableau de bord"); stage.setScene(new Scene(root,1200,750)); stage.centerOnScreen();
 }
 public static void main(String[] args) {launch(args);}
}
