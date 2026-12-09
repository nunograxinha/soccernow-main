package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.enums.MatchStatus;
import pt.ul.fc.css.soccernow.models.Championship;
import pt.ul.fc.css.soccernow.models.Match;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.ChampionshipRepository;
import pt.ul.fc.css.soccernow.repositories.MatchRepository;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.RefereeRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@Service
public class MatchService {

  private static final DateTimeFormatter DATE_TIME_FORMATTER =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
  private static final String MATCH_NOT_FOUND = "Match not found: ";

  private final MatchRepository matchRepository;
  private final TeamRepository teamRepository;
  private final PlayerRepository playerRepository;
  private final RefereeRepository refereeRepository;
  private final ChampionshipRepository championshipRepository;
  private final TeamService teamService;
  private final RefereeService refereeService;

  public MatchService(
      MatchRepository matchRepository,
      TeamRepository teamRepository,
      PlayerRepository playerRepository,
      RefereeRepository refereeRepository,
      ChampionshipRepository championshipRepository,
      TeamService teamService,
      RefereeService refereeService) {
    this.matchRepository = matchRepository;
    this.teamRepository = teamRepository;
    this.playerRepository = playerRepository;
    this.refereeRepository = refereeRepository;
    this.championshipRepository = championshipRepository;
    this.teamService = teamService;
    this.refereeService = refereeService;
  }

  @Transactional
  public MatchDTO createMatch(MatchDTO dto) {
    validateMatch(dto);
    Match match = new Match();
    match.setStatus(MatchStatus.SCHEDULED);
    populateMatchFields(match, dto);
    return toDTO(matchRepository.save(match));
  }

