package pt.ul.fc.css.soccernow.controllers;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.StatisticsDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.services.ChampionshipService;
import pt.ul.fc.css.soccernow.services.MatchService;
import pt.ul.fc.css.soccernow.services.PlayerService;
import pt.ul.fc.css.soccernow.services.RefereeService;
import pt.ul.fc.css.soccernow.services.StatisticsService;
import pt.ul.fc.css.soccernow.services.TeamService;

@Controller
public class MenuController {

  private final PlayerService playerService;
  private final RefereeService refereeService;
  private final TeamService teamService;
  private final MatchService matchService;
  private final ChampionshipService championshipService;
  private final StatisticsService statisticsService;

  public MenuController(
      PlayerService playerService,
      RefereeService refereeService,
      TeamService teamService,
      MatchService matchService,
      ChampionshipService championshipService,
      StatisticsService statisticsService) {
    this.playerService = playerService;
    this.refereeService = refereeService;
    this.teamService = teamService;
    this.matchService = matchService;
    this.championshipService = championshipService;
    this.statisticsService = statisticsService;
  }

  @GetMapping("/menu")
  public String menu(Authentication authentication, Model model) {
    String username = authentication != null ? authentication.getName() : "Guest";
    String role =
        authentication != null
            ? authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .findFirst()
                .orElse("USER")
            : "GUEST";

    List<TeamDTO> teams = teamService.getAllTeams();
    List<MatchDTO> allMatches = matchService.getAllMatches();
    Map<Long, String> teamNames =
        teams.stream().collect(Collectors.toMap(TeamDTO::getId, TeamDTO::getName));

    List<MatchDTO> recentFinished =
        allMatches.stream()
            .filter(m -> "FINISHED".equals(m.getStatus()))
            .sorted(Comparator.comparing(MatchDTO::getDateTime).reversed())
            .limit(4)
            .toList();

    List<MatchDTO> upcomingMatches =
        allMatches.stream()
            .filter(m -> "SCHEDULED".equals(m.getStatus()) || "IN_PROGRESS".equals(m.getStatus()) || "POSTPONED".equals(m.getStatus()))
            .sorted(Comparator.comparing(MatchDTO::getDateTime))
            .limit(4)
            .toList();

    // Compute top scorers from statistics
    Map<String, Integer> goalsByPlayer =
        statisticsService.getAllStatistics().stream()
            .filter(s -> s.getPlayerName() != null && s.getGoals() != null && s.getGoals() > 0)
            .collect(
                Collectors.groupingBy(
                    StatisticsDTO::getPlayerName,
                    Collectors.summingInt(StatisticsDTO::getGoals)));

    List<Map.Entry<String, Integer>> topScorers =
        goalsByPlayer.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(5)
            .toList();

    model.addAttribute("user", username);
    model.addAttribute("role", role);
    model.addAttribute("totalPlayers", playerService.getAllPlayers().size());
    model.addAttribute("totalReferees", refereeService.getAllReferees().size());
    model.addAttribute("totalTeams", teams.size());
    model.addAttribute("totalMatches", allMatches.size());
    model.addAttribute("totalChampionships", championshipService.getAllChampionships().size());
    model.addAttribute("recentFinished", recentFinished);
    model.addAttribute("upcomingMatches", upcomingMatches);
    model.addAttribute("teamNames", teamNames);
    model.addAttribute("topScorers", topScorers);

    Object rawMyTeamIds = model.getAttribute("myTeamIds");
    if (rawMyTeamIds instanceof Set<?> idSet && !idSet.isEmpty()) {
      List<TeamDTO> myTeams =
          teams.stream().filter(t -> idSet.contains(t.getId())).toList();
      List<MatchDTO> myUpcomingMatches =
          allMatches.stream()
              .filter(
                  m ->
                      (idSet.contains(m.getHomeTeamId()) || idSet.contains(m.getAwayTeamId()))
                          && ("SCHEDULED".equals(m.getStatus())
                              || "IN_PROGRESS".equals(m.getStatus())
                              || "POSTPONED".equals(m.getStatus())))
              .sorted(Comparator.comparing(MatchDTO::getDateTime))
              .limit(3)
              .toList();
      model.addAttribute("myTeams", myTeams);
      model.addAttribute("myUpcomingMatches", myUpcomingMatches);
    } else {
      model.addAttribute("myTeams", List.of());
      model.addAttribute("myUpcomingMatches", List.of());
    }

    return "menu";
  }
}
