package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;

public class UserRegisterView {
  public void show(Stage stage) {
    stage.setTitle("SoccerNow — Register User");

    TextField txtPlayerUsername = new TextField();
    txtPlayerUsername.setPromptText("e.g. Lucas Martins");
    txtPlayerUsername.setMaxWidth(Double.MAX_VALUE);

    TextField txtPlayerEmail = new TextField();
    txtPlayerEmail.setPromptText("lucas.martins@soccernow.io");
    txtPlayerEmail.setMaxWidth(Double.MAX_VALUE);

    PasswordField txtPlayerPassword = new PasswordField();
    txtPlayerPassword.setPromptText("Account password");
    txtPlayerPassword.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> comboPosition = new ComboBox<>();
    comboPosition.getItems().addAll("Goalkeeper", "Defender", "Midfielder", "Forward");
    comboPosition.setValue("Forward");
    comboPosition.setMaxWidth(Double.MAX_VALUE);

    TextField txtJersey = new TextField();
    txtJersey.setPromptText("e.g. 99");
    txtJersey.setMaxWidth(Double.MAX_VALUE);

    Button btnRegisterPlayer = new Button("Register Player");
    btnRegisterPlayer.setMaxWidth(Double.MAX_VALUE);
    Label lblPlayerStatus = UiComponents.errorLabel();

    VBox playerCard =
        UiComponents.sectionCard(
            "Register Player",
            new VBox(
                10,
                UiComponents.labeledField("FULL NAME / USERNAME", txtPlayerUsername),
                UiComponents.labeledField("EMAIL", txtPlayerEmail),
                UiComponents.labeledField("PASSWORD", txtPlayerPassword),
                UiComponents.labeledField("COURT POSITION", comboPosition),
                UiComponents.labeledField("JERSEY NUMBER", txtJersey),
                btnRegisterPlayer,
                lblPlayerStatus));

    TextField txtRefUsername = new TextField();
    txtRefUsername.setPromptText("e.g. Sophia Official");
    txtRefUsername.setMaxWidth(Double.MAX_VALUE);

    TextField txtRefEmail = new TextField();
    txtRefEmail.setPromptText("sophia.ref@soccernow.io");
    txtRefEmail.setMaxWidth(Double.MAX_VALUE);

    PasswordField txtRefPassword = new PasswordField();
    txtRefPassword.setPromptText("Account password");
    txtRefPassword.setMaxWidth(Double.MAX_VALUE);

    CheckBox chkCertified = new CheckBox("Federation Certified Referee");
    chkCertified.setSelected(true);

    Button btnRegisterReferee = new Button("Register Referee");
    btnRegisterReferee.setMaxWidth(Double.MAX_VALUE);
    Label lblRefereeStatus = UiComponents.errorLabel();

    VBox refereeCard =
        UiComponents.sectionCard(
            "Register Referee",
            new VBox(
                10,
                UiComponents.labeledField("FULL NAME / USERNAME", txtRefUsername),
                UiComponents.labeledField("EMAIL", txtRefEmail),
                UiComponents.labeledField("PASSWORD", txtRefPassword),
                chkCertified,
                btnRegisterReferee,
                lblRefereeStatus));

    HBox.setHgrow(playerCard, Priority.ALWAYS);
    HBox.setHgrow(refereeCard, Priority.ALWAYS);
    HBox forms = new HBox(16, playerCard, refereeCard);

    Button btnCancel = new Button("Back to Hub");
    btnCancel.getStyleClass().add("button-secondary");
    btnCancel.setOnAction(e -> Main.showMenu(stage));

    btnRegisterPlayer.setOnAction(
        e -> {
          if (txtPlayerUsername.getText().isBlank()
              || txtPlayerEmail.getText().isBlank()
              || txtPlayerPassword.getText().isBlank()
              || comboPosition.getValue() == null
              || txtJersey.getText().isBlank()) {
            lblPlayerStatus.setText("All fields are required.");
            return;
          }
          int jersey;
          try {
            jersey = Integer.parseInt(txtJersey.getText().trim());
          } catch (NumberFormatException ex) {
            lblPlayerStatus.setText("Jersey # must be a valid integer.");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("username", txtPlayerUsername.getText().trim())
                  .put("email", txtPlayerEmail.getText().trim())
                  .put("password", txtPlayerPassword.getText())
                  .put("position", comboPosition.getValue())
                  .put("jerseyNumber", jersey);

          HttpRequest request =
              ApiConfig.requestBuilder("/players")
                  .header("Content-Type", "application/json")
                  .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenApply(HttpResponse::statusCode)
              .thenAccept(
                  status ->
                      Platform.runLater(
                          () -> {
                            if (status == 200 || status == 201) {
                              Main.showMenu(stage);
                            } else {
                              lblPlayerStatus.setText("Registration failed: HTTP " + status);
                            }
                          }));
        });

    btnRegisterReferee.setOnAction(
        e -> {
          if (txtRefUsername.getText().isBlank()
              || txtRefEmail.getText().isBlank()
              || txtRefPassword.getText().isBlank()) {
            lblRefereeStatus.setText("All fields are required.");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("username", txtRefUsername.getText().trim())
                  .put("email", txtRefEmail.getText().trim())
                  .put("password", txtRefPassword.getText())
                  .put("certified", chkCertified.isSelected());

          HttpRequest request =
              ApiConfig.requestBuilder("/referees")
                  .header("Content-Type", "application/json")
                  .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenApply(HttpResponse::statusCode)
              .thenAccept(
                  status ->
                      Platform.runLater(
                          () -> {
                            if (status == 200 || status == 201) {
                              Main.showMenu(stage);
                            } else {
                              lblRefereeStatus.setText("Registration failed: HTTP " + status);
                            }
                          }));
        });

    BorderPane root =
        UiComponents.pageShell(
            "Register User",
            "Onboard new futsal athletes or match officials into SoccerNow.",
            UiComponents.scrollable(UiComponents.paddedContent(forms)),
            UiComponents.footerBar(btnCancel));

    Main.setContent(stage, root);
  }
}
