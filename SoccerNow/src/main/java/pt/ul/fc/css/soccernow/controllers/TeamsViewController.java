package pt.ul.fc.css.soccernow.controllers;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.services.PlayerService;
import pt.ul.fc.css.soccernow.services.TeamService;

@Controller
public class TeamsViewController {

  private final TeamService teamService;
  private final PlayerService playerService;

  public TeamsViewController(TeamService teamService, PlayerService playerService) {
    this.teamService = teamService;
    this.playerService = playerService;
  }

  @GetMapping("/teams")
  public String listTeams(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) Integer playerCount,
      @RequestParam(required = false) String achievements,
      @RequestParam(required = false) String missingPosition,
      @RequestParam(defaultValue = "name") String sort,
      @RequestParam(defaultValue = "asc") String dir,
      Model model) {

    List<TeamDTO> teams = teamService.getAllTeams();
    teams = filterByName(teams, name);
    teams = filterByPlayerCount(teams, playerCount);
    teams = filterByAchievements(teams, achievements);
    teams = filterByMissingPosition(teams, missingPosition);
    teams = sortTeams(teams, sort, dir);

    model.addAttribute("teams", teams);
    model.addAttribute("freeAgentPlayers", playerService.getFreeAgentPlayers());
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "teams";
  }

  private List<TeamDTO> filterByName(List<TeamDTO> teams, String name) {
    if (name == null || name.isBlank()) {
      return teams;
    }
    String query = name.toLowerCase(Locale.ROOT);
    return teams.stream()
        .filter(t -> t.getName() != null && t.getName().toLowerCase(Locale.ROOT).startsWith(query))
        .toList();
  }

  private List<TeamDTO> filterByPlayerCount(List<TeamDTO> teams, Integer playerCount) {
    if (playerCount == null) {
      return teams;
    }
    return teams.stream()
        .filter(t -> t.getPlayers() != null && t.getPlayers().size() == playerCount)
        .toList();
  }

  private List<TeamDTO> filterByAchievements(List<TeamDTO> teams, String achievements) {
    if (achievements == null || achievements.isBlank()) {
      return teams;
    }
    String query = achievements.toLowerCase(Locale.ROOT);
    return teams.stream()
        .filter(
            t ->
                t.getAchievements() != null
                    && t.getAchievements().toLowerCase(Locale.ROOT).contains(query))
        .toList();
  }

  private List<TeamDTO> filterByMissingPosition(List<TeamDTO> teams, String missingPosition) {
    if (missingPosition == null || missingPosition.isBlank()) {
      return teams;
    }
    return teams.stream()
        .filter(
            t ->
                t.getPlayers() == null
                    || t.getPlayers().stream()
                        .noneMatch(
                            p ->
                                p.getPosition() != null
                                    && p.getPosition().equalsIgnoreCase(missingPosition)))
        .toList();
  }

  private List<TeamDTO> sortTeams(List<TeamDTO> teams, String sort, String dir) {
    Comparator<TeamDTO> comparator =
        switch (sort) {
          case "city" -> Comparator.comparing(
              t -> t.getCity() == null ? "" : t.getCity(), String.CASE_INSENSITIVE_ORDER);
          case "players" -> Comparator.comparingInt(
              t -> t.getPlayers() != null ? t.getPlayers().size() : 0);
          default -> Comparator.comparing(
              t -> t.getName() == null ? "" : t.getName(), String.CASE_INSENSITIVE_ORDER);
        };
    if ("desc".equalsIgnoreCase(dir)) {
      comparator = comparator.reversed();
    }
    return teams.stream().sorted(comparator).toList();
  }
}
