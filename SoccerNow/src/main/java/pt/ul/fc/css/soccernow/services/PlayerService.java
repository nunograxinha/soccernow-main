package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.mapper.Mapper;
import pt.ul.fc.css.soccernow.models.Player;
import pt.ul.fc.css.soccernow.models.Team;
import pt.ul.fc.css.soccernow.repositories.PlayerRepository;
import pt.ul.fc.css.soccernow.repositories.TeamRepository;

@Service
public class PlayerService {

  private final PlayerRepository playerRepository;
  private final TeamRepository teamRepository;
  private final PasswordEncoder passwordEncoder;

  public PlayerService(
      PlayerRepository playerRepository,
      TeamRepository teamRepository,
      PasswordEncoder passwordEncoder) {
    this.playerRepository = playerRepository;
    this.teamRepository = teamRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public PlayerDTO registerPlayer(PlayerDTO dto) {
    validatePlayerData(dto);
    Team targetTeam = null;
    if (dto.getTeamId() != null) {
      targetTeam =
          teamRepository
              .findById(dto.getTeamId())
              .orElseThrow(() -> new EntityNotFoundException("Team not found: " + dto.getTeamId()));
      validateJerseyNumberUniqueInTeam(targetTeam, dto.getJerseyNumber(), null);
    }

    Player player = Mapper.toPlayer(dto);
    player.setPassword(passwordEncoder.encode(dto.getPassword()));
    Player saved = playerRepository.save(player);

    if (targetTeam != null) {
      targetTeam.addPlayer(saved);
      teamRepository.save(targetTeam);
    }

    return Mapper.toPlayerDTO(saved);
  }

  public List<PlayerDTO> getAllPlayers() {
    return playerRepository.findAll().stream().map(Mapper::toPlayerDTO).toList();
  }

  public List<PlayerDTO> getFreeAgentPlayers() {
    return playerRepository.findUnassignedPlayers().stream().map(Mapper::toPlayerDTO).toList();
  }

  public Optional<PlayerDTO> getPlayerById(Long id) {
    if (id == null) {
      throw new IllegalArgumentException("Player ID cannot be null");
    }
    return playerRepository.findById(id).map(Mapper::toPlayerDTO);
  }

  @Transactional
  public PlayerDTO updatePlayer(Long id, PlayerDTO dto) {
    Player existing =
        playerRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Player not found: " + id));

    Integer effectiveJersey =
        dto.getJerseyNumber() != null ? dto.getJerseyNumber() : existing.getJerseyNumber();

    if (dto.isUpdateTeam()) {
      Team targetTeam = null;
      if (dto.getTeamId() != null) {
        targetTeam =
            teamRepository
                .findById(dto.getTeamId())
                .orElseThrow(
                    () -> new EntityNotFoundException("Team not found: " + dto.getTeamId()));
        validateJerseyNumberUniqueInTeam(targetTeam, effectiveJersey, id);
      }

      updatePlayerFields(existing, dto);
      Player saved = playerRepository.save(existing);

      List<Team> currentTeams = teamRepository.findTeamsByPlayerId(id);
      for (Team current : currentTeams) {
        if (targetTeam == null || !current.getId().equals(targetTeam.getId())) {
          current.removePlayer(saved);
          teamRepository.save(current);
        }
      }
      if (targetTeam != null && !targetTeam.getPlayers().contains(saved)) {
        targetTeam.addPlayer(saved);
        teamRepository.save(targetTeam);
      }

      return Mapper.toPlayerDTO(saved);
    }

    validatePlayerUpdate(dto, id);
    updatePlayerFields(existing, dto);

    return Mapper.toPlayerDTO(playerRepository.save(existing));
  }

  public boolean existsById(Long id) {
    return playerRepository.existsById(id);
  }

  @Transactional
  public void deleteById(Long id) {
    if (!playerRepository.existsById(id)) {
      throw new EntityNotFoundException("Player not found: " + id);
    }
    playerRepository.deleteById(id);
  }

  private void validatePlayerData(PlayerDTO dto) {
    if (dto.getPassword() == null || dto.getPassword().isBlank()) {
      throw new IllegalArgumentException("Password is required");
    }
  }

  private void validatePlayerUpdate(PlayerDTO dto, Long id) {
    if (dto.getJerseyNumber() == null) {
      return;
    }
    List<Team> playerTeams = teamRepository.findTeamsByPlayerId(id);
    for (Team team : playerTeams) {
      validateJerseyNumberUniqueInTeam(team, dto.getJerseyNumber(), id);
    }
  }

  private void validateJerseyNumberUniqueInTeam(
      Team team, Integer jerseyNumber, Long excludePlayerId) {
    if (jerseyNumber == null) {
      return;
    }
    boolean taken =
        team.getPlayers().stream()
            .anyMatch(
                teammate ->
                    (excludePlayerId == null || !teammate.getId().equals(excludePlayerId))
                        && jerseyNumber.equals(teammate.getJerseyNumber()));
    if (taken) {
      throw new IllegalArgumentException(
          "Jersey number #" + jerseyNumber + " is already taken in team " + team.getName());
    }
  }

  private void updatePlayerFields(Player player, PlayerDTO dto) {
    if (dto.getUsername() != null) player.setUsername(dto.getUsername());
    if (dto.getEmail() != null) player.setEmail(dto.getEmail());
    if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
      player.setPassword(passwordEncoder.encode(dto.getPassword()));
    }
    if (dto.getPosition() != null) player.setPosition(dto.getPosition());
    if (dto.getJerseyNumber() != null) player.setJerseyNumber(dto.getJerseyNumber());
  }
}
