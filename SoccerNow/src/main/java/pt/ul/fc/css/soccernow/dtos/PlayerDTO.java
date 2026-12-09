package pt.ul.fc.css.soccernow.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PlayerDTO {
  private Long id;

  @NotBlank(message = "Username is required")
  private String username;

  @Email(message = "Email must be valid")
  private String email;

  private String position;

  @Min(value = 1, message = "Jersey number must be at least 1")
  private Integer jerseyNumber;

  private String password;
  private Long teamId;
  private boolean updateTeam;

  public PlayerDTO() {}

  public PlayerDTO(
      Long id,
      String username,
      String email,
      String password,
      String position,
      Integer jerseyNumber) {
    this.id = id;
    this.username = username;
    this.email = email;
    this.password = password;
    this.position = position;
    this.jerseyNumber = jerseyNumber;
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

  public String getPosition() {
    return position;
  }

  public Integer getJerseyNumber() {
    return jerseyNumber;
  }

  public String getPassword() {
    return password;
  }

  public Long getTeamId() {
    return teamId;
  }

  public boolean isUpdateTeam() {
    return updateTeam;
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

  public void setPosition(String position) {
    this.position = position;
  }

  public void setJerseyNumber(Integer jerseyNumber) {
    this.jerseyNumber = jerseyNumber;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setTeamId(Long teamId) {
    this.teamId = teamId;
  }

  public void setUpdateTeam(boolean updateTeam) {
    this.updateTeam = updateTeam;
  }
}
