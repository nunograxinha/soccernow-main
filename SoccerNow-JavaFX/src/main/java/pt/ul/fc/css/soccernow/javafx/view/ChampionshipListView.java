package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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

public class ChampionshipListView {
  private final ObservableList<ChampionshipSummary> championships =
      FXCollections.observableArrayList();
  private final ObservableList<StandingRow> standings = FXCollections.observableArrayList();
  private final Map<Long, String> teamNames = new HashMap<>();
  private JSONArray cachedMatches = new JSONArray();
  private Label standingsHeading;
  private VBox standingsCard;

  public void show(Stage stage) {
    stage.setTitle("SoccerNow — Championships Directory");

    TableView<ChampionshipSummary> table = new TableView<>(championships);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.setPrefHeight(175);

    TableColumn<ChampionshipSummary, String> nameCol = new TableColumn<>("Name");
    nameCol.setCellValueFactory(data -> data.getValue().nameProperty());

    TableColumn<ChampionshipSummary, String> startCol = new TableColumn<>("Start Date");
    startCol.setCellValueFactory(data -> data.getValue().startDateProperty());

    TableColumn<ChampionshipSummary, String> endCol = new TableColumn<>("End Date");
    endCol.setCellValueFactory(data -> data.getValue().endDateProperty());

    TableColumn<ChampionshipSummary, String> formatCol = new TableColumn<>("Format");
    formatCol.setCellValueFactory(data -> data.getValue().formatProperty());

    table.getColumns().setAll(List.of(nameCol, startCol, endCol, formatCol));

    Button btnUpdate = new Button("Update Championship");
    Button btnDelete = new Button("Delete");
    btnDelete.getStyleClass().add("button-danger");
    Button btnBack = new Button("Back to Hub");
    btnBack.getStyleClass().add("button-secondary");
    Button btnRefresh = new Button("Refresh");
    btnRefresh.getStyleClass().add("button-secondary");

    TableView<StandingRow> standingsTable = createStandingsTable();
    standingsHeading = new Label("Select a LEAGUE championship to view standings");
    standingsHeading.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

    btnBack.setOnAction(e -> Main.showMenu(stage));
    btnRefresh.setOnAction(e -> loadAllData(table));

    btnUpdate.setDisable(true);
    btnDelete.setDisable(true);

    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (obs, old, selected) -> {
              btnUpdate.setDisable(selected == null);
              btnDelete.setDisable(selected == null);
              updateStandingsFor(selected);
            });

