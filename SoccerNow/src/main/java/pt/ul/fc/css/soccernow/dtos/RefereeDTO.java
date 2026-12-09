package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RefereeDTO {
  private Long id;

  @NotBlank(message = "Username is required")
  private String username;

  @Email(message = "Email must be valid")
  private String email;

  private String password;

  private boolean certified;

  public RefereeDTO() {}

  public RefereeDTO(Long id, String username, String email, String password, boolean certified) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.password = password;
    this.certified = certified;
  }

  public Long getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public boolean isCertified() {
    return certified;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setCertified(boolean certified) {
    this.certified = certified;
  }
}
