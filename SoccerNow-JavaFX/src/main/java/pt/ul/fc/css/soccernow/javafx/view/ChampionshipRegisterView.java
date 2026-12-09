package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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

public class ChampionshipRegisterView {

  private static final String DATE_FORMAT = "yyyy-MM-dd";

  public void show(Stage stage) {
    stage.setTitle("SoccerNow — Create Championship");

    TextField txtName = new TextField();
    txtName.setPromptText("e.g. Spring Futsal Cup 2027");
    txtName.setMaxWidth(Double.MAX_VALUE);

    TextField txtStartDate = new TextField();
    txtStartDate.setPromptText(DATE_FORMAT);
    txtStartDate.setMaxWidth(Double.MAX_VALUE);

    TextField txtEndDate = new TextField();
    txtEndDate.setPromptText(DATE_FORMAT);
    txtEndDate.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> comboFormat = new ComboBox<>();
    comboFormat.getItems().addAll("LEAGUE", "KNOCKOUT");
    comboFormat.setPromptText("Select format...");
    comboFormat.setMaxWidth(Double.MAX_VALUE);

    Label lblStatus = UiComponents.errorLabel();
    Button btnCreate = new Button("Create Championship");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");

    btnCreate.setOnAction(
        e -> {
          String name = txtName.getText().trim();
          String startDate = txtStartDate.getText().trim();
          String endDate = txtEndDate.getText().trim();
          String format = comboFormat.getValue();

          if (name.isBlank() || startDate.isBlank() || endDate.isBlank() || format == null) {
            lblStatus.setText("Please fill in all fields.");
            return;
          }

          DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
          try {
            formatter.parse(startDate);
            formatter.parse(endDate);
          } catch (DateTimeParseException ex) {
            lblStatus.setText("Invalid date format (expected yyyy-MM-dd).");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("name", name)
                  .put("startDate", startDate)
                  .put("endDate", endDate)
                  .put("format", format);

          HttpRequest request =
              ApiConfig.requestBuilder("/championships")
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
                            if (status == 201 || status == 200) {
                              UiComponents.showAlert(
                                  Alert.AlertType.INFORMATION,
                                  "Championship created successfully!");
                              Main.showMenu(stage);
                            } else {
                              lblStatus.setText("Failed to create championship: HTTP " + status);
                            }
                          }));
        });

    btnCancel.setOnAction(e -> Main.showMenu(stage));

    GridPane formGrid = UiComponents.twoColumnGrid();
    formGrid.add(UiComponents.labeledField("TOURNAMENT NAME", txtName), 0, 0);
    formGrid.add(UiComponents.labeledField("FORMAT", comboFormat), 1, 0);
    formGrid.add(UiComponents.labeledField("START DATE (YYYY-MM-DD)", txtStartDate), 0, 1);
    formGrid.add(UiComponents.labeledField("END DATE (YYYY-MM-DD)", txtEndDate), 1, 1);

    VBox card = UiComponents.sectionCard("Competition Details", formGrid);
    BorderPane root =
        UiComponents.pageShell(
            "Create Championship",
            "Organize a new League or Knockout futsal competition.",
            UiComponents.scrollable(UiComponents.paddedContent(card)),
            UiComponents.footerBar(lblStatus, btnCancel, btnCreate));

    Main.setContent(stage, root);
  }
}
