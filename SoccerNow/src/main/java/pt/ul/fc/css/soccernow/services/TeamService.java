package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.mapper.Mapper;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@Service
public class TeamService {

  private static final String TEAM_NOT_FOUND = "Team not found: ";

  private final TeamRepository teamRepository;
  private final PlayerRepository playerRepository;

  public TeamService(TeamRepository teamRepository, PlayerRepository playerRepository) {
    this.teamRepository = teamRepository;
    this.playerRepository = playerRepository;
  }

  @Transactional
  public TeamDTO registerTeam(TeamDTO dto) {
    validateTeamData(dto);
    Team team = Mapper.toTeam(dto);
    return Mapper.toTeamDTO(teamRepository.save(team));
  }

  @Transactional(readOnly = true)
  public List<TeamDTO> getAllTeams() {
    return teamRepository.findAll().stream().map(Mapper::toTeamDTO).toList();
  }

  @Transactional(readOnly = true)
  public Optional<TeamDTO> getTeamById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Team ID cannot be null");
    }
    return teamRepository.findById(id).map(Mapper::toTeamDTO);
  }

  @Transactional
  public TeamDTO updateTeam(Long id, TeamDTO dto) {
    Team existing =
        teamRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException(TEAM_NOT_FOUND + id));

    validateTeamUpdate(dto, id);
    updateTeamFields(existing, dto);

    return Mapper.toTeamDTO(teamRepository.save(existing));
  }

  @Transactional
  public void deleteById(Long id) {
    if (!teamRepository.existsById(id)) {
      throw new EntityNotFoundException(TEAM_NOT_FOUND + id);
    }
    teamRepository.deleteById(id);
  }

  @Transactional
  public TeamDTO addPlayerToTeam(Long teamId, Long playerId) {
    Team team =
        teamRepository
            .findById(teamId)
            .orElseThrow(() -> new EntityNotFoundException(TEAM_NOT_FOUND + teamId));
    Player player =
        playerRepository
            .findById(playerId)
            .orElseThrow(() -> new EntityNotFoundException("Player not found: " + playerId));

    if (team.getPlayers().contains(player)) {
      throw new IllegalArgumentException("Player already belongs to this team");
    }
    validatePlayerNotInAnotherTeam(player, teamId);

    Set<Integer> usedJerseys = new HashSet<>();
    for (Player existing : team.getPlayers()) {
      if (existing.getJerseyNumber() != null) {
        usedJerseys.add(existing.getJerseyNumber());
      }
    }
    if (player.getJerseyNumber() == null || usedJerseys.contains(player.getJerseyNumber())) {
      player.setJerseyNumber(nextAvailableJerseyNumber(usedJerseys));
      playerRepository.save(player);
    }

    team.addPlayer(player);
    return Mapper.toTeamDTO(teamRepository.save(team));
  }

  @Transactional
  public TeamDTO updateTeamPlayers(Long teamId, List<Long> playerIds) {
    Team team =
        teamRepository
            .findById(teamId)
            .orElseThrow(() -> new EntityNotFoundException(TEAM_NOT_FOUND + teamId));

    if (playerIds == null) {
      team.getPlayers().clear();
      return Mapper.toTeamDTO(teamRepository.save(team));
    }

    Set<Long> currentMemberIds =
        team.getPlayers().stream().map(Player::getId).collect(Collectors.toSet());
    List<Player> requestedPlayers = loadAndValidatePlayers(playerIds, teamId);
    Set<Integer> usedJerseys = collectPreservedJerseys(requestedPlayers, currentMemberIds);
    assignMissingOrConflictingJerseys(requestedPlayers, currentMemberIds, usedJerseys);

    team.getPlayers().clear();
    team.getPlayers().addAll(requestedPlayers);
    return Mapper.toTeamDTO(teamRepository.save(team));
  }

  private List<Player> loadAndValidatePlayers(List<Long> playerIds, Long teamId) {
    List<Player> requestedPlayers = new ArrayList<>();
    for (Long playerId : playerIds) {
      Player player =
          playerRepository
              .findById(playerId)
              .orElseThrow(() -> new EntityNotFoundException("Player not found: " + playerId));
      validatePlayerNotInAnotherTeam(player, teamId);
      requestedPlayers.add(player);
    }
    return requestedPlayers;
  }

  private Set<Integer> collectPreservedJerseys(
      List<Player> requestedPlayers, Set<Long> currentMemberIds) {
    Set<Integer> usedJerseys = new HashSet<>();
    for (Player player : requestedPlayers) {
      if (currentMemberIds.contains(player.getId()) && player.getJerseyNumber() != null) {
        usedJerseys.add(player.getJerseyNumber());
      }
    }
    return usedJerseys;
  }

  private void assignMissingOrConflictingJerseys(
      List<Player> requestedPlayers, Set<Long> currentMemberIds, Set<Integer> usedJerseys) {
    for (Player player : requestedPlayers) {
      if (currentMemberIds.contains(player.getId())) {
        continue;
      }
      if (player.getJerseyNumber() == null || usedJerseys.contains(player.getJerseyNumber())) {
        player.setJerseyNumber(nextAvailableJerseyNumber(usedJerseys));
        playerRepository.save(player);
      }
      usedJerseys.add(player.getJerseyNumber());
    }
  }

  @Transactional(readOnly = true)
  public List<PlayerDTO> getTeamPlayers(Long teamId) {
    Team team =
        teamRepository
            .findById(teamId)
            .orElseThrow(() -> new EntityNotFoundException(TEAM_NOT_FOUND + teamId));
    return team.getPlayers().stream().map(Mapper::toPlayerDTO).toList();
  }

  public boolean existsById(Long id) {
    return teamRepository.existsById(id);
  }

  private void validateTeamData(TeamDTO dto) {
    if (dto.getName() != null && teamRepository.existsByName(dto.getName())) {
      throw new IllegalArgumentException("Team name already exists");
    }
  }

  private void validateTeamUpdate(TeamDTO dto, Long id) {
    if (dto.getName() != null && teamRepository.existsByNameAndIdNot(dto.getName(), id)) {
      throw new IllegalArgumentException("Team name already exists");
    }
  }

  private int nextAvailableJerseyNumber(Set<Integer> usedJerseys) {
    int candidate = 1;
    while (usedJerseys.contains(candidate)) {
      candidate++;
    }
    return candidate;
  }

  private void validatePlayerNotInAnotherTeam(Player player, Long targetTeamId) {
    List<Team> existingTeams = teamRepository.findTeamsByPlayerId(player.getId());
    for (Team other : existingTeams) {
      if (!other.getId().equals(targetTeamId)) {
        throw new IllegalArgumentException(
            "Player " + player.getUsername() + " already belongs to team " + other.getName());
      }
    }
  }

  private void updateTeamFields(Team team, TeamDTO dto) {
    if (dto.getName() != null) team.setName(dto.getName());
    if (dto.getCity() != null) team.setCity(dto.getCity());
    if (dto.getMatchHistory() != null) team.setMatchHistory(dto.getMatchHistory());
    if (dto.getAchievements() != null) team.setAchievements(dto.getAchievements());
  }
}
