package pt.ul.fc.css.soccernow.models;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("Admin")
public class Admin extends User {

  public Admin() {}

  public Admin(String username, String email, String password) {
    super(username, email, password);
  }
}
