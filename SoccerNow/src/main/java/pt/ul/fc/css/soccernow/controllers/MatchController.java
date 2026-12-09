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
import pt.ul.fc.css.soccernow.dtos.MatchDTO;
import pt.ul.fc.css.soccernow.dtos.MatchResultRequest;
import pt.ul.fc.css.soccernow.dtos.MatchStatusRequest;
import pt.ul.fc.css.soccernow.services.MatchService;

@RestController
@RequestMapping("/api/matches")
@Tag(name = "Matches", description = "Match scheduling, status, and result endpoints")
public class MatchController {

  private final MatchService matchService;

  public MatchController(MatchService matchService) {
    this.matchService = matchService;
  }

  @PostMapping
  @Operation(summary = "Create a match", description = "Schedules a new futsal match.")
  public ResponseEntity<MatchDTO> createMatch(@Valid @RequestBody MatchDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createMatch(dto));
  }

  @GetMapping
  @Operation(summary = "List all matches", description = "Returns all scheduled and completed matches.")
  public ResponseEntity<List<MatchDTO>> getAllMatches() {
    return ResponseEntity.ok(matchService.getAllMatches());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get match by ID", description = "Returns details of a specific match.")
  public ResponseEntity<MatchDTO> getMatchById(@PathVariable Long id) {
    return matchService
        .getMatchById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a match", description = "Updates an existing match.")
  public ResponseEntity<MatchDTO> updateMatch(
      @PathVariable Long id, @Valid @RequestBody MatchDTO dto) {
    return ResponseEntity.ok(matchService.updateMatch(id, dto));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a match", description = "Deletes an existing match.")
  public ResponseEntity<Void> deleteMatch(@PathVariable Long id) {
    matchService.deleteMatch(id);
    return ResponseEntity.noContent().build();
  }

  @PutMapping("/{id}/result")
  @Operation(
      summary = "Record match result",
      description = "Records the final score for a match when allowed by its current status.")
  public ResponseEntity<MatchDTO> recordResult(
      @PathVariable Long id, @Valid @RequestBody MatchResultRequest request) {
    return ResponseEntity.ok(
        matchService.recordResult(id, request.homeGoals(), request.awayGoals()));
  }

  @PutMapping("/{id}/status")
  @Operation(
      summary = "Update match status",
      description = "Updates a match status and optionally reschedules its date/time.")
  public ResponseEntity<MatchDTO> updateStatus(
      @PathVariable Long id, @RequestBody MatchStatusRequest request) {
    return ResponseEntity.ok(matchService.updateStatus(id, request.status(), request.dateTime()));
  }

  @PutMapping("/{id}/cancel")
  @Operation(summary = "Cancel a match", description = "Marks a match as cancelled.")
  public ResponseEntity<MatchDTO> cancelMatch(@PathVariable Long id) {
    return ResponseEntity.ok(matchService.cancelMatch(id));
  }
}
