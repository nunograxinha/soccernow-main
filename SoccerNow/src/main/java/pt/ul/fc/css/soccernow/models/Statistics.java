package pt.ul.fc.css.soccernow.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "statistics")
public class Statistics {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column private Integer goals;

  @Column(name = "yellow_cards")
  private Integer yellowCards;

  @Column(name = "red_cards")
  private Integer redCards;

  @ManyToOne
  @JoinColumn(name = "player_id", nullable = false)
  private Player player;

  @ManyToOne
  @JoinColumn(name = "match_id", nullable = false)
  private Match match;

  public Statistics() {}

  public Statistics(Integer goals, Integer yellowCards, Integer redCards) {
    this.goals = goals;
    this.yellowCards = yellowCards;
    this.redCards = redCards;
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

  public Player getPlayer() {
    return player;
  }

  public Match getMatch() {
    return match;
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

  public void setPlayer(Player player) {
    this.player = player;
  }

  public void setMatch(Match match) {
    this.match = match;
  }

  @Override
  public String toString() {
    return "Statistics{"
        + "id="
        + id
        + ", goals="
        + goals
        + ", yellowCards="
        + yellowCards
        + ", redCards="
        + redCards
        + ", player="
        + (player != null ? player.getUsername() : "null")
        + ", match="
        + (match != null ? match.getId() : "null")
        + '}';
  }
}
