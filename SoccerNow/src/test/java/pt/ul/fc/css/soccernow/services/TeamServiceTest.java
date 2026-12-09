package pt.ul.fc.css.soccernow.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

  @Mock private TeamRepository teamRepository;
  @Mock private PlayerRepository playerRepository;

  @InjectMocks private TeamService teamService;

  @Test
  void shouldRejectDuplicateTeamName() {
    TeamDTO dto = new TeamDTO(null, "Lisbon Eagles", "Lisbon", null, null);
    when(teamRepository.existsByName("Lisbon Eagles")).thenReturn(true);

    assertThrows(IllegalArgumentException.class, () -> teamService.registerTeam(dto));
  }

  @Test
  void shouldAddPlayerToTeamAndRejectDuplicateMembership() {
    Team team = new Team("Lisbon Eagles", "Lisbon");
    team.setId(1L);
    Player player = new Player("John", "john@soccernow.io", "pass", "Goalkeeper", 1);
    player.setId(10L);

    when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
    when(playerRepository.findById(10L)).thenReturn(Optional.of(player));
    when(teamRepository.save(any(Team.class))).thenAnswer(inv -> inv.getArgument(0));

    TeamDTO updated = teamService.addPlayerToTeam(1L, 10L);
    assertEquals(1, updated.getPlayers().size());

    assertThrows(IllegalArgumentException.class, () -> teamService.addPlayerToTeam(1L, 10L));
  }

  @Test
  void shouldAutoAssignNextAvailableJerseyWhenJoiningTeamWithConflict() {
    Team team = new Team("Lisbon Eagles", "Lisbon");
    team.setId(1L);
    Player p1 = new Player("Player One", "p1@soccernow.io", "pass", "Goalkeeper", 1);
    p1.setId(10L);
    team.addPlayer(p1);

    Player p2 = new Player("Player Two", "p2@soccernow.io", "pass", "Midfielder", 1);
    p2.setId(11L);

    when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
    when(playerRepository.findById(11L)).thenReturn(Optional.of(p2));
    when(teamRepository.findTeamsByPlayerId(11L)).thenReturn(List.of());
    when(teamRepository.save(any(Team.class))).thenAnswer(inv -> inv.getArgument(0));

    TeamDTO updated = teamService.addPlayerToTeam(1L, 11L);

    assertEquals(2, updated.getPlayers().size());
    assertEquals(1, p1.getJerseyNumber());
    assertEquals(2, p2.getJerseyNumber());
  }

  @Test
  void shouldRejectAddingPlayerWhoAlreadyBelongsToAnotherTeam() {
    Team targetTeam = new Team("Porto", "Porto");
    targetTeam.setId(2L);
    Team otherTeam = new Team("Benfica", "Lisboa");
    otherTeam.setId(1L);

    Player player = new Player("João Silva", "joao.silva@soccernow.io", "pass", "Goalkeeper", 1);
    player.setId(10L);

    when(teamRepository.findById(2L)).thenReturn(Optional.of(targetTeam));
    when(playerRepository.findById(10L)).thenReturn(Optional.of(player));
    when(teamRepository.findTeamsByPlayerId(10L)).thenReturn(List.of(otherTeam));

    List<Long> playerIds = List.of(10L);
    assertThrows(IllegalArgumentException.class, () -> teamService.addPlayerToTeam(2L, 10L));
    assertThrows(
        IllegalArgumentException.class, () -> teamService.updateTeamPlayers(2L, playerIds));
  }
}
