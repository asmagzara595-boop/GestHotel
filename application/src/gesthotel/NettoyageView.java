package gesthotel;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class NettoyageView {
    private final TableView<String[]> table = new TableView<>();
    private final TextField chambre = new TextField(), employe = new TextField();
    private final DatePicker date = new DatePicker();
    private final ComboBox<String> etat = new ComboBox<>();
    private final Label info = new Label();
    public static VBox afficher() { return new NettoyageView().build(); }
    private Button bouton(String nom, Runnable action) {
        Button b = new Button(nom);
        b.setStyle("-fx-background-color:#1e3a5f;-fx-text-fill:white;-fx-padding:12px;");
        b.setOnAction(e -> {try {action.run();} catch(Exception ex){ erreur(ex); }}); return b;
    }
    private VBox build(){
        Label titre = new Label("Gestion des nettoyages"); titre.setStyle("-fx-font-size:28px;-fx-font-weight:bold;");
        chambre.setPromptText("Numero chambre"); employe.setPromptText("ID employe"); date.setPromptText("Date nettoyage");
        etat.getItems().addAll("Tous","PROGRAMMER","ENCOURS","TERMINER","ANNULEE"); etat.setValue("Tous");
        FlowPane filtres = new FlowPane(10,10,chambre,date,employe,etat,bouton("Rechercher",this::charger),bouton("Actualiser",()->{chambre.clear();employe.clear();date.setValue(null);etat.setValue("Tous");charger();}));
        FlowPane actions = new FlowPane(8,8,bouton("Programmer",()->operation("PROGRAMMER")),bouton("Annuler",()->operation("ANNULER")),bouton("Commencer",()->operation("COMMENCER")),bouton("Terminer",()->operation("TERMINER")),bouton("Modifier nombre",()->operation("MODIFIER_NOMBRE")),bouton("Observation",()->operation("MODIFIER_OBSERVATION")),bouton("Supplementaire",()->operation("AJOUTER_SUPPLEMENTAIRE")));
        VBox root = new VBox(16,titre,filtres,table,actions,info); root.setPadding(new Insets(25)); VBox.setVgrow(table,Priority.ALWAYS); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY); charger(); return root;
    }
    private void charger(){
        try(Connection c=DatabaseConnection.getConnection(); CallableStatement s=c.prepareCall("{? = call PKG_NETTOYAGE.RECHERCHER(?,?,?,?)}")){
            s.registerOutParameter(1,Types.REF_CURSOR); s.setString(2,chambre.getText().isBlank()?null:chambre.getText().trim());
            s.setDate(3,date.getValue()==null?null:java.sql.Date.valueOf(date.getValue()));
            if(employe.getText().isBlank())s.setNull(4,Types.NUMERIC);else s.setInt(4,Integer.parseInt(employe.getText().trim()));
            s.setString(5,"Tous".equals(etat.getValue())?null:etat.getValue()); s.execute();
            try(ResultSet r=(ResultSet)s.getObject(1)){
                ResultSetMetaData m=r.getMetaData(); int n=m.getColumnCount(); table.getColumns().clear();table.getItems().clear();
                for(int i=0;i<n;i++){final int j=i;TableColumn<String[],String> col=new TableColumn<>(m.getColumnLabel(i+1));col.setCellValueFactory(v->new SimpleStringProperty(v.getValue()[j]));table.getColumns().add(col);}
                while(r.next()){String[] row=new String[n];for(int i=0;i<n;i++)row[i]=r.getString(i+1);table.getItems().add(row);}
            } info.setText(table.getItems().size()+" nettoyage(s)");
        }catch(Exception ex){erreur(ex);}
    }
    private String demander(String titre,String initial){TextInputDialog d=new TextInputDialog(initial==null?"":initial);d.setTitle(titre);d.setHeaderText(titre);return d.showAndWait().orElse(null);}
    private String selection(String nom){String[] row=table.getSelectionModel().getSelectedItem();if(row!=null)for(int i=0;i<table.getColumns().size();i++)if(table.getColumns().get(i).getText().equalsIgnoreCase(nom))return row[i];return "";}
    private void operation(String op){
        String ch=demander("Numero chambre",selection("NUMCHAMBRE"));if(ch==null)return;
        List<Object> args=new ArrayList<>();args.add(ch.trim());
        if(!op.equals("AJOUTER_SUPPLEMENTAIRE")){
            String def=selection("DATE_NETTOYAGE");if(def==null||def.length()<10)def=LocalDate.now().toString();else def=def.substring(0,10);
            String dt=demander("Date nettoyage (AAAA-MM-JJ)",def);if(dt==null)return;args.add(java.sql.Date.valueOf(LocalDate.parse(dt)));
        }
        if(op.equals("PROGRAMMER")||op.equals("AJOUTER_SUPPLEMENTAIRE")){String id=demander("ID employe",selection("IDEMPLOYE"));if(id==null)return;args.add(Integer.parseInt(id.trim()));}
        if(op.equals("MODIFIER_NOMBRE")){String n=demander("Nombre de nettoyages",selection("NOMBRE_NETTOYAGES"));if(n==null)return;args.add(Integer.parseInt(n.trim()));}
        if(op.equals("MODIFIER_NOMBRE")||op.equals("MODIFIER_OBSERVATION")||op.equals("AJOUTER_SUPPLEMENTAIRE")){String obs=demander("Observation",selection("OBSERVATION"));if(obs==null)return;args.add(obs);}
        if(new Alert(Alert.AlertType.CONFIRMATION,"Confirmer : "+op+" ?",ButtonType.OK,ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
        String sql="{call PKG_NETTOYAGE."+op+"("+String.join(",",Collections.nCopies(args.size(),"?"))+")}";
        try(Connection c=DatabaseConnection.getConnection()){
            c.setAutoCommit(false);try(CallableStatement s=c.prepareCall(sql)){for(int i=0;i<args.size();i++)s.setObject(i+1,args.get(i));s.execute();c.commit();}catch(SQLException ex){c.rollback();throw ex;}
            charger();new Alert(Alert.AlertType.INFORMATION,"Operation terminee.").showAndWait();
        }catch(Exception ex){erreur(ex);}
    }
    private void erreur(Exception ex){new Alert(Alert.AlertType.ERROR,ex.getMessage()==null?ex.toString():ex.getMessage()).showAndWait();}
}