  @Transactional
  public MatchDTO updateMatch(Long id, MatchDTO dto) {
    Match existing =
        matchRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException(MATCH_NOT_FOUND + id));
    validateMatch(dto);
    populateMatchFields(existing, dto);
    return toDTO(matchRepository.save(existing));
  }

  @Transactional(readOnly = true)
  public List<MatchDTO> getAllMatches() {
    return matchRepository.findAll().stream().map(this::toDTO).toList();
  }

  @Transactional(readOnly = true)
  public Optional<MatchDTO> getMatchById(Long id) {
    return matchRepository.findById(id).map(this::toDTO);
  }

  @Transactional
  public void deleteMatch(Long id) {
    if (!matchRepository.existsById(id)) {
      throw new EntityNotFoundException(MATCH_NOT_FOUND + id);
    }
    matchRepository.deleteById(id);
  }

  @Transactional
  public MatchDTO recordResult(Long id, int homeGoals, int awayGoals) {
    if (homeGoals < 0 || awayGoals < 0) {
      throw new IllegalArgumentException("Goals cannot be negative");
    }
    Match match =
        matchRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException(MATCH_NOT_FOUND + id));
    if (!match.canRecordResult()) {
      throw new IllegalStateException("Cannot record result for a match in status: " + match.getStatus());
    }
    match.recordResult(homeGoals, awayGoals);
    return toDTO(matchRepository.save(match));
  }

  @Transactional
  public MatchDTO updateStatus(Long id, String newStatus, String newDateTime) {
    Match match =
        matchRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException(MATCH_NOT_FOUND + id));

    if (newStatus != null && !newStatus.isBlank()) {
      try {
        match.setStatus(MatchStatus.valueOf(newStatus.trim().toUpperCase()));
      } catch (IllegalArgumentException e) {
        throw new IllegalArgumentException("Invalid match status: " + newStatus);
      }
    }
    if (newDateTime != null && !newDateTime.isBlank()) {
      match.setDateTime(parseDateTime(newDateTime));
    }
    return toDTO(matchRepository.save(match));
  }

  @Transactional
  public MatchDTO cancelMatch(Long id) {
    Match match =
        matchRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException(MATCH_NOT_FOUND + id));
    match.setStatus(MatchStatus.CANCELLED);
    return toDTO(matchRepository.save(match));
  }

  private void validateMatch(MatchDTO dto) {
    validateTeams(dto);
    validateStarters(dto);
    if (!dto.isFriendly() && dto.getChampionshipId() == null) {
      throw new IllegalArgumentException("Non-friendly matches must belong to a championship");
    }
    validateReferees(dto);
  }

  private void validateTeams(MatchDTO dto) {
    if (dto.getHomeTeamId() == null || dto.getAwayTeamId() == null) {
      throw new IllegalArgumentException("Home and away teams are required");
    }
    if (dto.getHomeTeamId().equals(dto.getAwayTeamId())) {
      throw new IllegalArgumentException("Home and away teams must be different");
    }
    if (!teamService.existsById(dto.getHomeTeamId())
        || !teamService.existsById(dto.getAwayTeamId())) {
      throw new IllegalArgumentException("One or both teams were not found");
    }
  }

  private void validateStarters(MatchDTO dto) {
    if (dto.getHomePlayerIds() == null
        || dto.getAwayPlayerIds() == null
        || dto.getHomePlayerIds().length != 5
        || dto.getAwayPlayerIds().length != 5) {
      throw new IllegalArgumentException("Each team must have exactly 5 starting players");
    }
    if (!containsPlayer(dto.getHomePlayerIds(), dto.getHomeGoalkeeperId())) {
      throw new IllegalArgumentException("Home goalkeeper must be among the home starting players");
    }
    if (!containsPlayer(dto.getAwayPlayerIds(), dto.getAwayGoalkeeperId())) {
      throw new IllegalArgumentException("Away goalkeeper must be among the away starting players");
    }
  }

  private void validateReferees(MatchDTO dto) {
    if (!refereeService.existsById(dto.getMainRefereeId())) {
      throw new IllegalArgumentException("Main referee not found");
    }
    if (dto.getAssistantRefereeIds() == null) {
      return;
    }
    for (Long refereeId : dto.getAssistantRefereeIds()) {
      if (!refereeService.existsById(refereeId)) {
        throw new IllegalArgumentException("Assistant referee not found: " + refereeId);
      }
    }
  }

  private boolean containsPlayer(Long[] players, Long playerId) {
    if (playerId == null) {
      return false;
    }
    for (Long id : players) {
      if (playerId.equals(id)) {
        return true;
      }
    }
    return false;
  }

  private LocalDateTime parseDateTime(String raw) {
    try {
      return LocalDateTime.parse(raw, DATE_TIME_FORMATTER);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid date/time format. Expected: yyyy-MM-dd HH:mm");
    }
  }

  private void populateMatchFields(Match match, MatchDTO dto) {
    match.setDateTime(parseDateTime(dto.getDateTime()));
    match.setLocation(dto.getLocation());

    Team homeTeam =
        teamRepository
            .findById(dto.getHomeTeamId())
            .orElseThrow(() -> new IllegalArgumentException("Home team not found"));
    Team awayTeam =
        teamRepository
            .findById(dto.getAwayTeamId())
            .orElseThrow(() -> new IllegalArgumentException("Away team not found"));
    match.setHomeTeam(homeTeam);
    match.setAwayTeam(awayTeam);

    Set<Player> homeStarters = new HashSet<>();
    for (Long playerId : dto.getHomePlayerIds()) {
      Player player =
          playerRepository
              .findById(playerId)
              .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));
      homeStarters.add(player);
    }
    match.setHomeStarters(homeStarters);

    Set<Player> awayStarters = new HashSet<>();
    for (Long playerId : dto.getAwayPlayerIds()) {
      Player player =
          playerRepository
              .findById(playerId)
              .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));
      awayStarters.add(player);
    }
    match.setAwayStarters(awayStarters);

    Player homeGoalkeeper =
        playerRepository
            .findById(dto.getHomeGoalkeeperId())
            .orElseThrow(() -> new IllegalArgumentException("Home goalkeeper not found"));
    Player awayGoalkeeper =
        playerRepository
            .findById(dto.getAwayGoalkeeperId())
            .orElseThrow(() -> new IllegalArgumentException("Away goalkeeper not found"));
    match.setHomeGoalkeeper(homeGoalkeeper);
    match.setAwayGoalkeeper(awayGoalkeeper);

    Set<Referee> referees = new HashSet<>();
    Referee mainReferee =
        refereeRepository
            .findById(dto.getMainRefereeId())
            .orElseThrow(() -> new IllegalArgumentException("Main referee not found"));
    referees.add(mainReferee);
    match.setMainReferee(mainReferee);

    if (dto.getAssistantRefereeIds() != null) {
      for (Long refereeId : dto.getAssistantRefereeIds()) {
        Referee assistant =
            refereeRepository
                .findById(refereeId)
                .orElseThrow(
                    () -> new IllegalArgumentException("Assistant referee not found: " + refereeId));
        referees.add(assistant);
      }
    }
    match.setReferees(referees);

    if (!dto.isFriendly() && dto.getChampionshipId() != null) {
      Championship championship =
          championshipRepository
              .findById(dto.getChampionshipId())
              .orElseThrow(() -> new IllegalArgumentException("Championship not found"));
      match.setChampionship(championship);
    } else {
      match.setChampionship(null);
    }
  }

  private MatchDTO toDTO(Match match) {
    MatchDTO dto = new MatchDTO();
    dto.setId(match.getId());
    dto.setDateTime(match.getDateTime().format(DATE_TIME_FORMATTER));
    dto.setLocation(match.getLocation());
    dto.setFriendly(match.isFriendly());
    dto.setStatus(match.getStatus().name());
    dto.setHomeGoals(match.getHomeGoals());
    dto.setAwayGoals(match.getAwayGoals());

    dto.setHomeTeamId(match.getHomeTeam().getId());
    dto.setAwayTeamId(match.getAwayTeam().getId());

    dto.setHomePlayerIds(match.getHomeStarters().stream().map(Player::getId).toArray(Long[]::new));
    dto.setAwayPlayerIds(match.getAwayStarters().stream().map(Player::getId).toArray(Long[]::new));

    dto.setHomeGoalkeeperId(
        match.getHomeGoalkeeper() != null ? match.getHomeGoalkeeper().getId() : null);
    dto.setAwayGoalkeeperId(
        match.getAwayGoalkeeper() != null ? match.getAwayGoalkeeper().getId() : null);
    dto.setMainRefereeId(match.getMainReferee() != null ? match.getMainReferee().getId() : null);

    Set<Referee> assistants = new HashSet<>(match.getReferees());
    assistants.remove(match.getMainReferee());
    if (!assistants.isEmpty()) {
      dto.setAssistantRefereeIds(assistants.stream().map(Referee::getId).toArray(Long[]::new));
    }

    if (match.getChampionship() != null) {
      dto.setChampionshipId(match.getChampionship().getId());
    }

    return dto;
  }
}
