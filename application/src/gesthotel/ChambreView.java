package gesthotel;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import java.sql.*;
import java.math.BigDecimal;

public class ChambreView {
    private final TableView<String[]> table = new TableView<>();
    private final TextField numero = champ("Numero"), type = champ("Type"), capacite = champ("Capacite min."), position = champ("Position mer"), prix = champ("Prix max.");
    private final ComboBox<String> statut = new ComboBox<>();
    private final Label message = new Label();
    public static VBox afficher() { return new ChambreView().page(); }
    private static TextField champ(String nom) { TextField t=new TextField(); t.setPromptText(nom); t.setPrefWidth(125); return t; }
    private VBox page() {
        Label titre=new Label("Gestion des chambres"); titre.setStyle("-fx-font-size:28px;-fx-font-weight:bold;");
        statut.getItems().addAll("Tous","DISPONIBLE","OCCUPEE","MAINTENANCE"); statut.setValue("Tous");
        FlowPane filtres=new FlowPane(10,10,numero,type,capacite,position,prix,statut,bouton("Rechercher",this::charger),bouton("Actualiser",()->{numero.clear();type.clear();capacite.clear();position.clear();prix.clear();statut.setValue("Tous");charger();}));
        colonnes(table,"Numero","Type","Prix / nuit","Capacite","Position mer","Statut");
        FlowPane actions=new FlowPane(10,10,bouton("Ajouter",()->formulaire(false)),bouton("Modifier",()->formulaire(true)),bouton("Supprimer",()->simple("SUPPRIMER_CHAMBRE")),bouton("Maintenance",()->simple("METTRE_CHAMBRE_MAINTENANCE")),bouton("Fin maintenance",()->simple("TERMINER_MAINTENANCE")),bouton("Equipements",this::equipements),bouton("Transferer",this::transfert));
        VBox root=new VBox(18,titre,filtres,table,actions,message);root.setPadding(new Insets(25));VBox.setVgrow(table,Priority.ALWAYS);charger();return root;
    }
    private static void colonnes(TableView<String[]> t,String... noms){for(int i=0;i<noms.length;i++){final int j=i;TableColumn<String[],String> col=new TableColumn<>(noms[i]);col.setCellValueFactory(c->new SimpleStringProperty(c.getValue()[j]));t.getColumns().add(col);}t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);}
    private Button bouton(String nom,Runnable r){Button b=new Button(nom);b.setStyle("-fx-background-color:#1e3a5f;-fx-text-fill:white;-fx-padding:10px;");b.setOnAction(e->r.run());return b;}
    private String texte(TextField t){return t.getText().isBlank()?null:t.getText().trim();}
    private void charger(){try(Connection c=DatabaseConnection.getConnection();CallableStatement s=c.prepareCall("{? = call RECHERCHER_CHAMBRES(?,?,?,?,?,?)}")){
        s.registerOutParameter(1,Types.REF_CURSOR);s.setString(2,texte(numero));s.setString(3,texte(type));if(texte(capacite)==null)s.setNull(4,Types.NUMERIC);else s.setInt(4,Integer.parseInt(texte(capacite)));s.setString(5,"Tous".equals(statut.getValue())?null:statut.getValue());s.setString(6,texte(position));if(texte(prix)==null)s.setNull(7,Types.NUMERIC);else s.setBigDecimal(7,new BigDecimal(texte(prix)));s.execute();
        var rows=FXCollections.<String[]>observableArrayList();try(ResultSet r=(ResultSet)s.getObject(1)){while(r.next())rows.add(new String[]{r.getString("NUMCHAMBRE"),r.getString("TYPECHAMBRE"),r.getString("PRIX_NUIT"),r.getString("CAPACITE"),r.getString("POSITION_MER"),r.getString("STATUT")});}table.setItems(rows);message.setText(rows.size()+" chambre(s)");
    }catch(Exception e){erreur(e);}}
    private void erreur(Exception e){new Alert(Alert.AlertType.ERROR,String.valueOf(e.getMessage())).showAndWait();}
    private String[] selection(){String[] r=table.getSelectionModel().getSelectedItem();if(r==null)new Alert(Alert.AlertType.WARNING,"Selectionnez une chambre.").showAndWait();return r;}
    private void executer(String proc,Object... args){try(Connection c=DatabaseConnection.getConnection()){c.setAutoCommit(false);try(CallableStatement s=c.prepareCall("{call "+proc+"("+String.join(",",java.util.Collections.nCopies(args.length,"?"))+")}")){for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);s.execute();c.commit();}catch(SQLException e){c.rollback();throw e;}charger();new Alert(Alert.AlertType.INFORMATION,"Operation effectuee.").showAndWait();}catch(Exception e){erreur(e);}}
    private void simple(String proc){String[] r=selection();if(r!=null&&new Alert(Alert.AlertType.CONFIRMATION,"Confirmer "+proc+" pour la chambre "+r[0]+" ?",ButtonType.OK,ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)executer(proc,r[0]);}
    private void formulaire(boolean mod){String[] r=mod?selection():null;if(mod&&r==null)return;TextField[] f={new TextField(),new TextField(),new TextField(),new TextField(),new TextField()};if(mod){for(int i=0;i<5;i++)f[i].setText(r[i]);f[0].setDisable(true);}Dialog<ButtonType> d=new Dialog<>();d.setTitle(mod?"Modifier chambre":"Ajouter chambre");GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);String[] labels={"Numero","Type","Prix / nuit","Capacite","Position mer"};for(int i=0;i<5;i++)g.addRow(i,new Label(labels[i]),f[i]);d.getDialogPane().setContent(g);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);if(d.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;try{executer(mod?"MODIFIER_CHAMBRE":"AJOUTER_CHAMBRE",f[0].getText().trim(),f[1].getText().trim(),new BigDecimal(f[2].getText().trim()),Integer.parseInt(f[3].getText().trim()),f[4].getText().trim());}catch(Exception e){erreur(e);}}
    private void equipements(){String[] r=selection();if(r==null)return;try(Connection c=DatabaseConnection.getConnection();CallableStatement s=c.prepareCall("{? = call CONSULTER_EQUIPEMENTS_CHAMBRE(?)}")){s.registerOutParameter(1,Types.REF_CURSOR);s.setString(2,r[0]);s.execute();TableView<String[]> t=new TableView<>();colonnes(t,"ID","Equipement","Quantite");try(ResultSet rs=(ResultSet)s.getObject(1)){while(rs.next())t.getItems().add(new String[]{rs.getString(1),rs.getString(2),rs.getString(3)});}Dialog<ButtonType> d=new Dialog<>();d.setTitle("Equipements - "+r[0]);t.setPrefSize(450,350);d.getDialogPane().setContent(t);d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);d.showAndWait();}catch(Exception e){erreur(e);}}
    private void transfert(){String[] r=selection();if(r==null)return;Dialog<ButtonType> d=new Dialog<>();d.setTitle("Transferer vers la chambre "+r[0]);TextField reservation=new TextField(),motif=new TextField();ComboBox<String> origine=new ComboBox<>();origine.getItems().addAll("HOTEL","CLIENT");origine.setValue("HOTEL");CheckBox panne=new CheckBox("Ancienne chambre en panne");GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.addRow(0,new Label("Numero reservation"),reservation);g.addRow(1,new Label("Origine"),origine);g.addRow(2,new Label("Motif"),motif);g.addRow(3,panne);d.getDialogPane().setContent(g);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)try{executer("TRANSFERER_CHAMBRE",Long.parseLong(reservation.getText().trim()),r[0],origine.getValue(),motif.getText(),panne.isSelected()?"OUI":"NON");}catch(Exception e){erreur(e);}}
}
