package pt.ul.fc.css.soccernow.javafx.model;

public class Referee {
  private final long id;
  private final String username;
  private final String email;
  private final boolean certified;

  public Referee(long id, String username, String email, boolean certified) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.certified = certified;
  }

  public long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public boolean isCertified() {
    return certified;
  }

  @Override
  public String toString() {
    return username + (certified ? " (Certified)" : "");
  }
}
