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
    matches = filterByMyTeam(matches, myTeam, model);
    matches = filterByStatus(matches, status);
    matches = filterByGoals(matches, minHomeGoals, maxHomeGoals, minAwayGoals, maxAwayGoals);
    matches = filterByLocationAndTime(matches, location, timeOfDay);
    matches = sortMatches(matches, sort, dir);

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

  private List<MatchDTO> filterByMyTeam(List<MatchDTO> matches, boolean myTeam, Model model) {
    if (!myTeam) {
      return matches;
    }
    Object rawMyTeamIds = model.getAttribute("myTeamIds");
    if (rawMyTeamIds instanceof Set<?> idSet && !idSet.isEmpty()) {
      return matches.stream()
          .filter(m -> idSet.contains(m.getHomeTeamId()) || idSet.contains(m.getAwayTeamId()))
          .toList();
    }
    return matches;
  }

  private List<MatchDTO> filterByStatus(List<MatchDTO> matches, String status) {
    if ("FINISHED".equalsIgnoreCase(status)) {
      return matches.stream().filter(m -> "FINISHED".equals(m.getStatus())).toList();
    }
    if ("UPCOMING".equalsIgnoreCase(status)) {
      return matches.stream()
          .filter(m -> "SCHEDULED".equals(m.getStatus()) || "POSTPONED".equals(m.getStatus()))
          .toList();
    }
    return matches;
  }

  private List<MatchDTO> filterByGoals(
      List<MatchDTO> matches,
      Integer minHomeGoals,
      Integer maxHomeGoals,
      Integer minAwayGoals,
      Integer maxAwayGoals) {
    return matches.stream()
        .filter(m -> withinRange(m.getHomeGoals(), minHomeGoals, maxHomeGoals))
        .filter(m -> withinRange(m.getAwayGoals(), minAwayGoals, maxAwayGoals))
        .toList();
  }

  private boolean withinRange(Integer value, Integer min, Integer max) {
    if (min != null && (value == null || value < min)) {
      return false;
    }
    return max == null || (value != null && value <= max);
  }

  private List<MatchDTO> filterByLocationAndTime(
      List<MatchDTO> matches, String location, String timeOfDay) {
    List<MatchDTO> result = matches;
    if (location != null && !location.isBlank()) {
      String query = location.toLowerCase();
      result =
          result.stream()
              .filter(m -> m.getLocation() != null && m.getLocation().toLowerCase().contains(query))
              .toList();
    }
    if (timeOfDay != null && !timeOfDay.isBlank()) {
      result =
          result.stream()
              .filter(m -> resolveTimeOfDay(m.getDateTime()).equalsIgnoreCase(timeOfDay))
              .toList();
    }
    return result;
  }

  private List<MatchDTO> sortMatches(List<MatchDTO> matches, String sort, String dir) {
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
    return matches.stream().sorted(comparator).toList();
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
