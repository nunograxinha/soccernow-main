package pt.ul.fc.css.soccernow.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.soccernow.dtos.PlayerDTO;
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;
import pt.ul.fc.css.soccernow.services.UserService;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Unified user management endpoints")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/players")
  @Operation(summary = "Register a new player", description = "Registers a new player account.")
  public ResponseEntity<PlayerDTO> registerPlayer(@Valid @RequestBody PlayerDTO dto) {
    PlayerDTO created = (PlayerDTO) userService.registerUser("player", dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PostMapping("/referees")
  @Operation(summary = "Register a new referee", description = "Registers a new referee account.")
  public ResponseEntity<RefereeDTO> registerReferee(@Valid @RequestBody RefereeDTO dto) {
    RefereeDTO created = (RefereeDTO) userService.registerUser("referee", dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get user by ID", description = "Returns a player or referee by ID.")
  public ResponseEntity<Object> getUserById(@PathVariable Long id) {
    return ResponseEntity.ok(userService.getUserById(id));
  }

  @PutMapping("/players/{id}")
  @Operation(summary = "Update a player", description = "Updates an existing player account.")
  public ResponseEntity<PlayerDTO> updatePlayer(
      @PathVariable Long id, @Valid @RequestBody PlayerDTO dto) {
    PlayerDTO updated = (PlayerDTO) userService.updateUser(id, "player", dto);
    return ResponseEntity.ok(updated);
  }

  @PutMapping("/referees/{id}")
  @Operation(summary = "Update a referee", description = "Updates an existing referee account.")
  public ResponseEntity<RefereeDTO> updateReferee(
      @PathVariable Long id, @Valid @RequestBody RefereeDTO dto) {
    RefereeDTO updated = (RefereeDTO) userService.updateUser(id, "referee", dto);
    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a user", description = "Deletes an existing player or referee.")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
