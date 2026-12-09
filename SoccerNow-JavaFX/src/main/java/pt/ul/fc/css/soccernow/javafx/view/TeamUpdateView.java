package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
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

public class TeamUpdateView {
  private final ObservableList<Player> availablePlayers = FXCollections.observableArrayList();
  private final ObservableList<Player> selectedPlayers = FXCollections.observableArrayList();

  public void show(Stage stage, Team team) {
    stage.setTitle("SoccerNow — Update Team");

    TextField txtName = new TextField(team.getName());
    txtName.setMaxWidth(Double.MAX_VALUE);
    TextField txtCity = new TextField(team.getCity());
    txtCity.setMaxWidth(Double.MAX_VALUE);
    TextField txtHistory = new TextField(team.getMatchHistory());
    txtHistory.setMaxWidth(Double.MAX_VALUE);
    TextField txtAchievements = new TextField(team.getAchievements());
    txtAchievements.setMaxWidth(Double.MAX_VALUE);

    ComboBox<Player> comboPlayers = createPlayerCombo();
    comboPlayers.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(comboPlayers, Priority.ALWAYS);

    ListView<Player> listSelected = createPlayerListView();
    listSelected.setPrefHeight(130);
    Label lblStatus = UiComponents.errorLabel();
    Label lblNoFreeAgents = new Label("No additional free agents available.");
    lblNoFreeAgents.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
    lblNoFreeAgents.setVisible(false);
    lblNoFreeAgents.setManaged(false);

    Button btnAddPlayer = new Button("+ Add");
    Runnable syncPickerState =
        () -> {
          refreshAvailableCombo(comboPlayers);
          boolean empty = comboPlayers.getItems().isEmpty();
          comboPlayers.setDisable(empty);
          btnAddPlayer.setDisable(empty);
          comboPlayers.setPromptText(empty ? "No free agents available" : "Select free agent...");
          lblNoFreeAgents.setVisible(empty);
          lblNoFreeAgents.setManaged(empty);
        };

    btnAddPlayer.setOnAction(
        e -> {
          Player selected = comboPlayers.getValue();
          if (selected != null && !selectedPlayers.contains(selected)) {
            selectedPlayers.add(selected);
            comboPlayers.setValue(null);
            syncPickerState.run();
          }
        });

    Button btnRemovePlayer = new Button("Remove Selected");
    btnRemovePlayer.getStyleClass().add("button-danger");
    btnRemovePlayer.setOnAction(
        e -> {
          Player selected = listSelected.getSelectionModel().getSelectedItem();
          if (selected != null) {
            selectedPlayers.remove(selected);
            comboPlayers.setValue(null);
            syncPickerState.run();
          }
        });

    Button btnSave = new Button("Save Changes");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");

    btnSave.setOnAction(
        e -> {
          String json =
              new JSONObject()
                  .put("name", txtName.getText().trim())
                  .put("city", txtCity.getText().trim())
                  .put("matchHistory", txtHistory.getText().trim())
                  .put("achievements", txtAchievements.getText().trim())
                  .toString();

          HttpRequest request =
              ApiConfig.requestBuilder("/teams/" + team.getId())
                  .header("Content-Type", "application/json")
                  .PUT(HttpRequest.BodyPublishers.ofString(json))
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenApply(HttpResponse::statusCode)
              .thenAccept(
                  status ->
                      Platform.runLater(
                          () -> {
                            if (status == 200) {
                              updateTeamPlayers(team.getId(), stage);
                            } else {
                              lblStatus.setText("Update failed: HTTP " + status);
                            }
                          }));
        });

    btnCancel.setOnAction(e -> new TeamListView().show(stage));

    GridPane clubGrid = UiComponents.twoColumnGrid();
    clubGrid.add(UiComponents.labeledField("TEAM NAME", txtName), 0, 0);
    clubGrid.add(UiComponents.labeledField("CITY", txtCity), 1, 0);
    clubGrid.add(UiComponents.labeledField("ACHIEVEMENTS", txtAchievements), 0, 1);
    clubGrid.add(UiComponents.labeledField("MATCH HISTORY", txtHistory), 1, 1);
    VBox clubCard = UiComponents.sectionCard("Club Information", clubGrid);

    HBox addRow = new HBox(10, comboPlayers, btnAddPlayer);
    VBox squadBody =
        new VBox(
            10,
            UiComponents.labeledField("ADD PLAYER TO SQUAD (FREE AGENTS)", addRow),
            lblNoFreeAgents,
            UiComponents.labeledField("SELECTED SQUAD", listSelected),
            btnRemovePlayer);
    VBox squadCard = UiComponents.sectionCard("Squad Roster", squadBody);

    VBox content = UiComponents.paddedContent(clubCard, squadCard);
    BorderPane root =
        UiComponents.pageShell(
            "Update Team",
            "Edit club metadata and manage assigned squad players.",
            UiComponents.scrollable(content),
            UiComponents.footerBar(lblStatus, btnCancel, btnSave));

    Main.setContent(stage, root);
    fetchAvailablePlayers(syncPickerState, team);
  }

