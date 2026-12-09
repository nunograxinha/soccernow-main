package pt.ul.fc.css.soccernow.javafx.view;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.controlsfx.control.CheckComboBox;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.Main;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.model.Championship;
import pt.ul.fc.css.soccernow.javafx.model.Player;
import pt.ul.fc.css.soccernow.javafx.model.Referee;
import pt.ul.fc.css.soccernow.javafx.model.Team;

public class MatchRegisterView {
  private final ObservableList<Team> teams = FXCollections.observableArrayList();
  private final ObservableList<Player> homePlayers = FXCollections.observableArrayList();
  private final ObservableList<Player> awayPlayers = FXCollections.observableArrayList();
  private final ObservableList<Referee> referees = FXCollections.observableArrayList();
  private final ObservableList<Championship> championships = FXCollections.observableArrayList();

  private TextField txtDateTime;
  private TextField txtLocation;
  private ComboBox<Team> comboHome;
  private ComboBox<Team> comboAway;
  private CheckComboBox<Player> checkComboHome;
  private CheckComboBox<Player> checkComboAway;
  private ComboBox<Player> comboHomeGk;
  private ComboBox<Player> comboAwayGk;
  private ComboBox<Referee> comboMainRef;
  private CheckComboBox<Referee> checkComboAssistants;
  private CheckBox chkFriendly;
  private ComboBox<Championship> comboChampionship;

