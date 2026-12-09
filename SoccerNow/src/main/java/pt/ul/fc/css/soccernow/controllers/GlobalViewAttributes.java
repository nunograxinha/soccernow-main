package pt.ul.fc.css.soccernow.controllers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.models.User;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@ControllerAdvice(
    assignableTypes = {
      MenuController.class,
      PlayersViewController.class,
      TeamsViewController.class,
      MatchesViewController.class,
      ChampionshipsViewController.class,
      RefereesViewController.class
    })
public class GlobalViewAttributes {

  private final UserRepository userRepository;
  private final TeamRepository teamRepository;

  public GlobalViewAttributes(UserRepository userRepository, TeamRepository teamRepository) {
    this.userRepository = userRepository;
    this.teamRepository = teamRepository;
  }

  @ModelAttribute
  public void populateRoleAttributes(Authentication authentication, Model model) {
    boolean isAdmin = hasRole(authentication, "ROLE_ADMIN");
    boolean isReferee = hasRole(authentication, "ROLE_REFEREE");
    boolean isPlayer = hasRole(authentication, "ROLE_PLAYER");

    String currentUsername = authentication != null ? authentication.getName() : "Guest";
    String currentRole =
        authentication != null
            ? authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .findFirst()
                .orElse("USER")
            : "GUEST";

    Set<Long> myTeamIds = Set.of();
    List<String> myTeamNames = List.of();
    Long currentPlayerId = null;

    if (isPlayer && authentication != null) {
      User user = userRepository.findByUsernameIgnoreCase(authentication.getName()).orElse(null);
      if (user instanceof Player player) {
        currentPlayerId = player.getId();
        List<Team> playerTeams = teamRepository.findTeamsByPlayerId(player.getId());
        myTeamIds = playerTeams.stream().map(Team::getId).collect(Collectors.toSet());
        myTeamNames = playerTeams.stream().map(Team::getName).toList();
      }
    }

    model.addAttribute("isAdmin", isAdmin);
    model.addAttribute("isReferee", isReferee);
    model.addAttribute("isPlayer", isPlayer);
    model.addAttribute("canManageMatches", isAdmin || isReferee);
    model.addAttribute("currentUsername", currentUsername);
    model.addAttribute("currentRole", currentRole);
    model.addAttribute("currentPlayerId", currentPlayerId);
    model.addAttribute("myTeamIds", myTeamIds);
    model.addAttribute("myTeamNames", myTeamNames);
  }

  private boolean hasRole(Authentication authentication, String role) {
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .anyMatch(a -> role.equals(a.getAuthority()));
  }
}
