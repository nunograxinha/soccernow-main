package pt.ul.fc.css.soccernow.javafx.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;

public class Player {
  private final SimpleLongProperty id;
  private final SimpleStringProperty username;
  private final SimpleStringProperty email;
  private final SimpleStringProperty position;
  private final SimpleIntegerProperty jerseyNumber;

  public Player(long id, String username, String email, String position, int jerseyNumber) {
    this.id = new SimpleLongProperty(id);
    this.username = new SimpleStringProperty(username);
    this.email = new SimpleStringProperty(email);
    this.position = new SimpleStringProperty(position);
    this.jerseyNumber = new SimpleIntegerProperty(jerseyNumber);
  }

  public long getId() {
    return id.get();
  }

  public String getUsername() {
    return username.get();
  }

  public String getEmail() {
    return email.get();
  }

  public String getPosition() {
    return position.get();
  }

  public int getJerseyNumber() {
    return jerseyNumber.get();
  }

  public SimpleLongProperty idProperty() {
    return id;
  }

  public SimpleStringProperty usernameProperty() {
    return username;
  }

  public SimpleStringProperty emailProperty() {
    return email;
  }

  public SimpleStringProperty positionProperty() {
    return position;
  }

  public SimpleIntegerProperty jerseyNumberProperty() {
    return jerseyNumber;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Player player = (Player) o;
    return getId() == player.getId();
  }

  @Override
  public int hashCode() {
    return Long.hashCode(getId());
  }

  @Override
  public String toString() {
    return username.get();
  }
}
