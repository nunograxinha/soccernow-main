package pt.ul.fc.css.soccernow.controllers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.services.PlayerService;
import pt.ul.fc.css.soccernow.services.TeamService;

@Controller
public class PlayersViewController {

  private final PlayerService playerService;
  private final TeamService teamService;

  public PlayersViewController(PlayerService playerService, TeamService teamService) {
    this.playerService = playerService;
    this.teamService = teamService;
  }

  @GetMapping("/players")
  public String listPlayers(
      @RequestParam(required = false) String name,
      @RequestParam(name = "position", required = false) List<String> positions,
      @RequestParam(defaultValue = "false") boolean myTeam,
      @RequestParam(defaultValue = "name") String sort,
      @RequestParam(defaultValue = "asc") String dir,
      Model model) {

    List<PlayerDTO> players = playerService.getAllPlayers();
    List<TeamDTO> teams = teamService.getAllTeams();

    Map<Long, List<String>> teamsByPlayer = new HashMap<>();
    Map<Long, Long> playerTeamIds = new HashMap<>();
    Map<Long, Set<Long>> allPlayerTeamIds = new HashMap<>();
    for (TeamDTO team : teams) {
      if (team.getPlayers() != null) {
        for (PlayerDTO p : team.getPlayers()) {
          teamsByPlayer.computeIfAbsent(p.getId(), k -> new ArrayList<>()).add(team.getName());
          playerTeamIds.putIfAbsent(p.getId(), team.getId());
          allPlayerTeamIds
              .computeIfAbsent(p.getId(), k -> new java.util.HashSet<>())
              .add(team.getId());
        }
      }
    }
    Map<Long, String> playerTeams = new HashMap<>();
    teamsByPlayer.forEach((playerId, names) -> playerTeams.put(playerId, String.join(", ", names)));

    if (myTeam) {
      Object rawMyTeamIds = model.getAttribute("myTeamIds");
      if (rawMyTeamIds instanceof Set<?> idSet && !idSet.isEmpty()) {
        players =
            players.stream()
                .filter(
                    p ->
                        allPlayerTeamIds
                            .getOrDefault(p.getId(), Set.of())
                            .stream()
                            .anyMatch(idSet::contains))
                .toList();
      }
    }

    if (name != null && !name.isBlank()) {
      players =
          players.stream()
              .filter(p -> p.getUsername() != null && p.getUsername().toLowerCase().contains(name.toLowerCase()))
              .toList();
    }

    List<String> selectedPositions =
        positions == null
            ? List.of()
            : positions.stream()
                .filter(position -> position != null && !position.isBlank())
                .map(String::trim)
                .toList();
    if (!selectedPositions.isEmpty()) {
      List<String> normalizedPositions =
          selectedPositions.stream().map(position -> position.toLowerCase(Locale.ROOT)).toList();
      players =
          players.stream()
              .filter(
                  player ->
                      player.getPosition() != null
                          && normalizedPositions.contains(
                              player.getPosition().toLowerCase(Locale.ROOT)))
              .toList();
    }

    Comparator<PlayerDTO> comparator =
        switch (sort) {
          case "jersey" -> Comparator.comparing(
              PlayerDTO::getJerseyNumber, Comparator.nullsLast(Comparator.naturalOrder()));
          case "position" -> Comparator.comparing(
              p -> p.getPosition() == null ? "" : p.getPosition(), String.CASE_INSENSITIVE_ORDER);
          case "email" -> Comparator.comparing(
              p -> p.getEmail() == null ? "" : p.getEmail(), String.CASE_INSENSITIVE_ORDER);
          case "team" -> Comparator.comparing(
              p -> playerTeams.getOrDefault(p.getId(), "zzz"), String.CASE_INSENSITIVE_ORDER);
          default -> Comparator.comparing(
              p -> p.getUsername() == null ? "" : p.getUsername(), String.CASE_INSENSITIVE_ORDER);
        };
    if ("desc".equalsIgnoreCase(dir)) {
      comparator = comparator.reversed();
    }
    players = players.stream().sorted(comparator).toList();

    model.addAttribute("players", players);
    model.addAttribute("teams", teams);
    model.addAttribute("playerTeams", playerTeams);
    model.addAttribute("playerTeamIds", playerTeamIds);
    model.addAttribute("selectedPositions", selectedPositions);
    model.addAttribute("myTeam", myTeam);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "players";
  }
}
