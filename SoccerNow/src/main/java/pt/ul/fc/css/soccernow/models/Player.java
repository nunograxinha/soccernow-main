package pt.ul.fc.css.soccernow.models;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Player")
public class Player extends User {

  @Column private String position;

  @Column(name = "jersey_number")
  private Integer jerseyNumber;

  public Player() {}

  public Player(
      String username, String email, String password, String position, Integer jerseyNumber) {
    super(username, email, password);
    this.position = position;
    this.jerseyNumber = jerseyNumber;
  }

  public String getPosition() {
    return position;
  }

  public Integer getJerseyNumber() {
    return jerseyNumber;
  }

  public void setPosition(String position) {
    this.position = position;
  }

  public void setJerseyNumber(Integer jerseyNumber) {
    this.jerseyNumber = jerseyNumber;
  }
}
