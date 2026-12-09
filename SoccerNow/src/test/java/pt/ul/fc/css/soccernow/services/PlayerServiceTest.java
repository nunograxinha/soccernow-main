package pt.ul.fc.css.soccernow.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

  @Mock private PlayerRepository playerRepository;
  @Mock private TeamRepository teamRepository;
  @Mock private PasswordEncoder passwordEncoder;

  @InjectMocks private PlayerService playerService;

  @Test
  void shouldNeverLeakPasswordInGetAllPlayers() {
    Player p = new Player("Alex", "alex@soccernow.io", "$2a$10$hashed", "Forward", 10);
    p.setId(1L);
    when(playerRepository.findAll()).thenReturn(List.of(p));

    List<PlayerDTO> result = playerService.getAllPlayers();

    assertEquals(1, result.size());
    assertEquals("Alex", result.get(0).getUsername());
    assertNull(result.get(0).getPassword());
  }

  @Test
  void shouldRejectJerseyNumberConflictWithinSameTeamOnUpdate() {
    Player existing = new Player("Alex", "alex@soccernow.io", "hash", "Forward", 7);
    existing.setId(1L);
    Player teammate = new Player("Bruno", "bruno@soccernow.io", "hash", "Midfielder", 10);
    teammate.setId(2L);

    Team team = new Team("Lisbon Eagles", "Lisbon");
    team.addPlayer(existing);
    team.addPlayer(teammate);

    when(playerRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(teamRepository.findTeamsByPlayerId(1L)).thenReturn(List.of(team));

    PlayerDTO update = new PlayerDTO(null, "Alex", "alex@soccernow.io", null, "Forward", 10);
    assertThrows(IllegalArgumentException.class, () -> playerService.updatePlayer(1L, update));
  }

  @Test
  void shouldRejectBlankPasswordOnRegistration() {
    PlayerDTO dto = new PlayerDTO(null, "NewPlayer", "np@soccernow.io", "   ", "Defender", 7);

    assertThrows(IllegalArgumentException.class, () -> playerService.registerPlayer(dto));
  }

  @Test
  void shouldHashPasswordAndRegisterPlayerSuccessfully() {
    PlayerDTO dto = new PlayerDTO(null, "Leo", "leo@soccernow.io", "rawSecret", "Forward", 10);
    when(passwordEncoder.encode("rawSecret")).thenReturn("$2a$10$bcryptHash");
    when(playerRepository.save(any(Player.class)))
        .thenAnswer(
            inv -> {
              Player saved = inv.getArgument(0);
              saved.setId(5L);
              return saved;
            });

    PlayerDTO created = playerService.registerPlayer(dto);

    ArgumentCaptor<Player> captor = ArgumentCaptor.forClass(Player.class);
    verify(playerRepository).save(captor.capture());
    assertEquals("$2a$10$bcryptHash", captor.getValue().getPassword());

    assertEquals(5L, created.getId());
    assertEquals(10, created.getJerseyNumber());
    assertNull(created.getPassword());
  }
}
