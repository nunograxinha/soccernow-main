package pt.ul.fc.css.soccernow.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
import pt.ul.fc.css.soccernow.dtos.TeamDTO;
import pt.ul.fc.css.soccernow.services.TeamService;

@RestController
@RequestMapping("/api/teams")
@Tag(name = "Teams", description = "Team and squad management endpoints")
public class TeamController {

  private final TeamService teamService;

  public TeamController(TeamService teamService) {
    this.teamService = teamService;
  }

  @PostMapping
  @Operation(summary = "Create a team", description = "Registers a new futsal team.")
  public ResponseEntity<TeamDTO> createTeam(@Valid @RequestBody TeamDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(teamService.registerTeam(dto));
  }

  @GetMapping
  @Operation(summary = "List all teams", description = "Returns all registered teams.")
  public ResponseEntity<List<TeamDTO>> getAllTeams() {
    return ResponseEntity.ok(teamService.getAllTeams());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get team by ID", description = "Returns a team given its ID.")
  public ResponseEntity<TeamDTO> getTeamById(@PathVariable Long id) {
    return teamService
        .getTeamById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a team", description = "Updates an existing team.")
  public ResponseEntity<TeamDTO> updateTeam(@PathVariable Long id, @Valid @RequestBody TeamDTO dto) {
    return ResponseEntity.ok(teamService.updateTeam(id, dto));
  }

  @PostMapping("/{teamId}/players/{playerId}")
  @Operation(summary = "Add player to team", description = "Adds an existing player to a team.")
  public ResponseEntity<TeamDTO> addPlayerToTeam(
      @PathVariable Long teamId, @PathVariable Long playerId) {
    return ResponseEntity.ok(teamService.addPlayerToTeam(teamId, playerId));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a team", description = "Deletes an existing team.")
  public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
    teamService.deleteById(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/{teamId}/players")
  @Operation(summary = "Update team squad", description = "Replaces the player roster of a team.")
  public ResponseEntity<TeamDTO> updateTeamPlayers(
      @PathVariable Long teamId, @RequestBody Map<String, List<Long>> body) {
    List<Long> playerIds = body.get("playerIds");
    return ResponseEntity.ok(teamService.updateTeamPlayers(teamId, playerIds));
  }

  @GetMapping("/{id}/players")
  @Operation(summary = "List team players", description = "Returns all players belonging to a team.")
  public ResponseEntity<List<PlayerDTO>> getTeamPlayers(@PathVariable Long id) {
    return ResponseEntity.ok(teamService.getTeamPlayers(id));
  }
}
