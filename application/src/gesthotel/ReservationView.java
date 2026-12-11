package gesthotel;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import java.sql.*;
import java.time.LocalDate;

public class ReservationView {
    private final TableView<String[]> table = new TableView<>();
    private final TextField numero = new TextField(), client = new TextField(), chambre = new TextField();
    private final DatePicker date = new DatePicker();
    private final Label message = new Label();

    public static VBox afficher() { return new ReservationView().page(); }

    private VBox page() {
        Label titre = new Label("Gestion des reservations");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        numero.setPromptText("Numero"); client.setPromptText("ID client"); chambre.setPromptText("Chambre"); date.setPromptText("Date du sejour");
        Button chercher = new Button("Rechercher"), reset = new Button("Actualiser");
        chercher.setOnAction(e -> charger());
        reset.setOnAction(e -> {numero.clear();client.clear();chambre.clear();date.setValue(null);charger();});
        FlowPane filtres = new FlowPane(10,10,numero,client,chambre,date,chercher,reset);
        String[] noms = {"Numero","Client","Chambre","Personnes","Arrivee","Depart","Statut","Total","Acompte","Paiement"};
        for(int i=0;i<noms.length;i++) {
            final int j=i;
            TableColumn<String[],String> col=new TableColumn<>(noms[i]);
            col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue()[j]));
            table.getColumns().add(col);
        }
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        FlowPane actions = new FlowPane(10,10);
        actions.getChildren().addAll(bouton("Ajouter",()-> formulaire(false)),bouton("Modifier",()-> formulaire(true)),
            bouton("Annuler",()-> simple("ANNULER_RESERVATION_MANUELLE")),bouton("Arrivee",()->simple("ENREGISTRER_ARRIVEE")),
            bouton("Depart",()->simple("TERMINER_RESERVATION")),bouton("Depart anticipe",()->simple("DEPART_ANTICIPE")),
            bouton("Prolonger",()->dateAction("PROLONGER_SEJOUR")),bouton("Signaler retard",()->dateAction("SIGNALER_RETARD")));
        VBox root=new VBox(18,titre,filtres,table,actions,message); root.setPadding(new Insets(25)); VBox.setVgrow(table,Priority.ALWAYS); charger(); return root;
    }
    private Button bouton(String nom,Runnable action) { Button b=new Button(nom); b.setStyle("-fx-background-color:#1e3a5f;-fx-text-fill:white;-fx-padding:10px;"); b.setOnAction(e->action.run());return b; }
    private void charger() {
        try(Connection c=DatabaseConnection.getConnection(); CallableStatement s=c.prepareCall("{? = call RECHERCHER_RESERVATIONS(?,?,?,?)}")) {
            s.registerOutParameter(1,Types.REF_CURSOR);
            if(numero.getText().isBlank())s.setNull(2,Types.NUMERIC);else s.setLong(2,Long.parseLong(numero.getText().trim()));
            if(client.getText().isBlank())s.setNull(3,Types.NUMERIC);else s.setLong(3,Long.parseLong(client.getText().trim()));
            s.setString(4,chambre.getText().isBlank()?null:chambre.getText().trim());
            s.setDate(5,date.getValue()==null?null:Date.valueOf(date.getValue()));s.execute();
            var rows=FXCollections.<String[]>observableArrayList();
            try(ResultSet r=(ResultSet)s.getObject(1)) { while(r.next()) {String[] a=new String[10];String[] cols={"NUMRESERV","IDCLT","NUMCHAMBRE","NBRPERSONNE","DATE_ARRIVEE","DATE_DEPART","STATUT","MONTANT_TOTAL","MONTANT_RESERV","MONTANT_PAYE"};for(int i=0;i<10;i++)a[i]=r.getString(cols[i]);rows.add(a);} }
            table.setItems(rows);message.setText(rows.size()+" reservation(s)");
        }catch(Exception e){erreur(e);}
    }
    private void erreur(Exception e){new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
    private String[] selection(){String[] r=table.getSelectionModel().getSelectedItem();if(r==null)new Alert(Alert.AlertType.WARNING,"Selectionnez une reservation.").showAndWait();return r;}
    private void executer(String procedure,Object... args){
        String sql="{call "+procedure+"("+String.join(",",java.util.Collections.nCopies(args.length,"?"))+")}";
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);
            try(CallableStatement s=c.prepareCall(sql)){for(int i=0;i<args.length;i++)s.setObject(i+1,args[i]);s.execute();c.commit();}catch(SQLException e){c.rollback();throw e;}
            charger();new Alert(Alert.AlertType.INFORMATION,"Operation effectuee.").showAndWait();
        }catch(Exception e){erreur(e);}
    }
    private void simple(String proc){String[] r=selection();if(r==null)return;if(new Alert(Alert.AlertType.CONFIRMATION,"Confirmer l'operation sur la reservation "+r[0]+" ?",ButtonType.OK,ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK)executer(proc,Long.parseLong(r[0]));}
    private void dateAction(String proc){String[] r=selection();if(r==null)return;Dialog<ButtonType> d=new Dialog<>();d.setTitle(proc);DatePicker p=new DatePicker();d.getDialogPane().setContent(p);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);if(d.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK&&p.getValue()!=null)executer(proc,Long.parseLong(r[0]),Date.valueOf(p.getValue()));}
    private void formulaire(boolean modifier){
        String[] r=modifier?selection():null;if(modifier&&r==null)return;
        Dialog<ButtonType> d=new Dialog<>();d.setTitle(modifier?"Modifier reservation":"Ajouter reservation");
        TextField cl=new TextField(),ch=new TextField(),nb=new TextField("1"),ac=new TextField();DatePicker a=new DatePicker(LocalDate.now()),b=new DatePicker(LocalDate.now().plusDays(1));
        if(modifier){cl.setText(r[1]);cl.setDisable(true);ch.setText(r[2]);nb.setText(r[3]);a.setValue(LocalDate.parse(r[4].substring(0,10)));b.setValue(LocalDate.parse(r[5].substring(0,10)));}
        GridPane g=new GridPane();g.setHgap(10);g.setVgap(10);g.addRow(0,new Label("ID client"),cl);g.addRow(1,new Label("Chambre"),ch);g.addRow(2,new Label("Personnes"),nb);g.addRow(3,new Label("Arrivee"),a);g.addRow(4,new Label("Depart"),b);if(!modifier)g.addRow(5,new Label("Acompte"),ac);
        d.getDialogPane().setContent(g);d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
        if(d.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
        try{if(modifier)executer("MODIFIER_RESERVATION",Long.parseLong(r[0]),ch.getText(),Integer.parseInt(nb.getText()),Date.valueOf(a.getValue()),Date.valueOf(b.getValue()));else executer("AJOUTER_RESERVATION",Long.parseLong(cl.getText()),ch.getText(),Integer.parseInt(nb.getText()),Date.valueOf(a.getValue()),Date.valueOf(b.getValue()),new java.math.BigDecimal(ac.getText()));}catch(Exception e){erreur(e);}
    }
}
