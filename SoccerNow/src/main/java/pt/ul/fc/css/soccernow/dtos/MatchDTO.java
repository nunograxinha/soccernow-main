package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MatchDTO {
  private Long id;

  @NotBlank(message = "Match date and time is required (yyyy-MM-dd HH:mm)")
  private String dateTime;

  @NotBlank(message = "Location is required")
  private String location;

  @NotNull(message = "Home team ID is required")
  private Long homeTeamId;

  @NotNull(message = "Away team ID is required")
  private Long awayTeamId;

  @NotNull(message = "Main referee ID is required")
  private Long mainRefereeId;

  private Long[] assistantRefereeIds;

  @NotNull(message = "Home player IDs are required")
  private Long[] homePlayerIds;

  @NotNull(message = "Away player IDs are required")
  private Long[] awayPlayerIds;

  @NotNull(message = "Home goalkeeper ID is required")
  private Long homeGoalkeeperId;

  @NotNull(message = "Away goalkeeper ID is required")
  private Long awayGoalkeeperId;

  private boolean friendly;
  private Long championshipId;
  private String status;
  private Integer homeGoals;
  private Integer awayGoals;

  public MatchDTO() {}

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getDateTime() {
    return dateTime;
  }

  public void setDateTime(String dateTime) {
    this.dateTime = dateTime;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public Long getHomeTeamId() {
    return homeTeamId;
  }

  public void setHomeTeamId(Long homeTeamId) {
    this.homeTeamId = homeTeamId;
  }

  public Long getAwayTeamId() {
    return awayTeamId;
  }

  public void setAwayTeamId(Long awayTeamId) {
    this.awayTeamId = awayTeamId;
  }

  public Long getMainRefereeId() {
    return mainRefereeId;
  }

  public void setMainRefereeId(Long mainRefereeId) {
    this.mainRefereeId = mainRefereeId;
  }

  public Long[] getAssistantRefereeIds() {
    return assistantRefereeIds;
  }

  public void setAssistantRefereeIds(Long[] assistantRefereeIds) {
    this.assistantRefereeIds = assistantRefereeIds;
  }

  public Long[] getHomePlayerIds() {
    return homePlayerIds;
  }

  public void setHomePlayerIds(Long[] homePlayerIds) {
    this.homePlayerIds = homePlayerIds;
  }

  public Long[] getAwayPlayerIds() {
    return awayPlayerIds;
  }

  public void setAwayPlayerIds(Long[] awayPlayerIds) {
    this.awayPlayerIds = awayPlayerIds;
  }

  public Long getHomeGoalkeeperId() {
    return homeGoalkeeperId;
  }

  public void setHomeGoalkeeperId(Long homeGoalkeeperId) {
    this.homeGoalkeeperId = homeGoalkeeperId;
  }

  public Long getAwayGoalkeeperId() {
    return awayGoalkeeperId;
  }

  public void setAwayGoalkeeperId(Long awayGoalkeeperId) {
    this.awayGoalkeeperId = awayGoalkeeperId;
  }

  public boolean isFriendly() {
    return friendly;
  }

  public void setFriendly(boolean friendly) {
    this.friendly = friendly;
  }

  public Long getChampionshipId() {
    return championshipId;
  }

  public void setChampionshipId(Long championshipId) {
    this.championshipId = championshipId;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Integer getHomeGoals() {
    return homeGoals;
  }

  public void setHomeGoals(Integer homeGoals) {
    this.homeGoals = homeGoals;
  }

  public Integer getAwayGoals() {
    return awayGoals;
  }

  public void setAwayGoals(Integer awayGoals) {
    this.awayGoals = awayGoals;
  }
}
