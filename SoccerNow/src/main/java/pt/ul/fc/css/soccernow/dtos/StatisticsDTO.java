package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class StatisticsDTO {
  private Long id;

  @Min(value = 0, message = "Goals cannot be negative")
  private Integer goals;

  @Min(value = 0, message = "Yellow cards cannot be negative")
  @Max(value = 2, message = "A player can receive at most 2 yellow cards per match")
  private Integer yellowCards;

  @Min(value = 0, message = "Red cards cannot be negative")
  @Max(value = 1, message = "A player can receive at most 1 red card per match")
  private Integer redCards;

  @NotNull(message = "Player ID is required")
  private Long playerId;

  private String playerName;

  @NotNull(message = "Match ID is required")
  private Long matchId;

  private LocalDateTime matchDateTime;
  private String matchLocation;
  private String homeTeam;
  private String awayTeam;

  public StatisticsDTO() {}

  public StatisticsDTO(
      Long id,
      Integer goals,
      Integer yellowCards,
      Integer redCards,
      Long playerId,
      String playerName,
      Long matchId,
      LocalDateTime matchDateTime,
      String matchLocation,
      String homeTeam,
      String awayTeam) {
    this.id = id;
    this.goals = goals;
    this.yellowCards = yellowCards;
    this.redCards = redCards;
    this.playerId = playerId;
    this.playerName = playerName;
    this.matchId = matchId;
    this.matchDateTime = matchDateTime;
    this.matchLocation = matchLocation;
    this.homeTeam = homeTeam;
    this.awayTeam = awayTeam;
  }

  public Long getId() {
    return id;
  }

  public Integer getGoals() {
    return goals;
  }

  public Integer getYellowCards() {
    return yellowCards;
  }

  public Integer getRedCards() {
    return redCards;
  }

  public Long getPlayerId() {
    return playerId;
  }

  public String getPlayerName() {
    return playerName;
  }

  public Long getMatchId() {
    return matchId;
  }

  public LocalDateTime getMatchDateTime() {
    return matchDateTime;
  }

  public String getMatchLocation() {
    return matchLocation;
  }

  public String getHomeTeam() {
    return homeTeam;
  }

  public String getAwayTeam() {
    return awayTeam;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setGoals(Integer goals) {
    this.goals = goals;
  }

  public void setYellowCards(Integer yellowCards) {
    this.yellowCards = yellowCards;
  }

  public void setRedCards(Integer redCards) {
    this.redCards = redCards;
  }

  public void setPlayerId(Long playerId) {
    this.playerId = playerId;
  }

  public void setPlayerName(String playerName) {
    this.playerName = playerName;
  }

  public void setMatchId(Long matchId) {
    this.matchId = matchId;
  }

  public void setMatchDateTime(LocalDateTime matchDateTime) {
    this.matchDateTime = matchDateTime;
  }

  public void setMatchLocation(String matchLocation) {
    this.matchLocation = matchLocation;
  }

  public void setHomeTeam(String homeTeam) {
    this.homeTeam = homeTeam;
  }

  public void setAwayTeam(String awayTeam) {
    this.awayTeam = awayTeam;
  }
}