  public void show(Stage stage) {
    stage.setTitle("SoccerNow — Schedule Match");

    Label bannerTitle = new Label("Schedule Futsal Match");
    bannerTitle.getStyleClass().add("page-banner-title");
    Label bannerSub =
        new Label("Configure fixture details, 5-a-side starting lineups, and match officials.");
    bannerSub.getStyleClass().add("page-banner-sub");
    VBox banner = new VBox(3, bannerTitle, bannerSub);
    banner.getStyleClass().add("page-banner");

    txtDateTime = new TextField();
    txtDateTime.setPromptText("2026-12-20 19:30");
    txtDateTime.setMaxWidth(Double.MAX_VALUE);

    txtLocation = new TextField();
    txtLocation.setPromptText("Lisbon Arena");
    txtLocation.setMaxWidth(Double.MAX_VALUE);

    comboHome = new ComboBox<>(teams);
    comboHome.setPromptText("Select Home Team");
    comboHome.setMaxWidth(Double.MAX_VALUE);

    comboAway = new ComboBox<>(teams);
    comboAway.setPromptText("Select Away Team");
    comboAway.setMaxWidth(Double.MAX_VALUE);

    checkComboHome = new CheckComboBox<>(homePlayers);
    checkComboHome.setTitle("Select 5 starters...");
    checkComboHome.setMaxWidth(Double.MAX_VALUE);

    checkComboAway = new CheckComboBox<>(awayPlayers);
    checkComboAway.setTitle("Select 5 starters...");
    checkComboAway.setMaxWidth(Double.MAX_VALUE);

    comboHomeGk = new ComboBox<>();
    comboHomeGk.setPromptText("Select Home Goalkeeper");
    comboHomeGk.setMaxWidth(Double.MAX_VALUE);

    comboAwayGk = new ComboBox<>();
    comboAwayGk.setPromptText("Select Away Goalkeeper");
    comboAwayGk.setMaxWidth(Double.MAX_VALUE);

    comboMainRef = new ComboBox<>(referees);
    comboMainRef.setPromptText("Select Main Referee");
    comboMainRef.setMaxWidth(Double.MAX_VALUE);

    checkComboAssistants = new CheckComboBox<>(referees);
    checkComboAssistants.setTitle("Optional assistants...");
    checkComboAssistants.setMaxWidth(Double.MAX_VALUE);

    chkFriendly = new CheckBox("Friendly Match");
    chkFriendly.setSelected(true);

    comboChampionship = new ComboBox<>(championships);
    comboChampionship.setPromptText("Select Championship");
    comboChampionship.setMaxWidth(Double.MAX_VALUE);
    comboChampionship.setDisable(chkFriendly.isSelected());
    chkFriendly
        .selectedProperty()
        .addListener((obs, old, val) -> comboChampionship.setDisable(val));

    Label lblStatus = new Label();
    lblStatus.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
    lblStatus.setWrapText(true);
    Button btnCreate = new Button("Schedule Match");
    Button btnCancel = new Button("Cancel");
    btnCancel.getStyleClass().add("button-secondary");

    comboHome.setOnAction(
        e -> {
          Team team = comboHome.getValue();
          homePlayers.clear();
          if (team != null) {
            fetchTeamPlayers(team.getId(), homePlayers);
          }
        });
    comboAway.setOnAction(
        e -> {
          Team team = comboAway.getValue();
          awayPlayers.clear();
          if (team != null) {
            fetchTeamPlayers(team.getId(), awayPlayers);
          }
        });

    checkComboHome
        .getCheckModel()
        .getCheckedItems()
        .addListener(
            (ListChangeListener<Player>)
                c -> comboHomeGk.getItems().setAll(checkComboHome.getCheckModel().getCheckedItems()));
    checkComboAway
        .getCheckModel()
        .getCheckedItems()
        .addListener(
            (ListChangeListener<Player>)
                c -> comboAwayGk.getItems().setAll(checkComboAway.getCheckModel().getCheckedItems()));

    // Section 1: Match Details
    GridPane detailsGrid = twoColumnGrid();
    detailsGrid.add(labeledField("DATE & TIME (YYYY-MM-DD HH:MM)", txtDateTime), 0, 0);
    detailsGrid.add(labeledField("VENUE / LOCATION", txtLocation), 1, 0);
    VBox detailsCard = sectionCard("Match Details", detailsGrid);

    // Section 2: Home & Away Teams side by side
    VBox homeBox =
        new VBox(
            10,
            labeledField("CLUB", comboHome),
            labeledField("STARTING 5 PLAYERS", checkComboHome),
            labeledField("GOALKEEPER", comboHomeGk));
    VBox awayBox =
        new VBox(
            10,
            labeledField("CLUB", comboAway),
            labeledField("STARTING 5 PLAYERS", checkComboAway),
            labeledField("GOALKEEPER", comboAwayGk));
    VBox homeCard = sectionCard("Home Side", homeBox);
    VBox awayCard = sectionCard("Away Side", awayBox);
    HBox.setHgrow(homeCard, Priority.ALWAYS);
    HBox.setHgrow(awayCard, Priority.ALWAYS);
    HBox teamsRow = new HBox(14, homeCard, awayCard);

    // Section 3: Officials & Competition
    GridPane officialGrid = twoColumnGrid();
    officialGrid.add(labeledField("MAIN REFEREE", comboMainRef), 0, 0);
    officialGrid.add(labeledField("ASSISTANT REFEREES", checkComboAssistants), 1, 0);
    officialGrid.add(chkFriendly, 0, 1);
    officialGrid.add(labeledField("CHAMPIONSHIP", comboChampionship), 1, 1);
    VBox officialCard = sectionCard("Officiating & Competition", officialGrid);

    VBox content = new VBox(14, detailsCard, teamsRow, officialCard);
    content.setPadding(new Insets(18, 22, 18, 22));

    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox footer = new HBox(12, lblStatus, spacer, btnCancel, btnCreate);
    footer.setAlignment(Pos.CENTER_LEFT);
    footer.getStyleClass().add("footer-bar");

    BorderPane root = new BorderPane();
    root.setTop(banner);
    root.setCenter(scrollPane);
    root.setBottom(footer);

    btnCancel.setOnAction(e -> Main.showMenu(stage));
    btnCreate.setOnAction(e -> handleCreateMatch(stage, lblStatus));

    Main.setContent(stage, root);
    fetchTeams();
    fetchReferees();
    fetchChampionships();
  }

  private void handleCreateMatch(Stage stage, Label lblStatus) {
    String validationError = validateMatchForm();
    if (validationError != null) {
      lblStatus.setText(validationError);
      return;
    }
    submitMatch(stage, buildMatchPayload(), lblStatus);
  }

  private String validateMatchForm() {
    String dateTime = txtDateTime.getText().trim();
    try {
      LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    } catch (DateTimeParseException ex) {
      return "Invalid date/time. Expected format: yyyy-MM-dd HH:mm";
    }
    if (hasMissingRequiredFields()) {
      return "Fill in all required fields and select 5 starters + goalkeeper per team and a main referee.";
    }
    ObservableList<Player> selHome = checkComboHome.getCheckModel().getCheckedItems();
    ObservableList<Player> selAway = checkComboAway.getCheckModel().getCheckedItems();
    if (!selHome.contains(comboHomeGk.getValue()) || !selAway.contains(comboAwayGk.getValue())) {
      return "Goalkeepers must be among the 5 selected starters.";
    }
    if (!chkFriendly.isSelected() && comboChampionship.getValue() == null) {
      return "Select a championship for competitive matches.";
    }
    boolean mainCertified = comboMainRef.getValue().isCertified();
    boolean anyAssistantCertified =
        checkComboAssistants.getCheckModel().getCheckedItems().stream()
            .anyMatch(Referee::isCertified);
    if (!mainCertified && !anyAssistantCertified) {
      return "At least one officiating referee must be certified.";
    }
    return null;
  }

