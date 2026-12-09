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

public class ChampionshipUpdateView {

  public void show(Stage stage, ChampionshipListView.ChampionshipSummary championship) {
    stage.setTitle("SoccerNow — Update Championship");

    TextField txtName = new TextField(championship.getName());
    txtName.setMaxWidth(Double.MAX_VALUE);
    TextField txtStartDate = new TextField(championship.getStartDate());
    txtStartDate.setMaxWidth(Double.MAX_VALUE);
    TextField txtEndDate = new TextField(championship.getEndDate());
    txtEndDate.setMaxWidth(Double.MAX_VALUE);

    ComboBox<String> comboFormat = new ComboBox<>();
    comboFormat.getItems().addAll("LEAGUE", "KNOCKOUT");
    comboFormat.setValue(championship.getFormat());
    comboFormat.setMaxWidth(Double.MAX_VALUE);

    Label lblStatus = UiComponents.errorLabel();
    Button btnSave = new Button("Save Changes");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");

    btnSave.setOnAction(
        e -> {
          String name = txtName.getText().trim();
          String startDate = txtStartDate.getText().trim();
          String endDate = txtEndDate.getText().trim();
          String format = comboFormat.getValue();

          if (name.isBlank() || startDate.isBlank() || endDate.isBlank() || format == null) {
            lblStatus.setText("Please fill in all fields.");
            return;
          }

          JSONObject body =
              new JSONObject()
                  .put("name", name)
                  .put("startDate", startDate)
                  .put("endDate", endDate)
                  .put("format", format);

          HttpRequest request =
              ApiConfig.requestBuilder("/championships/" + championship.getId())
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
                                  Alert.AlertType.INFORMATION,
                                  "Championship updated successfully!");
                              new ChampionshipListView().show(stage);
                            } else {
                              lblStatus.setText("Failed to update championship: HTTP " + status);
                            }
                          }));
        });

    btnCancel.setOnAction(e -> new ChampionshipListView().show(stage));

    GridPane formGrid = UiComponents.twoColumnGrid();
    formGrid.add(UiComponents.labeledField("TOURNAMENT NAME", txtName), 0, 0);
    formGrid.add(UiComponents.labeledField("FORMAT", comboFormat), 1, 0);
    formGrid.add(UiComponents.labeledField("START DATE (YYYY-MM-DD)", txtStartDate), 0, 1);
    formGrid.add(UiComponents.labeledField("END DATE (YYYY-MM-DD)", txtEndDate), 1, 1);

    VBox card = UiComponents.sectionCard("Competition Details", formGrid);
    BorderPane root =
        UiComponents.pageShell(
            "Update Championship",
            "Edit tournament schedule dates and competition format.",
            UiComponents.scrollable(UiComponents.paddedContent(card)),
            UiComponents.footerBar(lblStatus, btnCancel, btnSave));

    Main.setContent(stage, root);
  }
}
