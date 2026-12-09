package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.model.Player;
import pt.ul.fc.css.soccernow.javafx.model.Referee;

public class UserUpdateView {

  public void show(Stage stage, Player player) {
    stage.setTitle("SoccerNow — Update Player");

    TextField txtUsername = new TextField(player.getUsername());
    txtUsername.setMaxWidth(Double.MAX_VALUE);
    TextField txtEmail = new TextField(player.getEmail());
    txtEmail.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> comboPosition = new ComboBox<>();
    comboPosition.getItems().addAll("Goalkeeper", "Defender", "Midfielder", "Forward");
    comboPosition.setValue(player.getPosition());
    comboPosition.setMaxWidth(Double.MAX_VALUE);

    TextField txtJersey = new TextField(String.valueOf(player.getJerseyNumber()));
    txtJersey.setMaxWidth(Double.MAX_VALUE);

    Button btnUpdate = new Button("Save Changes");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");
    Label lblStatus = UiComponents.errorLabel();

    btnUpdate.setOnAction(
        e -> {
          if (txtUsername.getText().isBlank()
              || txtEmail.getText().isBlank()
              || comboPosition.getValue() == null
              || txtJersey.getText().isBlank()) {
            lblStatus.setText("All fields are required.");
            return;
          }
          int jersey;
          try {
            jersey = Integer.parseInt(txtJersey.getText().trim());
          } catch (NumberFormatException ex) {
            lblStatus.setText("Jersey # must be a valid integer.");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("username", txtUsername.getText().trim())
                  .put("email", txtEmail.getText().trim())
                  .put("position", comboPosition.getValue())
                  .put("jerseyNumber", jersey);

          HttpRequest request =
              ApiConfig.requestBuilder("/players/" + player.getId())
                  .header("Content-Type", "application/json")
                  .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenApply(HttpResponse::statusCode)
              .thenAccept(
                  status ->
                      Platform.runLater(
                          () -> {
                            if (status == 200) {
                              UiComponents.showAlert(
                                  Alert.AlertType.INFORMATION, "Player updated successfully!");
                              new UserListView().show(stage);
                            } else {
                              lblStatus.setText("Update failed: HTTP " + status);
                            }
                          }));
        });

    btnCancel.setOnAction(e -> new UserListView().show(stage));

    GridPane formGrid = UiComponents.twoColumnGrid();
    formGrid.add(UiComponents.labeledField("FULL NAME / USERNAME", txtUsername), 0, 0);
    formGrid.add(UiComponents.labeledField("EMAIL", txtEmail), 1, 0);
    formGrid.add(UiComponents.labeledField("COURT POSITION", comboPosition), 0, 1);
    formGrid.add(UiComponents.labeledField("JERSEY NUMBER", txtJersey), 1, 1);

    VBox card = UiComponents.sectionCard("Player Profile", formGrid);
    BorderPane root =
        UiComponents.pageShell(
            "Update Player",
            "Edit athlete profile, preferred court position, and jersey number.",
            UiComponents.scrollable(UiComponents.paddedContent(card)),
            UiComponents.footerBar(lblStatus, btnCancel, btnUpdate));

    Main.setContent(stage, root);
  }

  public void show(Stage stage, Referee referee) {
    stage.setTitle("SoccerNow — Update Referee");

    TextField txtUsername = new TextField(referee.getUsername());
    txtUsername.setMaxWidth(Double.MAX_VALUE);
    TextField txtEmail = new TextField(referee.getEmail());
    txtEmail.setMaxWidth(Double.MAX_VALUE);
    CheckBox chkCertified = new CheckBox("Federation Certified Referee");
    chkCertified.setSelected(referee.isCertified());

    Button btnUpdate = new Button("Save Changes");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");
    Label lblStatus = UiComponents.errorLabel();

    btnUpdate.setOnAction(
        e -> {
          if (txtUsername.getText().isBlank() || txtEmail.getText().isBlank()) {
            lblStatus.setText("Username and email are required.");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("username", txtUsername.getText().trim())
                  .put("email", txtEmail.getText().trim())
                  .put("certified", chkCertified.isSelected());

          HttpRequest request =
              ApiConfig.requestBuilder("/referees/" + referee.getId())
                  .header("Content-Type", "application/json")
                  .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenApply(HttpResponse::statusCode)
              .thenAccept(
                  status ->
                      Platform.runLater(
                          () -> {
                            if (status == 200) {
                              UiComponents.showAlert(
                                  Alert.AlertType.INFORMATION, "Referee updated successfully!");
                              new UserListView().show(stage);
                            } else {
                              lblStatus.setText("Update failed: HTTP " + status);
                            }
                          }));
        });

    btnCancel.setOnAction(e -> new UserListView().show(stage));

    GridPane formGrid = UiComponents.twoColumnGrid();
    formGrid.add(UiComponents.labeledField("FULL NAME / USERNAME", txtUsername), 0, 0);
    formGrid.add(UiComponents.labeledField("EMAIL", txtEmail), 1, 0);
    formGrid.add(chkCertified, 0, 1);

    VBox card = UiComponents.sectionCard("Official Profile", formGrid);
    BorderPane root =
        UiComponents.pageShell(
            "Update Referee",
            "Edit official contact details and federation certification status.",
            UiComponents.scrollable(UiComponents.paddedContent(card)),
            UiComponents.footerBar(lblStatus, btnCancel, btnUpdate));

    Main.setContent(stage, root);
  }
}
