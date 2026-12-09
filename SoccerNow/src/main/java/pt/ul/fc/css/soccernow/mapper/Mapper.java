package pt.ul.fc.css.soccernow.mapper;

import java.util.HashSet;
import java.util.Set;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;
import pt.ul.fc.css.soccernow.dtos.StatisticsDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.models.Statistics;
import pt.ul.fc.css.soccernow.models.Team;

public class Mapper {

  private Mapper() {}

  // Referee
  public static Referee toReferee(RefereeDTO dto) {
    if (dto == null) {
      return null;
    }
    return new Referee(dto.getUsername(), dto.getEmail(), dto.getPassword(), dto.isCertified());
  }

  public static RefereeDTO toRefereeDTO(Referee referee) {
    if (referee == null) {
      return null;
    }
    RefereeDTO dto = new RefereeDTO();
    dto.setId(referee.getId());
    dto.setUsername(referee.getUsername());
    dto.setEmail(referee.getEmail());
    dto.setCertified(referee.isCertified());
    return dto;
  }

  // Team
  public static Team toTeam(TeamDTO dto) {
    if (dto == null) {
      return null;
    }
    Team team = new Team(dto.getName(), dto.getCity());
    if (dto.getId() != null) {
      team.setId(dto.getId());
    }
    team.setMatchHistory(dto.getMatchHistory());
    team.setAchievements(dto.getAchievements());
    return team;
  }

  public static TeamDTO toTeamDTO(Team team) {
    if (team == null) {
      return null;
    }
    TeamDTO dto = new TeamDTO();
    dto.setId(team.getId());
    dto.setName(team.getName());
    dto.setCity(team.getCity());
    dto.setMatchHistory(team.getMatchHistory());
    dto.setAchievements(team.getAchievements());
    Set<PlayerDTO> players = new HashSet<>();
    for (Player player : team.getPlayers()) {
      players.add(toPlayerDTO(player));
    }
    dto.setPlayers(players);
    return dto;
  }

  // Player
  public static Player toPlayer(PlayerDTO dto) {
    if (dto == null) {
      return null;
    }
    return new Player(
        dto.getUsername(),
        dto.getEmail(),
        dto.getPassword(),
        dto.getPosition(),
        dto.getJerseyNumber());
  }

  // Password is intentionally omitted from response DTOs
  public static PlayerDTO toPlayerDTO(Player player) {
    if (player == null) {
      return null;
    }
    PlayerDTO dto = new PlayerDTO();
    dto.setId(player.getId());
    dto.setUsername(player.getUsername());
    dto.setEmail(player.getEmail());
    dto.setPosition(player.getPosition());
    dto.setJerseyNumber(player.getJerseyNumber());
    return dto;
  }

  // Statistics
  public static Statistics toStatistics(StatisticsDTO dto) {
    if (dto == null) {
      return null;
    }
    Statistics statistics = new Statistics();
    statistics.setId(dto.getId());
    statistics.setGoals(dto.getGoals());
    statistics.setYellowCards(dto.getYellowCards());
    statistics.setRedCards(dto.getRedCards());
    return statistics;
  }

  public static StatisticsDTO toStatisticsDTO(Statistics statistics) {
    if (statistics == null) {
      return null;
    }
    StatisticsDTO dto = new StatisticsDTO();
    dto.setId(statistics.getId());
    dto.setGoals(statistics.getGoals());
    dto.setYellowCards(statistics.getYellowCards());
    dto.setRedCards(statistics.getRedCards());

    if (statistics.getPlayer() != null) {
      dto.setPlayerId(statistics.getPlayer().getId());
      dto.setPlayerName(statistics.getPlayer().getUsername());
    }

    if (statistics.getMatch() != null) {
      dto.setMatchId(statistics.getMatch().getId());
      dto.setMatchDateTime(statistics.getMatch().getDateTime());
      dto.setMatchLocation(statistics.getMatch().getLocation());

      if (statistics.getMatch().getHomeTeam() != null) {
        dto.setHomeTeam(statistics.getMatch().getHomeTeam().getName());
      }
      if (statistics.getMatch().getAwayTeam() != null) {
        dto.setAwayTeam(statistics.getMatch().getAwayTeam().getName());
      }
    }

    return dto;
  }
}
