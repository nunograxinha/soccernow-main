package pt.ul.fc.css.soccernow.models;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Referee")
public class Referee extends User {

  @Column(name = "certified")
  private boolean certified;

  public Referee() {}

  public Referee(String username, String email, String password, boolean certified) {
    super(username, email, password);
    this.certified = certified;
  }

  public boolean isCertified() {
    return certified;
  }

  public void setCertified(boolean certified) {
    this.certified = certified;
  }

  @Override
  public String toString() {
    return "Referee{"
        + "id="
        + getId()
        + ", username='"
        + getUsername()
        + '\''
        + ", email='"
        + getEmail()
        + '\''
        + ", certified="
        + certified
        + '}';
  }
}
