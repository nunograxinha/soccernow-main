package pt.ul.fc.css.soccernow.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.services.PlayerService;
import pt.ul.fc.css.soccernow.services.TeamService;

@ExtendWith(MockitoExtension.class)
class PlayersViewControllerTest {

  @Mock private PlayerService playerService;
  @Mock private TeamService teamService;

  @InjectMocks private PlayersViewController playersViewController;

  @Test
  void shouldFilterPlayersByAnySelectedPositionAndPreserveSelections() {
    PlayerDTO goalkeeper = new PlayerDTO(1L, "Keeper", null, null, "Goalkeeper", 1);
    PlayerDTO forward = new PlayerDTO(2L, "Striker", null, null, "Forward", 9);
    PlayerDTO defender = new PlayerDTO(3L, "Defender", null, null, "Defender", 4);
    when(playerService.getAllPlayers()).thenReturn(List.of(goalkeeper, forward, defender));
    when(teamService.getAllTeams()).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view =
        playersViewController.listPlayers(
            null, List.of("Goalkeeper", "Forward"), false, "name", "asc", model);

    assertEquals("players", view);
    assertEquals(List.of(goalkeeper, forward), model.getAttribute("players"));
    assertEquals(List.of("Goalkeeper", "Forward"), model.getAttribute("selectedPositions"));
  }

  @Test
  void shouldSortPlayersByJerseyDescending() {
    PlayerDTO p1 = new PlayerDTO(1L, "Alpha", null, null, "Goalkeeper", 1);
    PlayerDTO p2 = new PlayerDTO(2L, "Beta", null, null, "Forward", 10);
    PlayerDTO p3 = new PlayerDTO(3L, "Gamma", null, null, "Defender", 4);
    when(playerService.getAllPlayers()).thenReturn(List.of(p1, p2, p3));
    when(teamService.getAllTeams()).thenReturn(List.of());
    ExtendedModelMap model = new ExtendedModelMap();

    String view = playersViewController.listPlayers(null, null, false, "jersey", "desc", model);

    assertEquals("players", view);
    assertEquals(List.of(p2, p3, p1), model.getAttribute("players"));
    assertEquals("jersey", model.getAttribute("sort"));
    assertEquals("desc", model.getAttribute("dir"));
  }

  @Test
  void shouldFilterPlayersByMyTeamWhenRequested() {
    PlayerDTO teammate = new PlayerDTO(1L, "João Silva", null, null, "Goalkeeper", 1);
    PlayerDTO opponent = new PlayerDTO(2L, "Carlos Rodrigues", null, null, "Goalkeeper", 1);
    pt.ul.fc.css.soccernow.dtos.TeamDTO benfica =
        new pt.ul.fc.css.soccernow.dtos.TeamDTO(10L, "Benfica", "Lisbon", "", "");
    benfica.setPlayers(java.util.Set.of(teammate));
    pt.ul.fc.css.soccernow.dtos.TeamDTO porto =
        new pt.ul.fc.css.soccernow.dtos.TeamDTO(20L, "Porto", "Porto", "", "");
    porto.setPlayers(java.util.Set.of(opponent));
    when(playerService.getAllPlayers()).thenReturn(List.of(teammate, opponent));
    when(teamService.getAllTeams()).thenReturn(List.of(benfica, porto));
    ExtendedModelMap model = new ExtendedModelMap();
    model.addAttribute("myTeamIds", java.util.Set.of(10L));

    String view = playersViewController.listPlayers(null, null, true, "name", "asc", model);

    assertEquals("players", view);
    assertEquals(List.of(teammate), model.getAttribute("players"));
    assertEquals(true, model.getAttribute("myTeam"));
  }
}
