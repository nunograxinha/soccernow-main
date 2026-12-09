package pt.ul.fc.css.soccernow.javafx.model;

import java.util.List;

public class Match {
  private Long id;
  private String dateTime;
  private String location;
  private Long homeTeamId;
  private Long awayTeamId;
  private List<Long> homePlayerIds;
  private Long homeGoalkeeperId;
  private List<Long> awayPlayerIds;
  private Long awayGoalkeeperId;
  private Long mainRefereeId;
  private List<Long> assistantRefereeIds;
  private String matchType;
  private String championship;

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

  public List<Long> getHomePlayerIds() {
    return homePlayerIds;
  }

  public void setHomePlayerIds(List<Long> homePlayerIds) {
    this.homePlayerIds = homePlayerIds;
  }

  public Long getHomeGoalkeeperId() {
    return homeGoalkeeperId;
  }

  public void setHomeGoalkeeperId(Long homeGoalkeeperId) {
    this.homeGoalkeeperId = homeGoalkeeperId;
  }

  public List<Long> getAwayPlayerIds() {
    return awayPlayerIds;
  }

  public void setAwayPlayerIds(List<Long> awayPlayerIds) {
    this.awayPlayerIds = awayPlayerIds;
  }

  public Long getAwayGoalkeeperId() {
    return awayGoalkeeperId;
  }

  public void setAwayGoalkeeperId(Long awayGoalkeeperId) {
    this.awayGoalkeeperId = awayGoalkeeperId;
  }

  public Long getMainRefereeId() {
    return mainRefereeId;
  }

  public void setMainRefereeId(Long mainRefereeId) {
    this.mainRefereeId = mainRefereeId;
  }

  public List<Long> getAssistantRefereeIds() {
    return assistantRefereeIds;
  }

  public void setAssistantRefereeIds(List<Long> assistantRefereeIds) {
    this.assistantRefereeIds = assistantRefereeIds;
  }

  public String getMatchType() {
    return matchType;
  }

  public void setMatchType(String matchType) {
    this.matchType = matchType;
  }

  public String getChampionship() {
    return championship;
  }

  public void setChampionship(String championship) {
    this.championship = championship;
  }
}
