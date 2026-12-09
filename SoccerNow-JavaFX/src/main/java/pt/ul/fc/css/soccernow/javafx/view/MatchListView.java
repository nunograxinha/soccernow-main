package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.model.Championship;
import pt.ul.fc.css.soccernow.javafx.model.Team;

public class MatchListView {

  private final ObservableList<MatchSummary> matches = FXCollections.observableArrayList();
  private final ObservableList<Team> teams = FXCollections.observableArrayList();
  private final ObservableList<Championship> championships = FXCollections.observableArrayList();

  public void show(Stage stage) {
    stage.setTitle("SoccerNow — Matches Directory");

    TableView<MatchSummary> table = new TableView<>(matches);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    TableColumn<MatchSummary, String> colHome = new TableColumn<>("Home Team");
    colHome.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().homeTeam));

    TableColumn<MatchSummary, String> colAway = new TableColumn<>("Away Team");
    colAway.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().awayTeam));

    TableColumn<MatchSummary, String> colLocation = new TableColumn<>("Location");
    colLocation.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().location));

    TableColumn<MatchSummary, String> colDate = new TableColumn<>("Date & Time");
    colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().dateTime));

    TableColumn<MatchSummary, String> colStatus = new TableColumn<>("Status");
    colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().status));

    TableColumn<MatchSummary, String> colType = new TableColumn<>("Type");
    colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().matchType));

    TableColumn<MatchSummary, String> colChampionship = new TableColumn<>("Championship");
    colChampionship.setCellValueFactory(
        data -> new SimpleStringProperty(data.getValue().championship));

    TableColumn<MatchSummary, String> colHomeGoals = new TableColumn<>("Home Goals");
    colHomeGoals.setCellValueFactory(
        data ->
            new SimpleStringProperty(
                data.getValue().homeGoals != null ? data.getValue().homeGoals.toString() : "-"));

    TableColumn<MatchSummary, String> colAwayGoals = new TableColumn<>("Away Goals");
    colAwayGoals.setCellValueFactory(
        data ->
            new SimpleStringProperty(
                data.getValue().awayGoals != null ? data.getValue().awayGoals.toString() : "-"));

    table
        .getColumns()
        .setAll(
            List.of(
                colHome,
                colAway,
                colLocation,
                colDate,
                colStatus,
                colType,
                colChampionship,
                colHomeGoals,
                colAwayGoals));

    Button btnResult = new Button("Record Result");
    Button btnStatus = new Button("Update Status");
    Button btnBack = new Button("Back to Hub");
    btnBack.getStyleClass().add("button-secondary");
    Button btnRefresh = new Button("Refresh");
    btnRefresh.getStyleClass().add("button-secondary");

    btnResult.setDisable(true);
    btnStatus.setDisable(true);

    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (obs, old, selected) -> {
              if (selected != null) {
                btnResult.setDisable(
                    !("IN_PROGRESS".equals(selected.status)
                        || "FINISHED".equals(selected.status)));
                btnStatus.setDisable(false);
              } else {
                btnResult.setDisable(true);
                btnStatus.setDisable(true);
              }
            });

    btnResult.setOnAction(
        e -> {
          MatchSummary selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            showResultDialog(
                selected.id,
                selected.homeTeam,
                selected.awayTeam,
                selected.homeGoals,
                selected.awayGoals);
          }
        });

    btnStatus.setOnAction(
        e -> {
          MatchSummary selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            showUpdateStatusDialog(selected.id, selected.status, selected.dateTime);
          }
        });

    btnBack.setOnAction(e -> Main.showMenu(stage));
    btnRefresh.setOnAction(e -> fetchChampionships(() -> fetchTeams(this::fetchMatches)));

    VBox tableWrapper = new VBox(table);
    tableWrapper.setPadding(new Insets(18, 22, 18, 22));
    javafx.scene.layout.VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

    HBox leftActions = new HBox(10, btnBack, btnRefresh);
    HBox footer =
        ApiConfig.canManageMatches()
            ? UiComponents.footerBar(leftActions, btnStatus, btnResult)
            : UiComponents.footerBar(leftActions);
    BorderPane root =
        UiComponents.pageShell(
            "Matches Directory",
            "Browse scheduled and completed fixtures, update status, and record scores.",
            tableWrapper,
            footer);

    Main.setContent(stage, root);
    fetchChampionships(() -> fetchTeams(this::fetchMatches));
  }

  private void fetchChampionships(Runnable onFinish) {
    HttpRequest request =
        ApiConfig.requestBuilder("/championships").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      championships.clear();
                      if (json.trim().startsWith("[")) {
                        JSONArray arr = new JSONArray(json);
                        for (int i = 0; i < arr.length(); i++) {
                          JSONObject obj = arr.getJSONObject(i);
                          championships.add(
                              new Championship(obj.getLong("id"), obj.optString("name", "")));
                        }
                      }
                      onFinish.run();
                    }));
  }

  private void fetchTeams(Runnable onFinish) {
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
                      if (json.trim().startsWith("[")) {
                        JSONArray arr = new JSONArray(json);
                        for (int i = 0; i < arr.length(); i++) {
                          JSONObject obj = arr.getJSONObject(i);
                          teams.add(
                              new Team(
                                  obj.getLong("id"),
                                  obj.optString("name", ""),
                                  obj.optString("city", ""),
                                  obj.optString("matchHistory", ""),
                                  obj.optString("achievements", "")));
                        }
                      }
                      onFinish.run();
                    }));
  }

  private String getTeamNameById(long id) {
    for (Team t : teams) {
      if (t.getId() == id) return t.getName();
    }
    return "";
  }

  private String getChampionshipNameById(long id) {
    for (Championship c : championships) {
      if (c.getId() == id) return c.getName();
    }
    return "";
  }

  private static Long optLong(JSONObject obj, String key) {
    return obj.has(key) && !obj.isNull(key) ? obj.getLong(key) : null;
  }

  private static Integer optInt(JSONObject obj, String key) {
    return obj.has(key) && !obj.isNull(key) ? obj.getInt(key) : null;
  }

  private void fetchMatches() {
    HttpRequest request =
        ApiConfig.requestBuilder("/matches").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      matches.clear();
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        Long homeTeamId = optLong(obj, "homeTeamId");
                        String homeTeam = homeTeamId != null ? getTeamNameById(homeTeamId) : "";
                        Long awayTeamId = optLong(obj, "awayTeamId");
                        String awayTeam = awayTeamId != null ? getTeamNameById(awayTeamId) : "";
                        Integer homeGoals = optInt(obj, "homeGoals");
                        Integer awayGoals = optInt(obj, "awayGoals");
                        boolean friendly = obj.optBoolean("friendly", false);
                        String matchType = friendly ? "Friendly" : "Championship";
                        Long championshipId = optLong(obj, "championshipId");
                        String championship =
                            championshipId != null ? getChampionshipNameById(championshipId) : "";

                        matches.add(
                            new MatchSummary(
                                obj.getLong("id"),
                                homeTeam,
                                awayTeam,
                                obj.optString("location", ""),
                                obj.optString("dateTime", ""),
                                obj.optString("status", ""),
                                matchType,
                                championship,
                                homeGoals,
                                awayGoals));
                      }
                    }));
  }

  private void showResultDialog(
      long matchId, String homeTeam, String awayTeam, Integer currentHome, Integer currentAway) {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("SoccerNow — Record Match Result");

    TextField txtHome = new TextField(currentHome != null ? currentHome.toString() : "");
    txtHome.setPromptText("0");
    txtHome.setMaxWidth(Double.MAX_VALUE);

    TextField txtAway = new TextField(currentAway != null ? currentAway.toString() : "");
    txtAway.setPromptText("0");
    txtAway.setMaxWidth(Double.MAX_VALUE);

    VBox form =
        new VBox(
            12,
            UiComponents.labeledField(homeTeam.toUpperCase() + " GOALS", txtHome),
            UiComponents.labeledField(awayTeam.toUpperCase() + " GOALS", txtAway));
    form.setPrefWidth(320);
    form.setPadding(new Insets(8, 4, 8, 4));

    ButtonType saveBtnType = new ButtonType("Save Result", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().setContent(form);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, saveBtnType);
    UiComponents.styleDialog(dialog);

    dialog.setResultConverter(
        btn -> {
          if (btn == saveBtnType) {
            try {
              int homeGoals = Integer.parseInt(txtHome.getText().trim());
              int awayGoals = Integer.parseInt(txtAway.getText().trim());
              submitResult(matchId, homeGoals, awayGoals);
            } catch (NumberFormatException e) {
              UiComponents.showAlert(
                  Alert.AlertType.ERROR, "Please enter valid integer scores.");
            }
          }
          return null;
        });

    dialog.showAndWait();
  }

  private void showUpdateStatusDialog(long matchId, String currentStatus, String currentDateTime) {
    Dialog<ButtonType> dialog = new Dialog<>();
    dialog.setTitle("SoccerNow — Update Match Status");

    ComboBox<String> comboStatus = new ComboBox<>();
    comboStatus
        .getItems()
        .setAll("SCHEDULED", "IN_PROGRESS", "FINISHED", "CANCELLED", "POSTPONED");
    comboStatus.setValue(currentStatus);
    comboStatus.setMaxWidth(Double.MAX_VALUE);

    TextField txtDateTime = new TextField(currentDateTime);
    txtDateTime.setPromptText("yyyy-MM-dd HH:mm");
    txtDateTime.setMaxWidth(Double.MAX_VALUE);

    VBox form =
        new VBox(
            12,
            UiComponents.labeledField("MATCH STATUS", comboStatus),
            UiComponents.labeledField("DATE & TIME (YYYY-MM-DD HH:MM)", txtDateTime));
    form.setPrefWidth(340);
    form.setPadding(new Insets(8, 4, 8, 4));

    ButtonType updateBtnType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().setContent(form);
    dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, updateBtnType);
    UiComponents.styleDialog(dialog);

    dialog.setResultConverter(
        btn -> {
          if (btn == updateBtnType) {
            submitStatusUpdate(matchId, comboStatus.getValue(), txtDateTime.getText().trim());
          }
          return null;
        });

    dialog.showAndWait();
  }

  private void submitResult(long matchId, int homeGoals, int awayGoals) {
    JSONObject body = new JSONObject().put("homeGoals", homeGoals).put("awayGoals", awayGoals);

    HttpRequest request =
        ApiConfig.requestBuilder("/matches/" + matchId + "/result")
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenAccept(
            resp ->
                Platform.runLater(
                    () -> {
                      if (resp.statusCode() == 200) {
                        UiComponents.showAlert(
                            Alert.AlertType.INFORMATION, "Result recorded successfully!");
                        fetchMatches();
                      } else {
                        UiComponents.showAlert(
                            Alert.AlertType.ERROR,
                            "Failed to record result: HTTP " + resp.statusCode());
                      }
                    }));
  }

  private void submitStatusUpdate(long matchId, String newStatus, String newDateTime) {
    JSONObject body = new JSONObject().put("status", newStatus).put("dateTime", newDateTime);

    HttpRequest request =
        ApiConfig.requestBuilder("/matches/" + matchId + "/status")
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenAccept(
            resp ->
                Platform.runLater(
                    () -> {
                      if (resp.statusCode() == 200) {
                        UiComponents.showAlert(
                            Alert.AlertType.INFORMATION, "Status updated successfully!");
                        fetchMatches();
                      } else {
                        UiComponents.showAlert(
                            Alert.AlertType.ERROR,
                            "Failed to update status: HTTP " + resp.statusCode());
                      }
                    }));
  }

  private static class MatchSummary {
    final long id;
    final String homeTeam;
    final String awayTeam;
    final String location;
    final String dateTime;
    final String status;
    final String matchType;
    final String championship;
    final Integer homeGoals;
    final Integer awayGoals;

    MatchSummary(
        long id,
        String homeTeam,
        String awayTeam,
        String location,
        String dateTime,
        String status,
        String matchType,
        String championship,
        Integer homeGoals,
        Integer awayGoals) {
      this.id = id;
      this.homeTeam = homeTeam;
      this.awayTeam = awayTeam;
      this.location = location;
      this.dateTime = dateTime;
      this.status = status;
      this.matchType = matchType;
      this.championship = championship;
      this.homeGoals = homeGoals;
      this.awayGoals = awayGoals;
    }
  }
}
