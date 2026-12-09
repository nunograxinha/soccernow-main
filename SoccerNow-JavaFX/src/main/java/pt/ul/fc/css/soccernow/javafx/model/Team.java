package pt.ul.fc.css.soccernow.javafx.model;

import java.util.List;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;

public class Team {
  private final SimpleLongProperty id;
  private final SimpleStringProperty name;
  private final SimpleStringProperty city;
  private final SimpleStringProperty matchHistory;
  private final SimpleStringProperty achievements;
  private List<Player> players;

  public Team(long id, String name, String city, String matchHistory, String achievements) {
    this(id, name, city, matchHistory, achievements, null);
  }

  public Team(
      long id,
      String name,
      String city,
      String matchHistory,
      String achievements,
      List<Player> players) {
    this.id = new SimpleLongProperty(id);
    this.name = new SimpleStringProperty(name);
    this.city = new SimpleStringProperty(city);
    this.matchHistory = new SimpleStringProperty(matchHistory);
    this.achievements = new SimpleStringProperty(achievements);
    this.players = players;
  }

  public long getId() {
    return id.get();
  }

  public String getName() {
    return name.get();
  }

  public String getCity() {
    return city.get();
  }

  public String getMatchHistory() {
    return matchHistory.get();
  }

  public String getAchievements() {
    return achievements.get();
  }

  public List<Player> getPlayers() {
    return players;
  }

  public SimpleLongProperty idProperty() {
    return id;
  }

  public SimpleStringProperty nameProperty() {
    return name;
  }

  public SimpleStringProperty cityProperty() {
    return city;
  }

  public SimpleStringProperty matchHistoryProperty() {
    return matchHistory;
  }

  public SimpleStringProperty achievementsProperty() {
    return achievements;
  }

  public void setPlayers(List<Player> players) {
    this.players = players;
  }

  @Override
  public String toString() {
    return name.get();
  }
}