  private ComboBox<Player> createPlayerCombo() {
    ComboBox<Player> combo = new ComboBox<>();
    combo.setPromptText("Select player");
    combo.setCellFactory(
        lv ->
            new ListCell<>() {
              @Override
              protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                setText(empty || player == null ? "" : player.getUsername());
              }
            });
    combo.setButtonCell(
        new ListCell<>() {
          @Override
          protected void updateItem(Player player, boolean empty) {
            super.updateItem(player, empty);
            setText(empty || player == null ? "" : player.getUsername());
          }
        });
    return combo;
  }

  private ListView<Player> createPlayerListView() {
    ListView<Player> list = new ListView<>(selectedPlayers);
    list.setPrefHeight(100);
    list.setCellFactory(
        lv ->
            new ListCell<>() {
              @Override
              protected void updateItem(Player player, boolean empty) {
                super.updateItem(player, empty);
                setText(empty || player == null ? "" : player.getUsername());
              }
            });
    return list;
  }

  private void fetchAvailablePlayers(Runnable onLoaded, Team team) {
    HttpRequest request =
        ApiConfig.requestBuilder("/players/free-agents").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      availablePlayers.clear();
                      selectedPlayers.clear();
                      if (team.getPlayers() != null) {
                        for (Player tp : team.getPlayers()) {
                          availablePlayers.add(tp);
                          selectedPlayers.add(tp);
                        }
                      }
                      if (json.trim().startsWith("[")) {
                        JSONArray arr = new JSONArray(json);
                        for (int i = 0; i < arr.length(); i++) {
                          JSONObject obj = arr.getJSONObject(i);
                          long id = obj.getLong("id");
                          boolean alreadyAdded =
                              availablePlayers.stream().anyMatch(p -> p.getId() == id);
                          if (!alreadyAdded) {
                            availablePlayers.add(
                                new Player(
                                    id,
                                    obj.optString("username", ""),
                                    obj.optString("email", ""),
                                    obj.optString("position", ""),
                                    obj.optInt("jerseyNumber", 0)));
                          }
                        }
                      }
                      onLoaded.run();
                    }));
  }

  private void refreshAvailableCombo(ComboBox<Player> comboPlayers) {
    comboPlayers.getItems().setAll(availablePlayers.filtered(p -> !selectedPlayers.contains(p)));
  }

  private void updateTeamPlayers(long teamId, Stage stage) {
    JSONArray playerIds = new JSONArray();
    for (Player p : selectedPlayers) {
      playerIds.put(p.getId());
    }
    JSONObject body = new JSONObject().put("playerIds", playerIds);

    HttpRequest request =
        ApiConfig.requestBuilder("/teams/" + teamId + "/players")
            .header("Content-Type", "application/json")
            .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenAccept(
            resp ->
                Platform.runLater(
                    () -> {
                      UiComponents.showAlert(
                          Alert.AlertType.INFORMATION, "Team updated successfully!");
                      new TeamListView().show(stage);
                    }));
  }
}
