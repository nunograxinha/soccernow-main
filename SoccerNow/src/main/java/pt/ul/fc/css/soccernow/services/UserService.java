package pt.ul.fc.css.soccernow.services;

import jakarta.persistence.EntityNotFoundException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;

@Service
public class UserService {

  private final PlayerService playerService;
  private final RefereeService refereeService;

  public UserService(PlayerService playerService, RefereeService refereeService) {
    this.playerService = playerService;
    this.refereeService = refereeService;
  }

  public Object registerUser(String userType, Object userDTO) {
    if ("player".equalsIgnoreCase(userType)) {
      return playerService.registerPlayer((PlayerDTO) userDTO);
    } else if ("referee".equalsIgnoreCase(userType)) {
      return refereeService.registerReferee((RefereeDTO) userDTO);
    }
    throw new IllegalArgumentException("Invalid user type: " + userType);
  }

  public Object updateUser(Long id, String userType, Object userDTO) {
    if ("player".equalsIgnoreCase(userType)) {
      return playerService.updatePlayer(id, (PlayerDTO) userDTO);
    } else if ("referee".equalsIgnoreCase(userType)) {
      return refereeService.updateReferee(id, (RefereeDTO) userDTO);
    }
    throw new IllegalArgumentException("Invalid user type: " + userType);
  }

  public Object getUserById(Long id) {
    Optional<PlayerDTO> player = playerService.getPlayerById(id);
    if (player.isPresent()) {
      return player.get();
    }
    Optional<RefereeDTO> referee = refereeService.getRefereeById(id);
    if (referee.isPresent()) {
      return referee.get();
    }
    throw new EntityNotFoundException("User not found: " + id);
  }

  public void deleteUser(Long id) {
    if (playerService.existsById(id)) {
      playerService.deleteById(id);
      return;
    }
    if (refereeService.existsById(id)) {
      refereeService.deleteById(id);
      return;
    }
    throw new EntityNotFoundException("User not found: " + id);
  }
}
