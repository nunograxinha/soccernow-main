package pt.ul.fc.css.soccernow.controllers;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pt.ul.fc.css.soccernow.dtos.ChampionshipDTO;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.models.Championship;
import pt.ul.fc.css.soccernow.services.ChampionshipService;
import pt.ul.fc.css.soccernow.services.MatchService;
import pt.ul.fc.css.soccernow.services.TeamService;

@Controller
public class ChampionshipsViewController {

  private final ChampionshipService championshipService;
  private final TeamService teamService;
  private final MatchService matchService;

  public ChampionshipsViewController(
      ChampionshipService championshipService, TeamService teamService, MatchService matchService) {
    this.championshipService = championshipService;
    this.teamService = teamService;
    this.matchService = matchService;
  }

  @GetMapping("/championships")
  public String listChampionships(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) Long teamId,
      @RequestParam(required = false) Integer completedMatches,
      @RequestParam(required = false) Integer upcomingMatches,
      @RequestParam(defaultValue = "name") String sort,
      @RequestParam(defaultValue = "asc") String dir,
      Model model) {

    List<Championship> championships = championshipService.getAllChampionships();
    List<MatchDTO> matches = matchService.getAllMatches();

    if (name != null && !name.isBlank()) {
      championships =
          championships.stream()
              .filter(c -> c.getName() != null && c.getName().toLowerCase().contains(name.toLowerCase()))
              .toList();
    }
    if (teamId != null) {
      championships =
          championships.stream()
              .filter(
                  c ->
                      matches.stream()
                          .anyMatch(
                              m ->
                                  m.getChampionshipId() != null
                                      && m.getChampionshipId().equals(c.getId())
                                      && (teamId.equals(m.getHomeTeamId())
                                          || teamId.equals(m.getAwayTeamId()))))
              .toList();
    }

    List<ChampionshipDTO> list =
        championships.stream()
            .map(
                c -> {
                  List<MatchDTO> champMatches =
                      matches.stream()
                          .filter(
                              m ->
                                  m.getChampionshipId() != null
                                      && m.getChampionshipId().equals(c.getId()))
                          .toList();

                  long completed =
                      champMatches.stream().filter(m -> "FINISHED".equals(m.getStatus())).count();
                  long upcoming =
                      champMatches.stream().filter(m -> !"FINISHED".equals(m.getStatus())).count();

                  if (completedMatches != null && completed != completedMatches) return null;
                  if (upcomingMatches != null && upcoming != upcomingMatches) return null;

                  return new ChampionshipDTO(
                      c.getId(),
                      c.getName(),
                      c.getStartDate(),
                      c.getEndDate(),
                      c.getFormat(),
                      (int) completed,
                      (int) upcoming);
                })
            .filter(Objects::nonNull)
            .toList();

    Comparator<ChampionshipDTO> comparator =
        switch (sort) {
          case "startDate" -> Comparator.comparing(
              ChampionshipDTO::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()));
          case "format" -> Comparator.comparing(
              c -> c.getFormat() == null ? "" : c.getFormat(), String.CASE_INSENSITIVE_ORDER);
          case "completed" -> Comparator.comparing(
              ChampionshipDTO::getCompletedMatchesCount, Comparator.nullsLast(Comparator.naturalOrder()));
          case "upcoming" -> Comparator.comparing(
              ChampionshipDTO::getUpcomingMatchesCount, Comparator.nullsLast(Comparator.naturalOrder()));
          default -> Comparator.comparing(
              c -> c.getName() == null ? "" : c.getName(), String.CASE_INSENSITIVE_ORDER);
        };
    if ("desc".equalsIgnoreCase(dir)) {
      comparator = comparator.reversed();
    }
    list = list.stream().sorted(comparator).toList();

    List<TeamDTO> teams = teamService.getAllTeams();
    Map<Long, String> teamNames =
        teams.stream().collect(Collectors.toMap(TeamDTO::getId, TeamDTO::getName));

    Map<Long, List<StandingRow>> leagueStandings = new LinkedHashMap<>();
    for (ChampionshipDTO champ : list) {
      if ("LEAGUE".equalsIgnoreCase(champ.getFormat())) {
        List<StandingRow> table = computeStandings(champ.getId(), matches, teamNames);
        if (!table.isEmpty()) {
          leagueStandings.put(champ.getId(), table);
        }
      }
    }

    model.addAttribute("championships", list);
    model.addAttribute("teams", teams);
    model.addAttribute("leagueStandings", leagueStandings);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "championships";
  }

  private List<StandingRow> computeStandings(
      Long championshipId, List<MatchDTO> allMatches, Map<Long, String> teamNames) {
    Map<Long, StandingAccumulator> table = new HashMap<>();

    for (MatchDTO m : allMatches) {
      if (!championshipId.equals(m.getChampionshipId())) {
        continue;
      }
      StandingAccumulator home =
          table.computeIfAbsent(
              m.getHomeTeamId(),
              id -> new StandingAccumulator(id, teamNames.getOrDefault(id, "Team #" + id)));
      StandingAccumulator away =
          table.computeIfAbsent(
              m.getAwayTeamId(),
              id -> new StandingAccumulator(id, teamNames.getOrDefault(id, "Team #" + id)));

      if ("FINISHED".equals(m.getStatus())
          && m.getHomeGoals() != null
          && m.getAwayGoals() != null) {
        home.recordMatch(m.getHomeGoals(), m.getAwayGoals());
        away.recordMatch(m.getAwayGoals(), m.getHomeGoals());
      }
    }

    return table.values().stream()
        .map(StandingAccumulator::toRow)
        .sorted(
            Comparator.comparingInt(StandingRow::points)
                .reversed()
                .thenComparing(Comparator.comparingInt(StandingRow::goalDifference).reversed())
                .thenComparing(Comparator.comparingInt(StandingRow::goalsFor).reversed())
                .thenComparing(StandingRow::teamName, String.CASE_INSENSITIVE_ORDER))
        .toList();
  }

  public record StandingRow(
      Long teamId,
      String teamName,
      int played,
      int won,
      int drawn,
      int lost,
      int goalsFor,
      int goalsAgainst,
      int goalDifference,
      int points) {}

  private static final class StandingAccumulator {
    private final Long teamId;
    private final String teamName;
    private int played;
    private int won;
    private int drawn;
    private int lost;
    private int goalsFor;
    private int goalsAgainst;

    StandingAccumulator(Long teamId, String teamName) {
      this.teamId = teamId;
      this.teamName = teamName;
    }

    void recordMatch(int gf, int ga) {
      played++;
      goalsFor += gf;
      goalsAgainst += ga;
      if (gf > ga) {
        won++;
      } else if (gf == ga) {
        drawn++;
      } else {
        lost++;
      }
    }

    StandingRow toRow() {
      return new StandingRow(
          teamId,
          teamName,
          played,
          won,
          drawn,
          lost,
          goalsFor,
          goalsAgainst,
          goalsFor - goalsAgainst,
          won * 3 + drawn);
    }
  }
}
