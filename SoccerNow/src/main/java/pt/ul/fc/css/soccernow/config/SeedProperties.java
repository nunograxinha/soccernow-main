package pt.ul.fc.css.soccernow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "soccernow.seed")
public class SeedProperties {

  /** Initial password for the seeded demo administrator account. */
  private String adminPassword;

  /** Initial password for seeded demo player accounts. */
  private String playerPassword;

  /** Initial password for seeded demo referee accounts. */
  private String refereePassword;

  public String getAdminPassword() {
    return adminPassword;
  }

  public void setAdminPassword(String adminPassword) {
    this.adminPassword = adminPassword;
  }

  public String getPlayerPassword() {
    return playerPassword;
  }

  public void setPlayerPassword(String playerPassword) {
    this.playerPassword = playerPassword;
  }

  public String getRefereePassword() {
    return refereePassword;
  }

  public void setRefereePassword(String refereePassword) {
    this.refereePassword = refereePassword;
  }
}
