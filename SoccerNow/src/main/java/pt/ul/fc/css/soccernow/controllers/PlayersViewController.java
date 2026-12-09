package pt.ul.fc.css.soccernow.controllers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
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
    TeamLookup teamLookup = buildTeamLookup(teams);
    List<String> selectedPositions = normalizePositions(positions);

    players = filterByMyTeam(players, myTeam, model, teamLookup.allPlayerTeamIds());
    players = filterByName(players, name);
    players = filterByPositions(players, selectedPositions);
    players = sortPlayers(players, sort, dir, teamLookup.playerTeams());

    model.addAttribute("players", players);
    model.addAttribute("teams", teams);
    model.addAttribute("playerTeams", teamLookup.playerTeams());
    model.addAttribute("playerTeamIds", teamLookup.playerTeamIds());
    model.addAttribute("selectedPositions", selectedPositions);
    model.addAttribute("myTeam", myTeam);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "players";
  }

  private TeamLookup buildTeamLookup(List<TeamDTO> teams) {
    Map<Long, List<String>> teamsByPlayer = new HashMap<>();
    Map<Long, Long> playerTeamIds = new HashMap<>();
    Map<Long, Set<Long>> allPlayerTeamIds = new HashMap<>();
    for (TeamDTO team : teams) {
      if (team.getPlayers() == null) {
        continue;
      }
      for (PlayerDTO p : team.getPlayers()) {
        teamsByPlayer.computeIfAbsent(p.getId(), k -> new ArrayList<>()).add(team.getName());
        playerTeamIds.putIfAbsent(p.getId(), team.getId());
        allPlayerTeamIds.computeIfAbsent(p.getId(), k -> new HashSet<>()).add(team.getId());
      }
    }
    Map<Long, String> playerTeams = new HashMap<>();
    teamsByPlayer.forEach((playerId, names) -> playerTeams.put(playerId, String.join(", ", names)));
    return new TeamLookup(playerTeams, playerTeamIds, allPlayerTeamIds);
  }

  private List<PlayerDTO> filterByMyTeam(
      List<PlayerDTO> players,
      boolean myTeam,
      Model model,
      Map<Long, Set<Long>> allPlayerTeamIds) {
    if (!myTeam) {
      return players;
    }
    Object rawMyTeamIds = model.getAttribute("myTeamIds");
    if (rawMyTeamIds instanceof Set<?> idSet && !idSet.isEmpty()) {
      return players.stream()
          .filter(
              p ->
                  allPlayerTeamIds.getOrDefault(p.getId(), Set.of()).stream()
                      .anyMatch(idSet::contains))
          .toList();
    }
    return players;
  }

  private List<PlayerDTO> filterByName(List<PlayerDTO> players, String name) {
    if (name == null || name.isBlank()) {
      return players;
    }
    String query = name.toLowerCase(Locale.ROOT);
    return players.stream()
        .filter(p -> p.getUsername() != null && p.getUsername().toLowerCase(Locale.ROOT).contains(query))
        .toList();
  }

  private List<String> normalizePositions(List<String> positions) {
    if (positions == null) {
      return List.of();
    }
    return positions.stream()
        .filter(position -> position != null && !position.isBlank())
        .map(String::trim)
        .toList();
  }

  private List<PlayerDTO> filterByPositions(
      List<PlayerDTO> players, List<String> selectedPositions) {
    if (selectedPositions.isEmpty()) {
      return players;
    }
    List<String> normalizedPositions =
        selectedPositions.stream().map(position -> position.toLowerCase(Locale.ROOT)).toList();
    return players.stream()
        .filter(
            player ->
                player.getPosition() != null
                    && normalizedPositions.contains(player.getPosition().toLowerCase(Locale.ROOT)))
        .toList();
  }

  private List<PlayerDTO> sortPlayers(
      List<PlayerDTO> players, String sort, String dir, Map<Long, String> playerTeams) {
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
    return players.stream().sorted(comparator).toList();
  }

  private record TeamLookup(
      Map<Long, String> playerTeams,
      Map<Long, Long> playerTeamIds,
      Map<Long, Set<Long>> allPlayerTeamIds) {}
}
