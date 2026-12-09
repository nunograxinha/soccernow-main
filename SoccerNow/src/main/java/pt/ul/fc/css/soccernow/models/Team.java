package pt.ul.fc.css.soccernow.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "teams")
public class Team {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column private String city;

  @Column(name = "match_history", columnDefinition = "TEXT")
  private String matchHistory;

  @Column(name = "achievements", columnDefinition = "TEXT")
  private String achievements;

  @ManyToMany
  @JoinTable(
      name = "team_players",
      joinColumns = @JoinColumn(name = "team_id"),
      inverseJoinColumns = @JoinColumn(name = "player_id"))
  @JsonIgnoreProperties("teams")
  private final Set<Player> players = new HashSet<>();

  public Team() {}

  public Team(String name, String city) {
    this.name = name;
    this.city = city;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getCity() {
    return city;
  }

  public String getMatchHistory() {
    return matchHistory;
  }

  public String getAchievements() {
    return achievements;
  }

  public Set<Player> getPlayers() {
    return players;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public void setMatchHistory(String matchHistory) {
    this.matchHistory = matchHistory;
  }

  public void setAchievements(String achievements) {
    this.achievements = achievements;
  }

  public void addPlayer(Player player) {
    players.add(player);
  }

  public void removePlayer(Player player) {
    players.remove(player);
  }

  @Override
  public String toString() {
    return "Team{"
        + "id="
        + id
        + ", name='"
        + name
        + '\''
        + ", city='"
        + city
        + '\''
        + ", matchHistory='"
        + matchHistory
        + '\''
        + ", achievements='"
        + achievements
        + '\''
        + '}';
  }
}
