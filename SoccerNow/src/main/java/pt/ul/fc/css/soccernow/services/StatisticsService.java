package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.StatisticsDTO;
import pt.ul.fc.css.soccernow.mapper.Mapper;
import pt.ul.fc.css.soccernow.models.Match;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Statistics;
import pt.ul.fc.css.soccernow.repositories.MatchRepository;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.StatisticsRepository;

@Service
public class StatisticsService {

  private final StatisticsRepository statisticsRepository;
  private final PlayerRepository playerRepository;
  private final MatchRepository matchRepository;

  public StatisticsService(
      StatisticsRepository statisticsRepository,
      PlayerRepository playerRepository,
      MatchRepository matchRepository) {
    this.statisticsRepository = statisticsRepository;
    this.playerRepository = playerRepository;
    this.matchRepository = matchRepository;
  }

  @Transactional
  public StatisticsDTO recordStatistics(StatisticsDTO dto) {
    validateStatisticsData(dto);
    Statistics statistics = Mapper.toStatistics(dto);

    Player player =
        playerRepository
            .findById(dto.getPlayerId())
            .orElseThrow(() -> new EntityNotFoundException("Player not found: " + dto.getPlayerId()));
    Match match =
        matchRepository
            .findById(dto.getMatchId())
            .orElseThrow(() -> new EntityNotFoundException("Match not found: " + dto.getMatchId()));

    statistics.setPlayer(player);
    statistics.setMatch(match);

    return Mapper.toStatisticsDTO(statisticsRepository.save(statistics));
  }

  public List<StatisticsDTO> getAllStatistics() {
    return statisticsRepository.findAll().stream().map(Mapper::toStatisticsDTO).toList();
  }

  public Optional<StatisticsDTO> getStatisticsById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Statistics ID cannot be null");
    }
    return statisticsRepository.findById(id).map(Mapper::toStatisticsDTO);
  }

  public List<StatisticsDTO> getStatisticsByPlayerId(Long playerId) {
    if (playerId == null) {
      throw new IllegalArgumentException("Player ID cannot be null");
    }
    return statisticsRepository.findByPlayerId(playerId).stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  public List<StatisticsDTO> getStatisticsByMatchId(Long matchId) {
    if (matchId == null) {
      throw new IllegalArgumentException("Match ID cannot be null");
    }
    return statisticsRepository.findByMatchId(matchId).stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  public List<StatisticsDTO> getStatisticsByDate(LocalDate date) {
    if (date == null) {
      throw new IllegalArgumentException("Date cannot be null");
    }
    return statisticsRepository.findByDate(date).stream().map(Mapper::toStatisticsDTO).toList();
  }

  public List<StatisticsDTO> getStatisticsByPeriod(LocalDate startDate, LocalDate endDate) {
    if (startDate == null || endDate == null) {
      throw new IllegalArgumentException("Start and end dates cannot be null");
    }
    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date must be before or equal to end date");
    }
    return statisticsRepository.findByDateBetween(startDate, endDate).stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  public List<StatisticsDTO> getStatisticsByTeamId(Long teamId) {
    if (teamId == null) {
      throw new IllegalArgumentException("Team ID cannot be null");
    }
    return statisticsRepository.findByTeamId(teamId).stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  public List<StatisticsDTO> getStatisticsWithGoals() {
    return statisticsRepository.findStatisticsWithGoals().stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  public List<StatisticsDTO> getStatisticsWithCards() {
    return statisticsRepository.findStatisticsWithCards().stream()
        .map(Mapper::toStatisticsDTO)
        .toList();
  }

  @Transactional
  public StatisticsDTO updateStatistics(Long id, StatisticsDTO dto) {
    Statistics existing =
        statisticsRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Statistics not found: " + id));

    validateStatisticsUpdate(dto, existing);

    if (dto.getGoals() != null) existing.setGoals(dto.getGoals());
    if (dto.getYellowCards() != null) existing.setYellowCards(dto.getYellowCards());
    if (dto.getRedCards() != null) existing.setRedCards(dto.getRedCards());

    if (dto.getPlayerId() != null) {
      Player player =
          playerRepository
              .findById(dto.getPlayerId())
              .orElseThrow(() -> new EntityNotFoundException("Player not found: " + dto.getPlayerId()));
      existing.setPlayer(player);
    }

    if (dto.getMatchId() != null) {
      Match match =
          matchRepository
              .findById(dto.getMatchId())
              .orElseThrow(() -> new EntityNotFoundException("Match not found: " + dto.getMatchId()));
      existing.setMatch(match);
    }

    return Mapper.toStatisticsDTO(statisticsRepository.save(existing));
  }

  @Transactional
  public void deleteById(Long id) {
    if (!statisticsRepository.existsById(id)) {
      throw new EntityNotFoundException("Statistics not found: " + id);
    }
    statisticsRepository.deleteById(id);
  }

  private void validateStatisticsData(StatisticsDTO dto) {
    if (dto.getPlayerId() == null) {
      throw new IllegalArgumentException("Player ID is required");
    }
    if (dto.getMatchId() == null) {
      throw new IllegalArgumentException("Match ID is required");
    }
    if (statisticsRepository.existsByPlayerIdAndMatchId(dto.getPlayerId(), dto.getMatchId())) {
      throw new IllegalArgumentException("Statistics already exist for this player in this match");
    }
    validateStatisticsValues(dto);
  }

  private void validateStatisticsUpdate(StatisticsDTO dto, Statistics existing) {
    if (dto.getPlayerId() != null && dto.getMatchId() != null) {
      boolean changedAssociation =
          !existing.getPlayer().getId().equals(dto.getPlayerId())
              || !existing.getMatch().getId().equals(dto.getMatchId());
      if (changedAssociation
          && statisticsRepository.existsByPlayerIdAndMatchId(dto.getPlayerId(), dto.getMatchId())) {
        throw new IllegalArgumentException("Statistics already exist for this player in this match");
      }
    }
    validateStatisticsValues(dto);
  }

  private void validateStatisticsValues(StatisticsDTO dto) {
    if (dto.getGoals() != null && dto.getGoals() < 0) {
      throw new IllegalArgumentException("Goals cannot be negative");
    }
    if (dto.getYellowCards() != null && dto.getYellowCards() < 0) {
      throw new IllegalArgumentException("Yellow cards cannot be negative");
    }
    if (dto.getRedCards() != null && dto.getRedCards() < 0) {
      throw new IllegalArgumentException("Red cards cannot be negative");
    }
    if (dto.getYellowCards() != null && dto.getYellowCards() > 2) {
      throw new IllegalArgumentException("A player can receive at most 2 yellow cards per match");
    }
    if (dto.getRedCards() != null && dto.getRedCards() > 1) {
      throw new IllegalArgumentException("A player can receive at most 1 red card per match");
    }
    if (dto.getRedCards() != null
        && dto.getRedCards() == 1
        && dto.getYellowCards() != null
        && dto.getYellowCards() > 1) {
      throw new IllegalArgumentException(
          "A player with a red card cannot have more than 1 yellow card in the same match");
    }
  }
}
