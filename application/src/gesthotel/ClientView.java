package gesthotel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.sql.*;
import java.util.*;

public class ClientView {
 private final TableView<List<String>> table = new TableView<>();
 private final TextField id = new TextField(), nom = new TextField(), tel = new TextField();
 private final Label count = new Label();
 public static VBox afficher(){return new ClientView().build();}
 private Button button(String label,Runnable action){Button b=new Button(label); b.setStyle("-fx-background-color: #1e3a5f; -fx-text-fill: white; -fx-padding: 12px;"); b.setOnAction(e->action.run());return b;}
 private VBox build(){
  Label title=new Label("Gestion des clients");title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
  id.setPromptText("ID client");nom.setPromptText("Nom");tel.setPromptText("Telephone");
  FlowPane filters=new FlowPane(10,10,id,nom,tel,button("Rechercher",this::load),button("Actualiser",()->{id.clear();nom.clear();tel.clear();load();}));
  String[] names={"ID client","Nom","Prenom","Telephone","Email","Type"};
  for(int i=0;i<names.length;i++){final int k=i;TableColumn<List<String>,String> col=new TableColumn<>(names[i]);col.setCellValueFactory(v->new SimpleStringProperty(v.getValue().get(k)));table.getColumns().add(col);}
  table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
  FlowPane actions=new FlowPane(10,10,button("Ajouter",()->edit(false)),button("Modifier",()->edit(true)),button("Reservations du client",this::reservations));
  VBox root=new VBox(18,title,filters,table,actions,count);root.setPadding(new Insets(25));VBox.setVgrow(table,Priority.ALWAYS);javafx.application.Platform.runLater(this::load);return root;
 }
 private String nullable(String s){return s==null||s.isBlank()?null:s.trim();}
 private void load(){try(Connection c=DatabaseConnection.getConnection();CallableStatement s=c.prepareCall("{? = call PKG_CLIENT.RECHERCHER(?,?,?)}")){
  s.registerOutParameter(1,-10);if(id.getText().isBlank())s.setNull(2,Types.NUMERIC);else s.setLong(2,Long.parseLong(id.getText().trim()));s.setString(3,nullable(nom.getText()));s.setString(4,nullable(tel.getText()));s.execute();
  List<List<String>> rows=new ArrayList<>();try(ResultSet r=(ResultSet)s.getObject(1)){while(r.next())rows.add(Arrays.asList(r.getString("IDCLT"),r.getString("NOMCLT"),r.getString("PREMONCLT"),r.getString("TELCLT"),r.getString("EMAILCLT"),r.getString("TYPECLIENT")));}table.setItems(FXCollections.observableArrayList(rows));count.setText(rows.size()+" client(s)");
 }catch(Exception e){error(e);}}
 private void edit(boolean modify){List<String> row=table.getSelectionModel().getSelectedItem();if(modify&&row==null){error(new Exception("Selectionnez un client."));return;}
  Dialog<ButtonType> d=new Dialog<>();d.setTitle(modify?"Modifier client":"Ajouter client");d.getDialogPane().getButtonTypes().addAll(ButtonType.OK,ButtonType.CANCEL);
  TextField[] f={new TextField(),new TextField(),new TextField(),new TextField()};ComboBox<String> type=new ComboBox<>(FXCollections.observableArrayList("PHYSIQUE","MORALE"));type.setValue("PHYSIQUE");
  GridPane g=new GridPane();g.setHgap(12);g.setVgap(12);String[] labels={"Nom","Prenom","Telephone","Email"};for(int i=0;i<4;i++){g.addRow(i,new Label(labels[i]),f[i]);if(modify)f[i].setText(row.get(i+1)==null?"":row.get(i+1));}g.addRow(4,new Label("Type"),type);if(modify)type.setValue(row.get(5));d.getDialogPane().setContent(g);
  if(d.showAndWait().orElse(ButtonType.CANCEL)!=ButtonType.OK)return;
  try(Connection c=DatabaseConnection.getConnection()){c.setAutoCommit(false);try(CallableStatement s=c.prepareCall(modify?"{call PKG_CLIENT.MODIFIER(?,?,?,?,?,?)}":"{call PKG_CLIENT.AJOUTER(?,?,?,?,?)}")){int k=1;if(modify)s.setLong(k++,Long.parseLong(row.get(0)));for(TextField t:f)s.setString(k++,nullable(t.getText()));s.setString(k,type.getValue());s.execute();c.commit();}catch(Exception e){c.rollback();throw e;}load();new Alert(Alert.AlertType.INFORMATION,"Operation enregistree.").showAndWait();}catch(Exception e){error(e);}
 }
 private void reservations(){List<String> row=table.getSelectionModel().getSelectedItem();if(row==null){error(new Exception("Selectionnez un client."));return;}try(Connection c=DatabaseConnection.getConnection();CallableStatement s=c.prepareCall("{? = call RECHERCHER_RESERVATIONS(?,?,?,?)}")){s.registerOutParameter(1,-10);s.setNull(2,Types.NUMERIC);s.setLong(3,Long.parseLong(row.get(0)));s.setNull(4,Types.VARCHAR);s.setNull(5,Types.DATE);s.execute();TableView<List<String>> t=new TableView<>();try(ResultSet r=(ResultSet)s.getObject(1)){ResultSetMetaData m=r.getMetaData();int n=m.getColumnCount();for(int i=1;i<=n;i++){final int k=i-1;TableColumn<List<String>,String> col=new TableColumn<>(m.getColumnLabel(i));col.setCellValueFactory(v->new SimpleStringProperty(v.getValue().get(k)));t.getColumns().add(col);}while(r.next()){List<String> values=new ArrayList<>();for(int i=1;i<=n;i++)values.add(r.getString(i));t.getItems().add(values);}}Dialog<ButtonType> d=new Dialog<>();d.setTitle("Reservations du client "+row.get(0));t.setPrefSize(900,400);d.getDialogPane().setContent(t);d.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);d.showAndWait();}catch(Exception e){error(e);}}
 private void error(Exception e){e.printStackTrace();new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait();}
}
