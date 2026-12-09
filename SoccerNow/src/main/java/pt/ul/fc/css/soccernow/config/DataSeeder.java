package pt.ul.fc.css.soccernow.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pt.ul.fc.css.soccernow.enums.MatchStatus;
import pt.ul.fc.css.soccernow.models.Admin;
import pt.ul.fc.css.soccernow.models.Championship;
import pt.ul.fc.css.soccernow.models.Match;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.models.Statistics;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.ChampionshipRepository;
import pt.ul.fc.css.soccernow.repositories.MatchRepository;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.RefereeRepository;
import pt.ul.fc.css.soccernow.repositories.StatisticsRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
  private static final String POS_GOALKEEPER = "Goalkeeper";
  private static final String POS_DEFENDER = "Defender";
  private static final String POS_MIDFIELDER = "Midfielder";
  private static final String POS_FORWARD = "Forward";
  private static final String TEAM_PORTO = "Porto";
  private static final Map<String, PlayerMigration> LEGACY_DEMO_PLAYERS =
      Map.of(
          "john.silva@soccernow.io",
              new PlayerMigration("John Silva", "João Silva", "joao.silva@soccernow.io"),
          "peter.santos@soccernow.io",
              new PlayerMigration("Peter Santos", "Pedro Santos", "pedro.santos@soccernow.io"),
          "michael.costa@soccernow.io",
              new PlayerMigration("Michael Costa", "Miguel Costa", "miguel.costa@soccernow.io"),
          "andrew.oliveira@soccernow.io",
              new PlayerMigration("Andrew Oliveira", "André Oliveira", "andre.oliveira@soccernow.io"),
          "edward.sousa@soccernow.io",
              new PlayerMigration("Edward Sousa", "Eduardo Sousa", "eduardo.sousa@soccernow.io"),
          "joseph.cardoso@soccernow.io",
              new PlayerMigration("Joseph Cardoso", "José Cardoso", "jose.cardoso@soccernow.io"),
          "louis.mendes@soccernow.io",
              new PlayerMigration("Louis Mendes", "Luís Mendes", "luis.mendes@soccernow.io"));

  private final UserRepository userRepository;
  private final PlayerRepository playerRepository;
  private final RefereeRepository refereeRepository;
  private final TeamRepository teamRepository;
  private final MatchRepository matchRepository;
  private final ChampionshipRepository championshipRepository;
  private final StatisticsRepository statisticsRepository;
  private final PasswordEncoder passwordEncoder;
  private final SeedProperties seedProperties;

  public DataSeeder(
      UserRepository userRepository,
      PlayerRepository playerRepository,
      RefereeRepository refereeRepository,
      TeamRepository teamRepository,
      MatchRepository matchRepository,
      ChampionshipRepository championshipRepository,
      StatisticsRepository statisticsRepository,
      PasswordEncoder passwordEncoder,
      SeedProperties seedProperties) {
    this.userRepository = userRepository;
    this.playerRepository = playerRepository;
    this.refereeRepository = refereeRepository;
    this.teamRepository = teamRepository;
    this.matchRepository = matchRepository;
    this.championshipRepository = championshipRepository;
    this.statisticsRepository = statisticsRepository;
    this.passwordEncoder = passwordEncoder;
    this.seedProperties = seedProperties;
  }

  @Override
  public void run(String... args) {
    updateLegacyDemoTeamNames();
    updateLegacyDemoPlayerNames();
    if (userRepository.count() > 0) {
      seedFreeAgentDemoPlayers();
      return;
    }

    log.info("Seeding initial SoccerNow database...");

    String adminHash = passwordEncoder.encode(seedProperties.getAdminPassword());
    String playerHash = passwordEncoder.encode(seedProperties.getPlayerPassword());
    String refereeHash = passwordEncoder.encode(seedProperties.getRefereePassword());

    // Default administrator account
    userRepository.save(new Admin("admin", "admin@soccernow.io", adminHash));

    // Players (realistic futsal jersey numbers — unique per team, shared across teams)
    Player p1 = new Player("João Silva", "joao.silva@soccernow.io", playerHash, POS_GOALKEEPER, 1);
    Player p2 = new Player("Pedro Santos", "pedro.santos@soccernow.io", playerHash, POS_DEFENDER, 2);
    Player p3 = new Player("Miguel Costa", "miguel.costa@soccernow.io", playerHash, POS_MIDFIELDER, 7);
    Player p4 = new Player("André Oliveira", "andre.oliveira@soccernow.io", playerHash, POS_FORWARD, 9);
    Player p5 = new Player("Bruno Ferreira", "bruno.ferreira@soccernow.io", playerHash, POS_DEFENDER, 10);

    Player p6 = new Player("Carlos Rodrigues", "carlos.rodrigues@soccernow.io", playerHash, POS_GOALKEEPER, 1);
    Player p7 = new Player("Daniel Pereira", "daniel.pereira@soccernow.io", playerHash, POS_DEFENDER, 4);
    Player p8 = new Player("Eduardo Sousa", "eduardo.sousa@soccernow.io", playerHash, POS_MIDFIELDER, 8);
    Player p9 = new Player("Fernando Lima", "fernando.lima@soccernow.io", playerHash, POS_FORWARD, 9);
    Player p10 = new Player("Gabriel Martins", "gabriel.martins@soccernow.io", playerHash, POS_MIDFIELDER, 10);

    Player p11 = new Player("Hugo Alves", "hugo.alves@soccernow.io", playerHash, POS_GOALKEEPER, 1);
    Player p12 = new Player("Ivo Ribeiro", "ivo.ribeiro@soccernow.io", playerHash, POS_DEFENDER, 3);
    Player p13 = new Player("José Cardoso", "jose.cardoso@soccernow.io", playerHash, POS_MIDFIELDER, 6);
    Player p14 = new Player("Luís Mendes", "luis.mendes@soccernow.io", playerHash, POS_FORWARD, 10);
    Player p15 = new Player("Manuel Teixeira", "manuel.teixeira@soccernow.io", playerHash, POS_DEFENDER, 11);

    playerRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15));

    // Referees
    Referee r1 = new Referee("Mark Referee", "mark.ref@soccernow.io", refereeHash, true);
    Referee r2 = new Referee("Anne Official", "anne.ref@soccernow.io", refereeHash, true);
    Referee r3 = new Referee("Luke Assistant", "luke.ref@soccernow.io", refereeHash, false);
    refereeRepository.saveAll(List.of(r1, r2, r3));

    // Teams
    Team t1 = new Team("Benfica", "Lisboa");
    t1.setAchievements("2025 Regional Cup Winners");
    Set.of(p1, p2, p3, p4, p5).forEach(t1::addPlayer);

    Team t2 = new Team(TEAM_PORTO, TEAM_PORTO);
    t2.setAchievements("2025 League Runners-Up");
    Set.of(p6, p7, p8, p9, p10).forEach(t2::addPlayer);

    Team t3 = new Team("Académica", "Coimbra");
    t3.setAchievements("2024 University Champions");
    Set.of(p11, p12, p13, p14, p15).forEach(t3::addPlayer);

    teamRepository.saveAll(List.of(t1, t2, t3));

    // Championships
    Championship c1 = new Championship();
    c1.setName("National Futsal League 2026");
    c1.setStartDate(LocalDate.of(2026, 9, 1));
    c1.setEndDate(LocalDate.of(2027, 5, 31));
    c1.setFormat("LEAGUE");

    Championship c2 = new Championship();
    c2.setName("Winter Futsal Cup 2026");
    c2.setStartDate(LocalDate.of(2026, 12, 1));
    c2.setEndDate(LocalDate.of(2027, 1, 31));
    c2.setFormat("KNOCKOUT");

    championshipRepository.saveAll(List.of(c1, c2));

    // Matches
    Match m1 = new Match(LocalDateTime.of(2026, 11, 15, 19, 0), "Lisbon Arena", t1, t2);
    m1.setHomeStarters(Set.of(p1, p2, p3, p4, p5));
    m1.setAwayStarters(Set.of(p6, p7, p8, p9, p10));
    m1.setHomeGoalkeeper(p1);
    m1.setAwayGoalkeeper(p6);
    m1.setMainReferee(r1);
    m1.setReferees(Set.of(r1, r2));
    m1.setChampionship(c1);
    m1.recordResult(3, 2);

    Match m2 = new Match(LocalDateTime.of(2026, 12, 10, 20, 30), "Porto Sports Hall", t2, t3);
    m2.setHomeStarters(Set.of(p6, p7, p8, p9, p10));
    m2.setAwayStarters(Set.of(p11, p12, p13, p14, p15));
    m2.setHomeGoalkeeper(p6);
    m2.setAwayGoalkeeper(p11);
    m2.setMainReferee(r2);
    m2.setReferees(Set.of(r2, r3));
    m2.setChampionship(c1);
    m2.setStatus(MatchStatus.SCHEDULED);

    Match m3 = new Match(LocalDateTime.of(2026, 12, 18, 18, 0), "Coimbra Pavilion", t3, t1);
    m3.setHomeStarters(Set.of(p11, p12, p13, p14, p15));
    m3.setAwayStarters(Set.of(p1, p2, p3, p4, p5));
    m3.setHomeGoalkeeper(p11);
    m3.setAwayGoalkeeper(p1);
    m3.setMainReferee(r1);
    m3.setReferees(Set.of(r1));
    m3.setStatus(MatchStatus.SCHEDULED);

    matchRepository.saveAll(List.of(m1, m2, m3));

    // Statistics
    Statistics s1 = new Statistics(2, 0, 0);
    s1.setPlayer(p4);
    s1.setMatch(m1);

    Statistics s2 = new Statistics(1, 1, 0);
    s2.setPlayer(p3);
    s2.setMatch(m1);

    Statistics s3 = new Statistics(2, 0, 0);
    s3.setPlayer(p9);
    s3.setMatch(m1);

    statisticsRepository.saveAll(List.of(s1, s2, s3));
    seedFreeAgentDemoPlayers();

    log.info("Database seeding completed.");
  }

  private void seedFreeAgentDemoPlayers() {
    List<PlayerSeed> freeAgents =
        List.of(
            new PlayerSeed("Diogo Marques", "diogo.marques@soccernow.io", POS_GOALKEEPER, 1),
            new PlayerSeed("Tiago Rocha", "tiago.rocha@soccernow.io", POS_DEFENDER, 3),
            new PlayerSeed("Rui Nogueira", "rui.nogueira@soccernow.io", POS_DEFENDER, 5),
            new PlayerSeed("Nuno Carvalho", "nuno.carvalho@soccernow.io", POS_MIDFIELDER, 8),
            new PlayerSeed("Vasco Moreira", "vasco.moreira@soccernow.io", POS_FORWARD, 11),
            new PlayerSeed("Filipe Duarte", "filipe.duarte@soccernow.io", POS_FORWARD, 14),
            new PlayerSeed("Henrique Pinto", "henrique.pinto@soccernow.io", POS_DEFENDER, 12),
            new PlayerSeed("Ricardo Correia", "ricardo.correia@soccernow.io", POS_MIDFIELDER, 15));

    String playerHash = null;
    int added = 0;
    for (PlayerSeed seed : freeAgents) {
      if (userRepository.findByEmailIgnoreCase(seed.email()).isEmpty()) {
        if (playerHash == null) {
          playerHash = passwordEncoder.encode(seedProperties.getPlayerPassword());
        }
        playerRepository.save(
            new Player(seed.name(), seed.email(), playerHash, seed.position(), seed.jersey()));
        added++;
      }
    }
    if (added > 0) {
      log.info("Seeded {} free-agent demo players.", added);
    }
  }

  private void updateLegacyDemoTeamNames() {
    List<Team> teamsToUpdate = teamRepository.findAll().stream()
        .filter(team -> switch (team.getName()) {
          case "Lisbon Eagles", "Águias de Lisboa",
               "Porto Dragons", "Dragões do Porto",
               "Coimbra Academica", "Académica de Coimbra" -> true;
          default -> false;
        })
        .toList();

    for (Team team : teamsToUpdate) {
      switch (team.getName()) {
        case "Lisbon Eagles", "Águias de Lisboa" -> {
          team.setName("Benfica");
          team.setCity("Lisboa");
        }
        case "Porto Dragons", "Dragões do Porto" -> team.setName(TEAM_PORTO);
        case "Coimbra Academica", "Académica de Coimbra" -> team.setName("Académica");
        default -> {
          continue;
        }
      }
      teamRepository.save(team);
    }

    if (!teamsToUpdate.isEmpty()) {
      log.info("Updated legacy demo team names to Portuguese.");
    }
  }

  private void updateLegacyDemoPlayerNames() {
    List<Player> playersToUpdate =
        playerRepository.findByEmailIn(LEGACY_DEMO_PLAYERS.keySet()).stream()
            .filter(
                player -> {
                  PlayerMigration migration = LEGACY_DEMO_PLAYERS.get(player.getEmail());
                  return migration.oldName().equals(player.getUsername())
                      || migration.newName().equals(player.getUsername());
                })
            .toList();

    for (Player player : playersToUpdate) {
      PlayerMigration migration = LEGACY_DEMO_PLAYERS.get(player.getEmail());
      player.setUsername(migration.newName());
      player.setEmail(migration.newEmail());
      playerRepository.save(player);
    }

    if (!playersToUpdate.isEmpty()) {
      log.info("Updated legacy demo player names and emails to Portuguese.");
    }
  }

  private record PlayerMigration(String oldName, String newName, String newEmail) {}

  private record PlayerSeed(String name, String email, String position, int jersey) {}
}
