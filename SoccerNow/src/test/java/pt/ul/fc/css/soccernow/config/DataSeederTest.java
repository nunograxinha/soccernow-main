package pt.ul.fc.css.soccernow.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.ChampionshipRepository;
import pt.ul.fc.css.soccernow.repositories.MatchRepository;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.RefereeRepository;
import pt.ul.fc.css.soccernow.repositories.StatisticsRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

  @Mock private UserRepository userRepository;
  @Mock private PlayerRepository playerRepository;
  @Mock private RefereeRepository refereeRepository;
  @Mock private TeamRepository teamRepository;
  @Mock private MatchRepository matchRepository;
  @Mock private ChampionshipRepository championshipRepository;
  @Mock private StatisticsRepository statisticsRepository;
  @Mock private PasswordEncoder passwordEncoder;

  @Test
  void shouldRenameLegacyDemoDataWithoutReseedingExistingDatabase() {
    Team lisbon = new Team("Lisbon Eagles", "Lisbon");
    Team porto = new Team("Dragões do Porto", "Porto");
    Team coimbra = new Team("Académica de Coimbra", "Coimbra");
    Player john = new Player("John Silva", "john.silva@soccernow.io", "hash", "Goalkeeper", 1);
    Player peter = new Player("Peter Santos", "peter.santos@soccernow.io", "hash", "Defender", 2);
    Player custom = new Player("My Custom Name", "michael.costa@soccernow.io", "hash", "Midfielder", 3);
    when(teamRepository.findAll()).thenReturn(List.of(lisbon, porto, coimbra));
    when(playerRepository.findByEmailIn(anySet())).thenReturn(Set.of(john, peter, custom));
    when(userRepository.count()).thenReturn(1L);
    when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.of(john));

    new DataSeeder(
            userRepository,
            playerRepository,
            refereeRepository,
            teamRepository,
            matchRepository,
            championshipRepository,
            statisticsRepository,
            passwordEncoder,
            new SeedProperties())
        .run();

    assertEquals("Benfica", lisbon.getName());
    assertEquals("Lisboa", lisbon.getCity());
    assertEquals("Porto", porto.getName());
    assertEquals("Académica", coimbra.getName());
    assertEquals("João Silva", john.getUsername());
    assertEquals("joao.silva@soccernow.io", john.getEmail());
    assertEquals("Pedro Santos", peter.getUsername());
    assertEquals("pedro.santos@soccernow.io", peter.getEmail());
    assertEquals("My Custom Name", custom.getUsername());
    assertEquals("michael.costa@soccernow.io", custom.getEmail());
    verify(teamRepository).save(lisbon);
    verify(teamRepository).save(porto);
    verify(teamRepository).save(coimbra);
    verify(playerRepository).save(john);
    verify(playerRepository).save(peter);
    verify(playerRepository, never()).save(custom);
  }
}
