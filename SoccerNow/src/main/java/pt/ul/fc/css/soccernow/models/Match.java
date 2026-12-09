package pt.ul.fc.css.soccernow.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import pt.ul.fc.css.soccernow.enums.MatchStatus;

@Entity
@Table(name = "matches")
public class Match {

  private static final String MATCH_ID_COLUMN = "match_id";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "date_time", nullable = false)
  private LocalDateTime dateTime;

  @Column(nullable = false)
  private String location;

  @ManyToOne
  @JoinColumn(name = "home_team_id", nullable = false)
  private Team homeTeam;

  @ManyToOne
  @JoinColumn(name = "away_team_id", nullable = false)
  private Team awayTeam;

  @ManyToMany
  @JoinTable(
      name = "match_referees",
      joinColumns = @JoinColumn(name = MATCH_ID_COLUMN),
      inverseJoinColumns = @JoinColumn(name = "referee_id"))
  private Set<Referee> referees = new HashSet<>();

  @ManyToOne
  @JoinColumn(name = "main_referee_id")
  private Referee mainReferee;

  @ManyToMany
  @JoinTable(
      name = "match_home_starters",
      joinColumns = @JoinColumn(name = MATCH_ID_COLUMN),
      inverseJoinColumns = @JoinColumn(name = "player_id"))
  private Set<Player> homeStarters = new HashSet<>();

  @ManyToMany
  @JoinTable(
      name = "match_away_starters",
      joinColumns = @JoinColumn(name = MATCH_ID_COLUMN),
      inverseJoinColumns = @JoinColumn(name = "player_id"))
  private Set<Player> awayStarters = new HashSet<>();

  @ManyToOne
  @JoinColumn(name = "home_goalkeeper_id")
  private Player homeGoalkeeper;

  @ManyToOne
  @JoinColumn(name = "away_goalkeeper_id")
  private Player awayGoalkeeper;

  @Column(name = "home_goals")
  private Integer homeGoals;

  @Column(name = "away_goals")
  private Integer awayGoals;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private MatchStatus status = MatchStatus.SCHEDULED;

  @ManyToOne
  @JoinColumn(name = "championship_id")
  private Championship championship;

  public Match() {}

  public Match(LocalDateTime dateTime, String location, Team homeTeam, Team awayTeam) {
    this.dateTime = dateTime;
    this.location = location;
    this.homeTeam = homeTeam;
    this.awayTeam = awayTeam;
  }

  public Long getId() {
    return id;
  }

  public LocalDateTime getDateTime() {
    return dateTime;
  }

  public String getLocation() {
    return location;
  }

  public Team getHomeTeam() {
    return homeTeam;
  }

  public Team getAwayTeam() {
    return awayTeam;
  }

  public Set<Referee> getReferees() {
    return referees;
  }

  public Referee getMainReferee() {
    return mainReferee;
  }

  public Set<Player> getHomeStarters() {
    return homeStarters;
  }

  public Set<Player> getAwayStarters() {
    return awayStarters;
  }

  public Player getHomeGoalkeeper() {
    return homeGoalkeeper;
  }

  public Player getAwayGoalkeeper() {
    return awayGoalkeeper;
  }

  public Integer getHomeGoals() {
    return homeGoals;
  }

  public Integer getAwayGoals() {
    return awayGoals;
  }

  public MatchStatus getStatus() {
    return status;
  }

  public Championship getChampionship() {
    return championship;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setDateTime(LocalDateTime dateTime) {
    this.dateTime = dateTime;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public void setHomeTeam(Team homeTeam) {
    this.homeTeam = homeTeam;
  }

  public void setAwayTeam(Team awayTeam) {
    this.awayTeam = awayTeam;
  }

  public void setReferees(Set<Referee> referees) {
    this.referees.clear();
    if (referees != null) {
      this.referees.addAll(referees);
    }
  }

  public void setMainReferee(Referee mainReferee) {
    this.mainReferee = mainReferee;
  }

  public void setHomeStarters(Set<Player> homeStarters) {
    this.homeStarters.clear();
    if (homeStarters != null) {
      this.homeStarters.addAll(homeStarters);
    }
  }

  public void setAwayStarters(Set<Player> awayStarters) {
    this.awayStarters.clear();
    if (awayStarters != null) {
      this.awayStarters.addAll(awayStarters);
    }
  }

  public void setHomeGoalkeeper(Player homeGoalkeeper) {
    this.homeGoalkeeper = homeGoalkeeper;
  }

  public void setAwayGoalkeeper(Player awayGoalkeeper) {
    this.awayGoalkeeper = awayGoalkeeper;
  }

  public void setHomeGoals(Integer homeGoals) {
    this.homeGoals = homeGoals;
  }

  public void setAwayGoals(Integer awayGoals) {
    this.awayGoals = awayGoals;
  }

  public void setStatus(MatchStatus status) {
    this.status = status;
  }

  public void setChampionship(Championship championship) {
    this.championship = championship;
  }

  public boolean isFriendly() {
    return championship == null;
  }

  public boolean hasResult() {
    return homeGoals != null && awayGoals != null;
  }

  public Team getWinningTeam() {
    if (!hasResult()) {
      return null;
    }
    if (homeGoals > awayGoals) {
      return homeTeam;
    } else if (awayGoals > homeGoals) {
      return awayTeam;
    }
    return null;
  }

  public void addReferee(Referee referee) {
    this.referees.add(referee);
    if (this.mainReferee == null) {
      this.mainReferee = referee;
    }
  }

  public void recordResult(int homeGoals, int awayGoals) {
    this.homeGoals = homeGoals;
    this.awayGoals = awayGoals;
    this.status = MatchStatus.FINISHED;
  }

  public boolean canChangeTeams() {
    return status.allowsTeamChanges();
  }

  public boolean canRecordResult() {
    return status.allowsResultRecording();
  }
}