    btnUpdate.setOnAction(
        e -> {
          ChampionshipSummary selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            new ChampionshipUpdateView().show(stage, selected);
          }
        });

    btnDelete.setOnAction(
        e -> {
          ChampionshipSummary selected = table.getSelectionModel().getSelectedItem();
          if (selected != null) {
            HttpRequest request =
                ApiConfig.requestBuilder("/championships/" + selected.getId())
                    .DELETE()
                    .build();
            ApiConfig.HTTP_CLIENT
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(resp -> Platform.runLater(() -> championships.remove(selected)));
          }
        });

    VBox champsCard = UiComponents.sectionCard("Tournaments", table);
    standingsCard =
        UiComponents.sectionCard(
            "League Standings", new VBox(8, standingsHeading, standingsTable));
    VBox content = UiComponents.paddedContent(champsCard, standingsCard);

    HBox leftActions = new HBox(10, btnBack, btnRefresh);
    HBox footer =
        ApiConfig.isAdmin()
            ? UiComponents.footerBar(leftActions, btnDelete, btnUpdate)
            : UiComponents.footerBar(leftActions);
    BorderPane root =
        UiComponents.pageShell(
            "Championships Directory",
            "Manage active futsal tournaments, competition formats, and live league standings.",
            UiComponents.scrollable(content),
            footer);

    Main.setContent(stage, root);
    stage.show();

    loadAllData(table);
  }

  private TableView<StandingRow> createStandingsTable() {
    TableView<StandingRow> table = new TableView<>(standings);
    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.setPrefHeight(210);
    table.setPlaceholder(new Label("No league fixtures recorded for this tournament yet."));

    TableColumn<StandingRow, Number> rankCol = new TableColumn<>("#");
    rankCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().rank()));
    rankCol.setMaxWidth(48);

    TableColumn<StandingRow, String> clubCol = new TableColumn<>("Club");
    clubCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().teamName()));

    TableColumn<StandingRow, Number> pCol = new TableColumn<>("P");
    pCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().played()));
    TableColumn<StandingRow, Number> wCol = new TableColumn<>("W");
    wCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().won()));
    TableColumn<StandingRow, Number> dCol = new TableColumn<>("D");
    dCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().drawn()));
    TableColumn<StandingRow, Number> lCol = new TableColumn<>("L");
    lCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().lost()));
    TableColumn<StandingRow, Number> gfCol = new TableColumn<>("GF");
    gfCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().goalsFor()));
    TableColumn<StandingRow, Number> gaCol = new TableColumn<>("GA");
    gaCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().goalsAgainst()));
    TableColumn<StandingRow, String> gdCol = new TableColumn<>("GD");
    gdCol.setCellValueFactory(
        d -> {
          int gd = d.getValue().goalDifference();
          return new SimpleStringProperty(gd >= 0 ? "+" + gd : String.valueOf(gd));
        });
    TableColumn<StandingRow, Number> ptsCol = new TableColumn<>("PTS");
    ptsCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().points()));

    table
        .getColumns()
        .setAll(List.of(rankCol, clubCol, pCol, wCol, dCol, lCol, gfCol, gaCol, gdCol, ptsCol));
    return table;
  }

  private void loadAllData(TableView<ChampionshipSummary> table) {
    HttpRequest teamsReq = ApiConfig.requestBuilder("/teams").build();
    HttpRequest matchesReq = ApiConfig.requestBuilder("/matches").build();
    HttpRequest champsReq = ApiConfig.requestBuilder("/championships").build();

    ApiConfig.HTTP_CLIENT
        .sendAsync(teamsReq, HttpResponse.BodyHandlers.ofString())
        .thenCombine(
            ApiConfig.HTTP_CLIENT.sendAsync(matchesReq, HttpResponse.BodyHandlers.ofString()),
            (teamsResp, matchesResp) -> new String[] {teamsResp.body(), matchesResp.body()})
        .thenCombine(
            ApiConfig.HTTP_CLIENT.sendAsync(champsReq, HttpResponse.BodyHandlers.ofString()),
            (pair, champsResp) -> new String[] {pair[0], pair[1], champsResp.body()})
        .thenAccept(
            bodies ->
                Platform.runLater(
                    () -> {
                      teamNames.clear();
                      if (bodies[0].trim().startsWith("[")) {
                        JSONArray tArr = new JSONArray(bodies[0]);
                        for (int i = 0; i < tArr.length(); i++) {
                          JSONObject t = tArr.getJSONObject(i);
                          teamNames.put(t.getLong("id"), t.optString("name", ""));
                        }
                      }
                      cachedMatches =
                          bodies[1].trim().startsWith("[")
                              ? new JSONArray(bodies[1])
                              : new JSONArray();

                      ChampionshipSummary prevSelected =
                          table.getSelectionModel().getSelectedItem();
                      Long prevId = prevSelected != null ? prevSelected.getId() : null;

                      championships.clear();
                      if (bodies[2].trim().startsWith("[")) {
                        JSONArray arr = new JSONArray(bodies[2]);
                        for (int i = 0; i < arr.length(); i++) {
                          JSONObject obj = arr.getJSONObject(i);
                          championships.add(
                              new ChampionshipSummary(
                                  obj.getLong("id"),
                                  obj.optString("name", ""),
                                  obj.optString("startDate", ""),
                                  obj.optString("endDate", ""),
                                  obj.optString("format", "")));
                        }
                      }

                      ChampionshipSummary toSelect =
                          championships.stream()
                              .filter(c -> prevId != null && c.getId() == prevId)
                              .findFirst()
                              .orElseGet(
                                  () ->
                                      championships.stream()
                                          .filter(c -> "LEAGUE".equalsIgnoreCase(c.getFormat()))
                                          .findFirst()
                                          .orElse(null));
                      if (toSelect != null) {
                        table.getSelectionModel().select(toSelect);
                        updateStandingsFor(toSelect);
                      } else {
                        updateStandingsFor(null);
                      }
                    }));
  }

  private void updateStandingsFor(ChampionshipSummary champ) {
    standings.clear();
    boolean showStandings = champ != null && "LEAGUE".equalsIgnoreCase(champ.getFormat());
    if (standingsCard != null) {
      standingsCard.setVisible(showStandings);
      standingsCard.setManaged(showStandings);
    }
    if (!showStandings) {
      return;
    }
    standingsHeading.setText(champ.getName() + " — Win = 3 pts • Draw = 1 pt • Loss = 0 pts");

    Map<Long, int[]> stats = new HashMap<>(); // [played, won, drawn, lost, gf, ga]
    for (int i = 0; i < cachedMatches.length(); i++) {
      JSONObject m = cachedMatches.getJSONObject(i);
      if (m.isNull("championshipId") || m.optLong("championshipId", -1) != champ.getId()) {
        continue;
      }
      long homeId = m.optLong("homeTeamId", -1);
      long awayId = m.optLong("awayTeamId", -1);
      if (homeId < 0 || awayId < 0) continue;

      int[] home = stats.computeIfAbsent(homeId, k -> new int[6]);
      int[] away = stats.computeIfAbsent(awayId, k -> new int[6]);

      if ("FINISHED".equals(m.optString("status"))
          && !m.isNull("homeGoals")
          && !m.isNull("awayGoals")) {
        int hg = m.getInt("homeGoals");
        int ag = m.getInt("awayGoals");
        home[0]++;
        away[0]++;
        home[4] += hg;
        home[5] += ag;
        away[4] += ag;
        away[5] += hg;
        if (hg > ag) {
          home[1]++;
          away[3]++;
        } else if (hg < ag) {
          away[1]++;
          home[3]++;
        } else {
          home[2]++;
          away[2]++;
        }
      }
    }

    List<StandingRow> rows =
        stats.entrySet().stream()
            .map(
                e -> {
                  int[] s = e.getValue();
                  int gd = s[4] - s[5];
                  int pts = s[1] * 3 + s[2];
                  return new StandingRow(
                      0,
                      teamNames.getOrDefault(e.getKey(), "Team #" + e.getKey()),
                      s[0],
                      s[1],
                      s[2],
                      s[3],
                      s[4],
                      s[5],
                      gd,
                      pts);
                })
            .sorted(
                Comparator.comparingInt(StandingRow::points)
                    .reversed()
                    .thenComparing(Comparator.comparingInt(StandingRow::goalDifference).reversed())
                    .thenComparing(Comparator.comparingInt(StandingRow::goalsFor).reversed())
                    .thenComparing(StandingRow::teamName, String.CASE_INSENSITIVE_ORDER))
            .toList();

    for (int i = 0; i < rows.size(); i++) {
      StandingRow r = rows.get(i);
      standings.add(
          new StandingRow(
              i + 1,
              r.teamName(),
              r.played(),
              r.won(),
              r.drawn(),
              r.lost(),
              r.goalsFor(),
              r.goalsAgainst(),
              r.goalDifference(),
              r.points()));
    }
  }

  private record StandingRow(
      int rank,
      String teamName,
      int played,
      int won,
      int drawn,
      int lost,
      int goalsFor,
      int goalsAgainst,
      int goalDifference,
      int points) {}

  public static class ChampionshipSummary {
    private final SimpleLongProperty id;
    private final SimpleStringProperty name;
    private final SimpleStringProperty startDate;
    private final SimpleStringProperty endDate;
    private final SimpleStringProperty format;

    public ChampionshipSummary(
        long id, String name, String startDate, String endDate, String format) {
      this.id = new SimpleLongProperty(id);
      this.name = new SimpleStringProperty(name);
      this.startDate = new SimpleStringProperty(startDate);
      this.endDate = new SimpleStringProperty(endDate);
      this.format = new SimpleStringProperty(format);
    }

    public long getId() {
      return id.get();
    }

    public SimpleLongProperty idProperty() {
      return id;
    }

    public String getName() {
      return name.get();
    }

    public SimpleStringProperty nameProperty() {
      return name;
    }

    public String getStartDate() {
      return startDate.get();
    }

    public SimpleStringProperty startDateProperty() {
      return startDate;
    }

    public String getEndDate() {
      return endDate.get();
    }

    public SimpleStringProperty endDateProperty() {
      return endDate;
    }

    public String getFormat() {
      return format.get();
    }

    public SimpleStringProperty formatProperty() {
      return format;
    }
  }
}
