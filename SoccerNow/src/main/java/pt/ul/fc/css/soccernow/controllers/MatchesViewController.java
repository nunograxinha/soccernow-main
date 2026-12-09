package pt.ul.fc.css.soccernow.controllers;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.services.ChampionshipService;
import pt.ul.fc.css.soccernow.services.MatchService;
import pt.ul.fc.css.soccernow.services.RefereeService;
import pt.ul.fc.css.soccernow.services.TeamService;

@Controller
public class MatchesViewController {

  private static final DateTimeFormatter FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final MatchService matchService;
  private final TeamService teamService;
  private final RefereeService refereeService;
  private final ChampionshipService championshipService;

  public MatchesViewController(
      MatchService matchService,
      TeamService teamService,
      RefereeService refereeService,
      ChampionshipService championshipService) {
    this.matchService = matchService;
    this.teamService = teamService;
    this.refereeService = refereeService;
    this.championshipService = championshipService;
  }

  @GetMapping("/matches")
  public String listMatches(
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Integer minHomeGoals,
      @RequestParam(required = false) Integer maxHomeGoals,
      @RequestParam(required = false) Integer minAwayGoals,
      @RequestParam(required = false) Integer maxAwayGoals,
      @RequestParam(required = false) String location,
      @RequestParam(required = false) String timeOfDay,
      @RequestParam(defaultValue = "false") boolean myTeam,
      @RequestParam(defaultValue = "date") String sort,
      @RequestParam(defaultValue = "asc") String dir,
      Model model) {

    List<MatchDTO> matches = matchService.getAllMatches();

    if (myTeam) {
      Object rawMyTeamIds = model.getAttribute("myTeamIds");
      if (rawMyTeamIds instanceof Set<?> idSet && !idSet.isEmpty()) {
        matches =
            matches.stream()
                .filter(
                    m -> idSet.contains(m.getHomeTeamId()) || idSet.contains(m.getAwayTeamId()))
                .toList();
      }
    }

    if ("FINISHED".equalsIgnoreCase(status)) {
      matches = matches.stream().filter(m -> "FINISHED".equals(m.getStatus())).toList();
    } else if ("UPCOMING".equalsIgnoreCase(status)) {
      matches =
          matches.stream()
              .filter(m -> "SCHEDULED".equals(m.getStatus()) || "POSTPONED".equals(m.getStatus()))
              .toList();
    }

    if (minHomeGoals != null) {
      matches =
          matches.stream()
              .filter(m -> m.getHomeGoals() != null && m.getHomeGoals() >= minHomeGoals)
              .toList();
    }
    if (maxHomeGoals != null) {
      matches =
          matches.stream()
              .filter(m -> m.getHomeGoals() != null && m.getHomeGoals() <= maxHomeGoals)
              .toList();
    }
    if (minAwayGoals != null) {
      matches =
          matches.stream()
              .filter(m -> m.getAwayGoals() != null && m.getAwayGoals() >= minAwayGoals)
              .toList();
    }
    if (maxAwayGoals != null) {
      matches =
          matches.stream()
              .filter(m -> m.getAwayGoals() != null && m.getAwayGoals() <= maxAwayGoals)
              .toList();
    }

    if (location != null && !location.isBlank()) {
      matches =
          matches.stream()
              .filter(
                  m ->
                      m.getLocation() != null
                          && m.getLocation().toLowerCase().contains(location.toLowerCase()))
              .toList();
    }

    if (timeOfDay != null && !timeOfDay.isBlank()) {
      matches =
          matches.stream()
              .filter(m -> resolveTimeOfDay(m.getDateTime()).equalsIgnoreCase(timeOfDay))
              .toList();
    }

    Comparator<MatchDTO> comparator =
        switch (sort) {
          case "status" -> Comparator.comparing(
              m -> m.getStatus() == null ? "" : m.getStatus(), String.CASE_INSENSITIVE_ORDER);
          case "location" -> Comparator.comparing(
              m -> m.getLocation() == null ? "" : m.getLocation(), String.CASE_INSENSITIVE_ORDER);
          case "homeGoals" -> Comparator.comparing(
              MatchDTO::getHomeGoals, Comparator.nullsLast(Comparator.naturalOrder()));
          case "awayGoals" -> Comparator.comparing(
              MatchDTO::getAwayGoals, Comparator.nullsLast(Comparator.naturalOrder()));
          default -> Comparator.comparing(
              m -> m.getDateTime() == null ? "" : m.getDateTime(), String.CASE_INSENSITIVE_ORDER);
        };
    if ("desc".equalsIgnoreCase(dir)) {
      comparator = comparator.reversed();
    }
    matches = matches.stream().sorted(comparator).toList();

    List<TeamDTO> allTeams = teamService.getAllTeams();
    Map<Long, String> teamNames =
        allTeams.stream().collect(Collectors.toMap(TeamDTO::getId, TeamDTO::getName));

    Map<Long, String> matchPeriods = new HashMap<>();
    for (MatchDTO match : matches) {
      matchPeriods.put(match.getId(), resolveTimeOfDayLabel(match.getDateTime()));
    }

    model.addAttribute("matches", matches);
    model.addAttribute("teams", allTeams);
    model.addAttribute("referees", refereeService.getAllReferees());
    model.addAttribute("championships", championshipService.getAllChampionships());
    model.addAttribute("teamNames", teamNames);
    model.addAttribute("matchPeriods", matchPeriods);
    model.addAttribute("myTeam", myTeam);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "matches";
  }

  private String resolveTimeOfDay(String dateTimeStr) {
    if (dateTimeStr == null) return "";
    try {
      LocalTime time = LocalDateTime.parse(dateTimeStr, FORMATTER).toLocalTime();
      if (time.isBefore(LocalTime.of(12, 0))) return "MORNING";
      if (time.isBefore(LocalTime.of(19, 0))) return "AFTERNOON";
      return "EVENING";
    } catch (Exception e) {
      return "";
    }
  }

  private String resolveTimeOfDayLabel(String dateTimeStr) {
    return switch (resolveTimeOfDay(dateTimeStr)) {
      case "MORNING" -> "Morning";
      case "AFTERNOON" -> "Afternoon";
      case "EVENING" -> "Evening";
      default -> "";
    };
  }
}
