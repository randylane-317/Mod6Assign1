import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Exercise34_01 extends Application {

    private final TextField tfId = new TextField();
    private final TextField tfLastName = new TextField();
    private final TextField tfFirstName = new TextField();
    private final TextField tfMi = new TextField();
    private final TextField tfAddress = new TextField();
    private final TextField tfCity = new TextField();
    private final TextField tfState = new TextField();
    private final TextField tfTelephone = new TextField();
    private final TextField tfEmail = new TextField();
    private final Label statusLabel = new Label("Ready");

    @Override
    public void start(Stage primaryStage) {
        initDatabase();

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("ID"), 0, 0);
        grid.add(tfId, 1, 0, 3, 1);
        grid.add(new Label("Last Name"), 0, 1);
        grid.add(tfLastName, 1, 1);
        grid.add(new Label("First Name"), 2, 1);
        grid.add(tfFirstName, 3, 1);
        grid.add(new Label("MI"), 4, 1);
        grid.add(tfMi, 5, 1);
        grid.add(new Label("Address"), 0, 2);
        grid.add(tfAddress, 1, 2, 5, 1);
        grid.add(new Label("City"), 0, 3);
        grid.add(tfCity, 1, 3, 2, 1);
        grid.add(new Label("State"), 3, 3);
        grid.add(tfState, 4, 3, 2, 1);
        grid.add(new Label("Telephone"), 0, 4);
        grid.add(tfTelephone, 1, 4, 2, 1);
        grid.add(new Label("Email"), 3, 4);
        grid.add(tfEmail, 4, 4, 2, 1);

        tfId.setPrefColumnCount(15);
        tfLastName.setPrefColumnCount(14);
        tfFirstName.setPrefColumnCount(14);
        tfMi.setPrefColumnCount(2);
        tfAddress.setPrefColumnCount(32);
        tfCity.setPrefColumnCount(14);
        tfState.setPrefColumnCount(4);
        tfTelephone.setPrefColumnCount(12);
        tfEmail.setPrefColumnCount(20);

        Button btView = new Button("View");
        Button btInsert = new Button("Insert");
        Button btUpdate = new Button("Update");
        Button btClear = new Button("Clear");

        btView.setOnAction(e -> viewRecord());
        btInsert.setOnAction(e -> insertRecord());
        btUpdate.setOnAction(e -> updateRecord());
        btClear.setOnAction(e -> clearFields());

        HBox buttons = new HBox(8, btView, btInsert, btUpdate, btClear);
        buttons.setAlignment(Pos.CENTER);

        VBox root = new VBox(10, statusLabel, grid, buttons);
        root.setPadding(new Insets(12));

        Scene scene = new Scene(root);
        primaryStage.setTitle("Exercise34_01");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void initDatabase() {
        String sql = """
                create table Staff (
                    id char(9) not null primary key,
                    lastName varchar2(15),
                    firstName varchar2(15),
                    mi char(1),
                    address varchar2(20),
                    city varchar2(20),
                    state char(2),
                    telephone char(10),
                    email varchar2(40)
                )
                """;

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.execute();
            setStatus("Database ready");
        } catch (SQLException ex) {
            // ORA-00955: name is already used by an existing object
            if (ex.getErrorCode() == 955) {
                setStatus("Database ready");
            } else {
                setStatus("Database error: " + ex.getMessage());
            }
        }
    }

    private void viewRecord() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            setStatus("Enter ID first");
            return;
        }

        String sql = "select * from Staff where id = ?";
        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    tfLastName.setText(rs.getString("lastName"));
                    tfFirstName.setText(rs.getString("firstName"));
                    tfMi.setText(rs.getString("mi"));
                    tfAddress.setText(rs.getString("address"));
                    tfCity.setText(rs.getString("city"));
                    tfState.setText(rs.getString("state"));
                    tfTelephone.setText(rs.getString("telephone"));
                    tfEmail.setText(rs.getString("email"));
                    setStatus("Record loaded");
                } else {
                    setStatus("Record not found");
                }
            }
        } catch (SQLException ex) {
            setStatus("View failed: " + ex.getMessage());
        }
    }

    private void insertRecord() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            setStatus("ID is required");
            return;
        }

        String sql = "insert into Staff(id, lastName, firstName, mi, address, city, state, telephone, email) "
                + "values (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            fillStatementFromFields(statement);
            int rows = statement.executeUpdate();
            setStatus(rows == 1 ? "Record inserted" : "Insert failed");
        } catch (SQLException ex) {
            setStatus("Insert failed: " + ex.getMessage());
        }
    }

    private void updateRecord() {
        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            setStatus("ID is required");
            return;
        }

        String sql = "update Staff set lastName = ?, firstName = ?, mi = ?, address = ?, city = ?, "
                + "state = ?, telephone = ?, email = ? where id = ?";

        try (Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tfLastName.getText().trim());
            statement.setString(2, tfFirstName.getText().trim());
            statement.setString(3, tfMi.getText().trim());
            statement.setString(4, tfAddress.getText().trim());
            statement.setString(5, tfCity.getText().trim());
            statement.setString(6, tfState.getText().trim());
            statement.setString(7, tfTelephone.getText().trim());
            statement.setString(8, tfEmail.getText().trim());
            statement.setString(9, id);

            int rows = statement.executeUpdate();
            setStatus(rows == 1 ? "Record updated" : "No record updated");
        } catch (SQLException ex) {
            setStatus("Update failed: " + ex.getMessage());
        }
    }

    private void fillStatementFromFields(PreparedStatement statement) throws SQLException {
        statement.setString(1, tfId.getText().trim());
        statement.setString(2, tfLastName.getText().trim());
        statement.setString(3, tfFirstName.getText().trim());
        statement.setString(4, tfMi.getText().trim());
        statement.setString(5, tfAddress.getText().trim());
        statement.setString(6, tfCity.getText().trim());
        statement.setString(7, tfState.getText().trim());
        statement.setString(8, tfTelephone.getText().trim());
        statement.setString(9, tfEmail.getText().trim());
    }

    private void clearFields() {
        tfId.clear();
        tfLastName.clear();
        tfFirstName.clear();
        tfMi.clear();
        tfAddress.clear();
        tfCity.clear();
        tfState.clear();
        tfTelephone.clear();
        tfEmail.clear();
        setStatus("Fields cleared");
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
