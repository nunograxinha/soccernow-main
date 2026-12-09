package pt.ul.fc.css.soccernow.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.enums.MatchStatus;
import pt.ul.fc.css.soccernow.models.Match;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.ChampionshipRepository;
import pt.ul.fc.css.soccernow.repositories.MatchRepository;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.RefereeRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

  @Mock private MatchRepository matchRepository;
  @Mock private TeamRepository teamRepository;
  @Mock private PlayerRepository playerRepository;
  @Mock private RefereeRepository refereeRepository;
  @Mock private ChampionshipRepository championshipRepository;
  @Mock private TeamService teamService;
  @Mock private RefereeService refereeService;

  @InjectMocks private MatchService matchService;

  private MatchDTO matchDTO;

  @BeforeEach
  void setUp() {
    matchDTO = new MatchDTO();
    matchDTO.setDateTime("2026-12-15 19:00");
    matchDTO.setLocation("Lisbon Arena");
    matchDTO.setHomeTeamId(1L);
    matchDTO.setAwayTeamId(2L);
    matchDTO.setMainRefereeId(1L);
    matchDTO.setHomePlayerIds(new Long[] {1L, 2L, 3L, 4L, 5L});
    matchDTO.setAwayPlayerIds(new Long[] {6L, 7L, 8L, 9L, 10L});
    matchDTO.setHomeGoalkeeperId(1L);
    matchDTO.setAwayGoalkeeperId(6L);
    matchDTO.setFriendly(true);
  }

  private void stubValidEntities() {
    Team home = new Team("Lisbon Eagles", "Lisbon");
    home.setId(1L);
    Team away = new Team("Porto Dragons", "Porto");
    away.setId(2L);
    Referee ref = new Referee("Mark Referee", "mark@soccernow.io", "secret", true);
    ref.setId(1L);

    when(teamService.existsById(1L)).thenReturn(true);
    when(teamService.existsById(2L)).thenReturn(true);
    when(refereeService.existsById(1L)).thenReturn(true);
    when(teamRepository.findById(1L)).thenReturn(Optional.of(home));
    when(teamRepository.findById(2L)).thenReturn(Optional.of(away));
    when(refereeRepository.findById(1L)).thenReturn(Optional.of(ref));

    for (long id = 1L; id <= 10L; id++) {
      Player p = new Player("P" + id, "p" + id + "@soccernow.io", "pass", "Midfielder", (int) id);
      p.setId(id);
      when(playerRepository.findById(id)).thenReturn(Optional.of(p));
    }
  }

  @Test
  void shouldCreateMatchSuccessfully() {
    stubValidEntities();
    when(matchRepository.save(any(Match.class)))
        .thenAnswer(
            inv -> {
              Match saved = inv.getArgument(0);
              saved.setId(100L);
              return saved;
            });

    MatchDTO created = matchService.createMatch(matchDTO);

    assertNotNull(created);
    assertEquals(100L, created.getId());
    assertEquals("SCHEDULED", created.getStatus());
    assertEquals("Lisbon Arena", created.getLocation());
  }

  @Test
  void shouldUpdateExistingMatchInsteadOfCreatingDuplicate() {
    stubValidEntities();
    Match existing =
        new Match(
            LocalDateTime.of(2026, 12, 10, 18, 0),
            "Old Hall",
            new Team("Old A", "City"),
            new Team("Old B", "City"));
    existing.setId(42L);

    when(matchRepository.findById(42L)).thenReturn(Optional.of(existing));
    when(matchRepository.save(any(Match.class))).thenAnswer(inv -> inv.getArgument(0));

    matchDTO.setLocation("Updated Arena");
    MatchDTO updated = matchService.updateMatch(42L, matchDTO);

    assertEquals(42L, updated.getId());
    assertEquals("Updated Arena", updated.getLocation());
  }

  @Test
  void shouldRejectSameHomeAndAwayTeam() {
    matchDTO.setAwayTeamId(1L);
    assertThrows(IllegalArgumentException.class, () -> matchService.createMatch(matchDTO));
  }

  @Test
  void shouldRejectInvalidStarterCount() {
    matchDTO.setHomePlayerIds(new Long[] {1L, 2L, 3L, 4L});
    assertThrows(IllegalArgumentException.class, () -> matchService.createMatch(matchDTO));
  }

  @Test
  void shouldRejectGoalkeeperNotInStarters() {
    matchDTO.setHomeGoalkeeperId(99L);
    assertThrows(IllegalArgumentException.class, () -> matchService.createMatch(matchDTO));
  }

  @Test
  void shouldRejectCompetitiveMatchWithoutChampionship() {
    matchDTO.setFriendly(false);
    matchDTO.setChampionshipId(null);
    assertThrows(IllegalArgumentException.class, () -> matchService.createMatch(matchDTO));
  }

  @Test
  void shouldRecordResultAndFinishMatch() {
    Team home = new Team("Home", "Lisbon");
    home.setId(1L);
    Team away = new Team("Away", "Porto");
    away.setId(2L);
    Referee ref = new Referee("Ref", "ref@soccernow.io", "pass", true);
    ref.setId(1L);

    Match match = new Match(LocalDateTime.of(2026, 12, 15, 19, 0), "Arena", home, away);
    match.setId(7L);
    match.setMainReferee(ref);
    match.setStatus(MatchStatus.IN_PROGRESS);

    when(matchRepository.findById(7L)).thenReturn(Optional.of(match));
    when(matchRepository.save(any(Match.class))).thenAnswer(inv -> inv.getArgument(0));

    MatchDTO result = matchService.recordResult(7L, 4, 2);

    assertEquals(4, result.getHomeGoals());
    assertEquals(2, result.getAwayGoals());
    assertEquals("FINISHED", result.getStatus());
  }

  @Test
  void shouldNotAllowRecordingResultWhenMatchCancelled() {
    Match match =
        new Match(
            LocalDateTime.of(2026, 12, 15, 19, 0),
            "Arena",
            new Team("H", "C"),
            new Team("A", "C"));
    match.setStatus(MatchStatus.CANCELLED);
    when(matchRepository.findById(9L)).thenReturn(Optional.of(match));

    assertThrows(IllegalStateException.class, () -> matchService.recordResult(9L, 1, 0));
  }

  @Test
  void shouldNotAllowRecordingResultBeforeMatchIsInProgress() {
    Match match =
        new Match(
            LocalDateTime.of(2026, 12, 15, 19, 0),
            "Arena",
            new Team("H", "C"),
            new Team("A", "C"));
    match.setStatus(MatchStatus.SCHEDULED);
    when(matchRepository.findById(10L)).thenReturn(Optional.of(match));

    assertThrows(IllegalStateException.class, () -> matchService.recordResult(10L, 1, 0));
  }

  @Test
  void shouldAllowUpdatingScoreOnFinishedMatch() {
    Team home = new Team("Home", "Lisbon");
    home.setId(1L);
    Team away = new Team("Away", "Porto");
    away.setId(2L);
    Match match = new Match(LocalDateTime.of(2026, 12, 15, 19, 0), "Arena", home, away);
    match.setId(11L);
    match.recordResult(3, 2);

    when(matchRepository.findById(11L)).thenReturn(Optional.of(match));
    when(matchRepository.save(any(Match.class))).thenAnswer(inv -> inv.getArgument(0));

    MatchDTO updated = matchService.recordResult(11L, 3, 1);

    assertEquals(3, updated.getHomeGoals());
    assertEquals(1, updated.getAwayGoals());
    assertEquals("FINISHED", updated.getStatus());
  }
}