  private boolean hasMissingRequiredFields() {
    return txtLocation.getText().trim().isEmpty()
        || comboHome.getValue() == null
        || comboAway.getValue() == null
        || checkComboHome.getCheckModel().getCheckedItems().size() != 5
        || checkComboAway.getCheckModel().getCheckedItems().size() != 5
        || comboHomeGk.getValue() == null
        || comboAwayGk.getValue() == null
        || comboMainRef.getValue() == null;
  }

  private JSONObject buildMatchPayload() {
    Referee mainRef = comboMainRef.getValue();
    ObservableList<Player> selHome = checkComboHome.getCheckModel().getCheckedItems();
    ObservableList<Player> selAway = checkComboAway.getCheckModel().getCheckedItems();
    List<Long> assistantIds =
        checkComboAssistants.getCheckModel().getCheckedItems().stream()
            .filter(r -> r.getId() != mainRef.getId())
            .map(Referee::getId)
            .toList();

    JSONObject json =
        new JSONObject()
            .put("dateTime", txtDateTime.getText().trim())
            .put("location", txtLocation.getText().trim())
            .put("homeTeamId", comboHome.getValue().getId())
            .put("awayTeamId", comboAway.getValue().getId())
            .put("homePlayerIds", selHome.stream().map(Player::getId).toArray())
            .put("homeGoalkeeperId", comboHomeGk.getValue().getId())
            .put("awayPlayerIds", selAway.stream().map(Player::getId).toArray())
            .put("awayGoalkeeperId", comboAwayGk.getValue().getId())
            .put("mainRefereeId", mainRef.getId())
            .put("assistantRefereeIds", assistantIds)
            .put("friendly", chkFriendly.isSelected());

    if (!chkFriendly.isSelected() && comboChampionship.getValue() != null) {
      json.put("championshipId", comboChampionship.getValue().getId());
    }
    return json;
  }

  private void submitMatch(Stage stage, JSONObject json, Label lblStatus) {
    HttpRequest request =
        ApiConfig.requestBuilder("/matches")
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::statusCode)
        .thenAccept(
            status ->
                Platform.runLater(
                    () -> {
                      if (status == 201 || status == 200) {
                        Main.showMenu(stage);
                      } else {
                        lblStatus.setText("Failed to schedule match: HTTP " + status);
                      }
                    }));
  }

  private static GridPane twoColumnGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(16);
    grid.setVgap(12);
    ColumnConstraints c1 = new ColumnConstraints();
    c1.setPercentWidth(50);
    ColumnConstraints c2 = new ColumnConstraints();
    c2.setPercentWidth(50);
    grid.getColumnConstraints().addAll(c1, c2);
    return grid;
  }

  private static VBox sectionCard(String titleText, javafx.scene.Node body) {
    Label title = new Label(titleText);
    title.getStyleClass().add("section-title");
    VBox card = new VBox(10, title, body);
    card.getStyleClass().add("section-card");
    return card;
  }

  private static VBox labeledField(String labelText, javafx.scene.Node field) {
    Label lbl = new Label(labelText);
    lbl.getStyleClass().add("field-label");
    return new VBox(5, lbl, field);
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
                        teams.add(
                            new Team(
                                obj.getLong("id"),
                                obj.optString("name", ""),
                                obj.optString("city", ""),
                                obj.optString("matchHistory", ""),
                                obj.optString("achievements", "")));
                      }
                    }));
  }

  private void fetchTeamPlayers(long teamId, ObservableList<Player> target) {
    HttpRequest request =
        ApiConfig.requestBuilder("/teams/" + teamId + "/players")
            .build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(request, HttpResponse.BodyHandlers.ofString())
        .thenApply(HttpResponse::body)
        .thenAccept(
            json ->
                Platform.runLater(
                    () -> {
                      target.clear();
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        target.add(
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

  private void fetchChampionships() {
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
                      if (!json.trim().startsWith("[")) return;
                      JSONArray arr = new JSONArray(json);
                      for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        championships.add(
                            new Championship(
                                obj.getLong("id"),
                                obj.optString("name", ""),
                                obj.isNull("startDate")
                                    ? null
                                    : LocalDate.parse(obj.getString("startDate")),
                                obj.isNull("endDate")
                                    ? null
                                    : LocalDate.parse(obj.getString("endDate")),
                                obj.optString("format", "")));
                      }
                    }));
  }
}
