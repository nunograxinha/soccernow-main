package pt.ul.fc.css.soccernow.controllers;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;
import pt.ul.fc.css.soccernow.services.MatchService;
import pt.ul.fc.css.soccernow.services.RefereeService;

@Controller
public class RefereesViewController {

  private final RefereeService refereeService;
  private final MatchService matchService;

  public RefereesViewController(RefereeService refereeService, MatchService matchService) {
    this.refereeService = refereeService;
    this.matchService = matchService;
  }

  @GetMapping("/referees")
  public String listReferees(
      @RequestParam(required = false) String name,
      @RequestParam(required = false) Integer matchCount,
      @RequestParam(defaultValue = "name") String sort,
      @RequestParam(defaultValue = "asc") String dir,
      Model model) {

    List<RefereeDTO> referees = refereeService.getAllReferees();
    List<MatchDTO> matches = matchService.getAllMatches();

    Map<Long, Long> matchesPerReferee = new HashMap<>();
    for (RefereeDTO referee : referees) {
      long count =
          matches.stream()
              .filter(
                  match ->
                      "FINISHED".equals(match.getStatus())
                          && ((match.getMainRefereeId() != null
                                  && match.getMainRefereeId().equals(referee.getId()))
                              || (match.getAssistantRefereeIds() != null
                                  && Arrays.asList(match.getAssistantRefereeIds())
                                      .contains(referee.getId()))))
              .count();
      matchesPerReferee.put(referee.getId(), count);
    }

    if (name != null && !name.isBlank()) {
      referees =
          referees.stream()
              .filter(r -> r.getUsername() != null && r.getUsername().toLowerCase().contains(name.toLowerCase()))
              .toList();
    }

    if (matchCount != null) {
      referees =
          referees.stream()
              .filter(r -> matchesPerReferee.getOrDefault(r.getId(), 0L).intValue() == matchCount)
              .toList();
    }

    Comparator<RefereeDTO> comparator =
        switch (sort) {
          case "matches" -> Comparator.comparingLong(
              r -> matchesPerReferee.getOrDefault(r.getId(), 0L));
          case "certified" -> Comparator.comparing(RefereeDTO::isCertified);
          default -> Comparator.comparing(
              r -> r.getUsername() == null ? "" : r.getUsername(), String.CASE_INSENSITIVE_ORDER);
        };
    if ("desc".equalsIgnoreCase(dir)) {
      comparator = comparator.reversed();
    }
    referees = referees.stream().sorted(comparator).toList();

    model.addAttribute("referees", referees);
    model.addAttribute("matchesPerReferee", matchesPerReferee);
    model.addAttribute("sort", sort);
    model.addAttribute("dir", dir);
    return "referees";
  }
}
