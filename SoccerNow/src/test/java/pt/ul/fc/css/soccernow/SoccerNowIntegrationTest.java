package pt.ul.fc.css.soccernow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import pt.ul.fc.css.soccernow.controllers.MatchController;
import pt.ul.fc.css.soccernow.controllers.PlayerController;
import pt.ul.fc.css.soccernow.controllers.TeamController;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.exception.GlobalExceptionHandler;
import pt.ul.fc.css.soccernow.models.User;
import pt.ul.fc.css.soccernow.repositories.UserRepository;
import pt.ul.fc.css.soccernow.security.CustomUserDetailsService;

@SpringBootTest
class SoccerNowIntegrationTest {

  @Autowired private PlayerController playerController;
  @Autowired private TeamController teamController;
  @Autowired private MatchController matchController;
  @Autowired private GlobalExceptionHandler exceptionHandler;
  @Autowired private CustomUserDetailsService userDetailsService;
  @Autowired private UserRepository userRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  @Test
  void contextLoadsAndSeedsInitialData() {
    List<PlayerDTO> players = playerController.getAllPlayers().getBody();
    List<TeamDTO> teams = teamController.getAllTeams().getBody();
    List<MatchDTO> matches = matchController.getAllMatches().getBody();

    assertNotNull(players);
    assertFalse(players.isEmpty(), "Seeded players should be present");
    assertNull(players.get(0).getPassword(), "Player passwords must not be exposed");

    assertNotNull(teams);
    assertEquals(3, teams.size());

    assertNotNull(matches);
    assertEquals(3, matches.size());
  }

  @Test
  void seededUsersHaveBcryptHashedPasswordsAndProperRoles() {
    User admin = userRepository.findByUsernameIgnoreCase("admin").orElseThrow();
    assertNotEquals("admin123", admin.getPassword());
    assertTrue(passwordEncoder.matches("admin123", admin.getPassword()));

    UserDetails adminDetails = userDetailsService.loadUserByUsername("admin");
    assertTrue(
        adminDetails.getAuthorities().stream()
            .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));

    UserDetails playerDetails = userDetailsService.loadUserByUsername("joao.silva@soccernow.io");
    assertEquals("João Silva", playerDetails.getUsername());
    assertTrue(
        playerDetails.getAuthorities().stream()
            .anyMatch(a -> "ROLE_PLAYER".equals(a.getAuthority())));

    UserDetails refereeDetails = userDetailsService.loadUserByUsername("mark.ref@soccernow.io");
    assertTrue(
        refereeDetails.getAuthorities().stream()
            .anyMatch(a -> "ROLE_REFEREE".equals(a.getAuthority())));
  }

  @Test
  void globalExceptionHandlerProducesRfc7807ProblemDetail() {
    ProblemDetail problem =
        exceptionHandler.handleBadRequest(new IllegalArgumentException("Invalid team selection"));

    assertEquals(HttpStatus.BAD_REQUEST.value(), problem.getStatus());
    assertEquals("Validation Error", problem.getTitle());
    assertEquals("Invalid team selection", problem.getDetail());
  }
}
