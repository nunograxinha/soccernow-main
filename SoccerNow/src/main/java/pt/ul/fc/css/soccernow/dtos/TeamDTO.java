package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public class TeamDTO {
  private Long id;

  @NotBlank(message = "Team name is required")
  private String name;

  private String city;
  private String matchHistory;
  private String achievements;
  private Set<PlayerDTO> players;

  public TeamDTO() {}

  public TeamDTO(Long id, String name, String city, String matchHistory, String achievements) {
    this.id = id;
    this.name = name;
    this.city = city;
    this.matchHistory = matchHistory;
    this.achievements = achievements;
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

  public Set<PlayerDTO> getPlayers() {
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

  public void setPlayers(Set<PlayerDTO> players) {
    this.players = players;
  }
}
