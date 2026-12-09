package pt.ul.fc.css.soccernow.controllers;

import java.util.Comparator;
import java.util.List;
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

    if (name != null && !name.isBlank()) {
      teams =
          teams.stream()
              .filter(t -> t.getName() != null && t.getName().toLowerCase().startsWith(name.toLowerCase()))
              .toList();
    }
    if (playerCount != null) {
      teams =
          teams.stream()
              .filter(t -> t.getPlayers() != null && t.getPlayers().size() == playerCount)
              .toList();
    }
    if (achievements != null && !achievements.isBlank()) {
      teams =
          teams.stream()
              .filter(
                  t ->
                      t.getAchievements() != null
                          && t.getAchievements().toLowerCase().contains(achievements.toLowerCase()))
              .toList();
    }
    if (missingPosition != null && !missingPosition.isBlank()) {
      teams =
          teams.stream()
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
    teams = teams.stream().sorted(comparator).toList();

    model.addAttribute("teams", teams);
    model.addAttribute("freeAgentPlayers", playerService.getFreeAgentPlayers());
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "teams";
  }
}
