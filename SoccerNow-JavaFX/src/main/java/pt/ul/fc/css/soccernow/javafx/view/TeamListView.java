package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.model.Player;
import pt.ul.fc.css.soccernow.javafx.model.Team;

public class TeamListView {
  private final ObservableList<Team> teams = FXCollections.observableArrayList();

  public void show(Stage stage) {
    TableView<Team> table = new TableView<>(teams);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    TableColumn<Team, String> nameCol = new TableColumn<>("Name");
    nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

    TableColumn<Team, String> cityCol = new TableColumn<>("City");
    cityCol.setCellValueFactory(data -> data.getValue().cityProperty());

    TableColumn<Team, String> historyCol = new TableColumn<>("Match History");
    historyCol.setCellValueFactory(data -> data.getValue().matchHistoryProperty());
    UiComponents.enableTextWrap(historyCol);

    TableColumn<Team, String> achievementsCol = new TableColumn<>("Achievements");
    achievementsCol.setCellValueFactory(data -> data.getValue().achievementsProperty());
    UiComponents.enableTextWrap(achievementsCol);

    TableColumn<Team, Number> playersCol = new TableColumn<>("Players");
    playersCol.setCellValueFactory(
        data ->
            new SimpleIntegerProperty(
                data.getValue().getPlayers() != null ? data.getValue().getPlayers().size() : 0));

    table.getColumns().setAll(List.of(nameCol, cityCol, historyCol, achievementsCol, playersCol));

    Button btnUpdate = new Button("Update Team");
    Button btnDelete = new Button("Delete");
    btnDelete.getStyleClass().add("button-danger");
    Button btnBack = new Button("Back to Hub");
    btnBack.getStyleClass().add("button-secondary");
    Button btnRefresh = new Button("Refresh");
    btnRefresh.getStyleClass().add("button-secondary");

    btnUpdate.setDisable(true);
    btnDelete.setDisable(true);
    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (obs, old, selected) -> {
              btnUpdate.setDisable(selected == null);
              btnDelete.setDisable(selected == null);
            });

    btnUpdate.setOnAction(
        e -> {
          Team selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            new TeamUpdateView().show(stage, selected);
          }
        });

    btnDelete.setOnAction(
        e -> {
          Team selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            deleteTeam(selected.getId(), this::fetchTeams);
          }
        });

    btnBack.setOnAction(e -> Main.showMenu(stage));
    btnRefresh.setOnAction(e -> fetchTeams());

    VBox tableWrapper = new VBox(table);
    tableWrapper.setPadding(new Insets(18, 22, 18, 22));
    VBox.setVgrow(table, Priority.ALWAYS);

    HBox leftActions = new HBox(10, btnBack, btnRefresh);
    HBox footer =
        ApiConfig.isAdmin()
            ? UiComponents.footerBar(leftActions, btnDelete, btnUpdate)
            : UiComponents.footerBar(leftActions);
    BorderPane root =
        UiComponents.pageShell(
            "Teams Directory",
            "Inspect registered futsal clubs, squad sizes, and club achievements.",
            tableWrapper,
            footer);

    Main.setContent(stage, root);
    stage.setTitle("SoccerNow — Teams Directory");
    stage.show();

    fetchTeams();
  }

  private void fetchTeams() {
    HttpRequest request =
        ApiConfig.requestBuilder("/teams").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      teams.clear();
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        List<Player> squad = new ArrayList<>();
                        if (obj.has("players") && !obj.isNull("players")) {
                          JSONArray playersArr = obj.getJSONArray("players");
                          for (int j = 0; j < playersArr.length(); j++) {
                            JSONObject pObj = playersArr.getJSONObject(j);
                            squad.add(
                                new Player(
                                    pObj.getLong("id"),
                                    pObj.optString("username", ""),
                                    pObj.optString("email", ""),
                                    pObj.optString("position", ""),
                                    pObj.optInt("jerseyNumber", 0)));
                          }
                        }
                        teams.add(
                            new Team(
                                obj.getLong("id"),
                                obj.optString("name", ""),
                                obj.optString("city", ""),
                                obj.optString("matchHistory", ""),
                                obj.optString("achievements", ""),
                                squad));
                      }
                    }));
  }

  private void deleteTeam(long id, Runnable onSuccess) {
    HttpRequest request =
        ApiConfig.requestBuilder("/teams/" + id)
            .DELETE()
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenAccept(
            resp ->
                Platform.runLater(
                    () -> {
                      if (resp.statusCode() == 200 || resp.statusCode() == 204) {
                        UiComponents.showAlert(
                            Alert.AlertType.INFORMATION, "Team deleted successfully!");
                        onSuccess.run();
                      } else {
                        UiComponents.showAlert(
                            Alert.AlertType.ERROR, "Delete failed: HTTP " + resp.statusCode());
                      }
                    }));
  }
}
