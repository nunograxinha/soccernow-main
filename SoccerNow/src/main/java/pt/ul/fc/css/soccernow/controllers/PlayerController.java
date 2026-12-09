package pt.ul.fc.css.soccernow.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
import pt.ul.fc.css.soccernow.services.PlayerService;

@RestController
@RequestMapping("/api/players")
@Tag(name = "Players", description = "Player management endpoints")
public class PlayerController {

  private final PlayerService playerService;

  public PlayerController(PlayerService playerService) {
    this.playerService = playerService;
  }

  @GetMapping
  @Operation(summary = "List all players", description = "Returns a list of all registered players.")
  public ResponseEntity<List<PlayerDTO>> getAllPlayers() {
    return ResponseEntity.ok(playerService.getAllPlayers());
  }

  @GetMapping("/free-agents")
  @Operation(
      summary = "List unassigned players",
      description = "Returns registered players who do not currently belong to any team.")
  public ResponseEntity<List<PlayerDTO>> getFreeAgentPlayers() {
    return ResponseEntity.ok(playerService.getFreeAgentPlayers());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get player by ID", description = "Returns a player given its ID.")
  public ResponseEntity<PlayerDTO> getPlayerById(@PathVariable Long id) {
    return playerService
        .getPlayerById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PostMapping
  @Operation(summary = "Create a player", description = "Registers a new player.")
  public ResponseEntity<PlayerDTO> createPlayer(@Valid @RequestBody PlayerDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(playerService.registerPlayer(dto));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a player", description = "Updates an existing player.")
  public ResponseEntity<PlayerDTO> updatePlayer(
      @PathVariable Long id, @Valid @RequestBody PlayerDTO dto) {
    return ResponseEntity.ok(playerService.updatePlayer(id, dto));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a player", description = "Deletes an existing player.")
  public ResponseEntity<Void> deletePlayer(@PathVariable Long id) {
    playerService.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
