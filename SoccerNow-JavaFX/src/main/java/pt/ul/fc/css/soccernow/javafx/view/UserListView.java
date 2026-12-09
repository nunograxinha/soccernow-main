package pt.ul.fc.css.soccernow.javafx.view;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.model.Player;
import pt.ul.fc.css.soccernow.javafx.model.Referee;

public class UserListView {
  private final ObservableList<Player> players = FXCollections.observableArrayList();
  private final ObservableList<Referee> referees = FXCollections.observableArrayList();

  public void show(Stage stage) {
    TableView<Player> tablePlayers = new TableView<>(players);
    tablePlayers.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    TableColumn<Player, String> usernameCol = new TableColumn<>("Username");
    usernameCol.setCellValueFactory(data -> data.getValue().usernameProperty());

    TableColumn<Player, String> emailCol = new TableColumn<>("Email");
    emailCol.setCellValueFactory(data -> data.getValue().emailProperty());

    TableColumn<Player, String> positionCol = new TableColumn<>("Position");
    positionCol.setCellValueFactory(data -> data.getValue().positionProperty());

    TableColumn<Player, Number> jerseyCol = new TableColumn<>("Jersey #");
    jerseyCol.setCellValueFactory(data -> data.getValue().jerseyNumberProperty());

    tablePlayers.getColumns().setAll(List.of(usernameCol, emailCol, positionCol, jerseyCol));

    TableView<Referee> tableReferees = new TableView<>(referees);
    tableReferees.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

    TableColumn<Referee, String> refUsernameCol = new TableColumn<>("Username");
    refUsernameCol.setCellValueFactory(
        data -> new SimpleStringProperty(data.getValue().getUsername()));

    TableColumn<Referee, String> refEmailCol = new TableColumn<>("Email");
    refEmailCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

    TableColumn<Referee, String> refCertifiedCol = new TableColumn<>("Certified");
    refCertifiedCol.setCellValueFactory(
        data -> new SimpleStringProperty(data.getValue().isCertified() ? "Yes" : "No"));

    tableReferees.getColumns().setAll(List.of(refUsernameCol, refEmailCol, refCertifiedCol));

    tablePlayers.setPrefHeight(220);
    tableReferees.setPrefHeight(170);

    Button btnUpdatePlayer = new Button("Update Player");
    Button btnDeletePlayer = new Button("Delete Player");
    btnDeletePlayer.getStyleClass().add("button-danger");
    Button btnUpdateReferee = new Button("Update Referee");
    Button btnDeleteReferee = new Button("Delete Referee");
    btnDeleteReferee.getStyleClass().add("button-danger");
    Button btnBack = new Button("Back to Hub");
    btnBack.getStyleClass().add("button-secondary");
    Button btnRefresh = new Button("Refresh");
    btnRefresh.getStyleClass().add("button-secondary");

    btnUpdatePlayer.setDisable(true);
    btnDeletePlayer.setDisable(true);
    tablePlayers
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (obs, old, sel) -> {
              btnUpdatePlayer.setDisable(sel == null);
              btnDeletePlayer.setDisable(sel == null);
            });

    btnUpdateReferee.setDisable(true);
    btnDeleteReferee.setDisable(true);
    tableReferees
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (obs, old, sel) -> {
              btnUpdateReferee.setDisable(sel == null);
              btnDeleteReferee.setDisable(sel == null);
            });

    btnUpdatePlayer.setOnAction(
        e -> {
          Player selected = tablePlayers.getSelectionModel().getSelectedItem();
          if (selected != null) {
            new UserUpdateView().show(stage, selected);
          }
        });

    btnDeletePlayer.setOnAction(
        e -> {
          Player selected = tablePlayers.getSelectionModel().getSelectedItem();
          if (selected != null && UiComponents.confirmDelete("player", selected.getUsername())) {
            deleteResource("/players/" + selected.getId(), "Player", this::fetchPlayers);
          }
        });

    btnUpdateReferee.setOnAction(
        e -> {
          Referee selected = tableReferees.getSelectionModel().getSelectedItem();
          if (selected != null) {
            new UserUpdateView().show(stage, selected);
          }
        });

    btnDeleteReferee.setOnAction(
        e -> {
          Referee selected = tableReferees.getSelectionModel().getSelectedItem();
          if (selected != null && UiComponents.confirmDelete("referee", selected.getUsername())) {
            deleteResource("/referees/" + selected.getId(), "Referee", this::fetchReferees);
          }
        });

    btnBack.setOnAction(e -> Main.showMenu(stage));
    btnRefresh.setOnAction(
        e -> {
          fetchPlayers();
          fetchReferees();
        });

    HBox playerButtons = new HBox(10, btnUpdatePlayer, btnDeletePlayer);
    playerButtons.setAlignment(Pos.CENTER_RIGHT);

    HBox refereeButtons = new HBox(10, btnUpdateReferee, btnDeleteReferee);
    refereeButtons.setAlignment(Pos.CENTER_RIGHT);

    VBox playersBody =
        ApiConfig.isAdmin() ? new VBox(10, tablePlayers, playerButtons) : new VBox(10, tablePlayers);
    VBox refereesBody =
        ApiConfig.isAdmin()
            ? new VBox(10, tableReferees, refereeButtons)
            : new VBox(10, tableReferees);
    VBox playersCard = UiComponents.sectionCard("Players", playersBody);
    VBox refereesCard = UiComponents.sectionCard("Referees", refereesBody);

    VBox content = UiComponents.paddedContent(playersCard, refereesCard);
    HBox leftActions = new HBox(10, btnBack, btnRefresh);
    BorderPane root =
        UiComponents.pageShell(
            "Users Directory",
            "Browse and manage registered futsal athletes and match officials.",
            UiComponents.scrollable(content),
            UiComponents.footerBar(leftActions));

    Main.setContent(stage, root);
    stage.setTitle("SoccerNow — Users Directory");
    stage.show();

    fetchPlayers();
    fetchReferees();
  }

  private void fetchPlayers() {
    HttpRequest request =
        ApiConfig.requestBuilder("/players").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      players.clear();
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        players.add(
                            new Player(
                                obj.getLong("id"),
                                obj.optString("username", ""),
                                obj.optString("email", ""),
                                obj.optString("position", ""),
                                obj.optInt("jerseyNumber", 0)));
                      }
                    }));
  }

  private void fetchReferees() {
    HttpRequest request =
        ApiConfig.requestBuilder("/referees").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      referees.clear();
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        referees.add(
                            new Referee(
                                obj.getLong("id"),
                                obj.optString("username", ""),
                                obj.optString("email", ""),
                                obj.optBoolean("certified", false)));
                      }
                    }));
  }

  private void deleteResource(String path, String label, Runnable onSuccess) {
    HttpRequest request =
        ApiConfig.requestBuilder(path).DELETE().build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenAccept(
            resp ->
                Platform.runLater(
                    () -> {
                      if (resp.statusCode() == 200 || resp.statusCode() == 204) {
                        UiComponents.showAlert(
                            Alert.AlertType.INFORMATION, label + " deleted successfully!");
                        onSuccess.run();
                      } else {
                        UiComponents.showAlert(
                            Alert.AlertType.ERROR, "Delete failed: HTTP " + resp.statusCode());
                      }
                    }));
  }
}
