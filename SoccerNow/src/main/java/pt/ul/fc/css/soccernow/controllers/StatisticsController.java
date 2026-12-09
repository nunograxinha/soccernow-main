package pt.ul.fc.css.soccernow.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.soccernow.dtos.StatisticsDTO;
import pt.ul.fc.css.soccernow.services.StatisticsService;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics", description = "Player and match statistics endpoints")
public class StatisticsController {

  private final StatisticsService statisticsService;

  public StatisticsController(StatisticsService statisticsService) {
    this.statisticsService = statisticsService;
  }

  @PostMapping
  @Operation(
      summary = "Record statistics",
      description = "Records player statistics (goals and cards) for a specific match.")
  public ResponseEntity<StatisticsDTO> recordStatistics(@Valid @RequestBody StatisticsDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(statisticsService.recordStatistics(dto));
  }

  @GetMapping
  @Operation(summary = "List all statistics", description = "Returns all recorded statistics.")
  public ResponseEntity<List<StatisticsDTO>> getAllStatistics() {
    return ResponseEntity.ok(statisticsService.getAllStatistics());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get statistics by ID", description = "Returns statistics by ID.")
  public ResponseEntity<StatisticsDTO> getStatisticsById(@PathVariable Long id) {
    return statisticsService
        .getStatisticsById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @GetMapping("/player/{playerId}")
  @Operation(summary = "Get statistics by player", description = "Returns statistics for a player.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsByPlayer(@PathVariable Long playerId) {
    return ResponseEntity.ok(statisticsService.getStatisticsByPlayerId(playerId));
  }

  @GetMapping("/match/{matchId}")
  @Operation(summary = "Get statistics by match", description = "Returns statistics for a match.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsByMatch(@PathVariable Long matchId) {
    return ResponseEntity.ok(statisticsService.getStatisticsByMatchId(matchId));
  }

  @GetMapping("/team/{teamId}")
  @Operation(summary = "Get statistics by team", description = "Returns statistics for a team.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsByTeam(@PathVariable Long teamId) {
    return ResponseEntity.ok(statisticsService.getStatisticsByTeamId(teamId));
  }

  @GetMapping("/date/{date}")
  @Operation(summary = "Get statistics by date", description = "Returns statistics for a date.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsByDate(
      @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    return ResponseEntity.ok(statisticsService.getStatisticsByDate(date));
  }

  @GetMapping("/period")
  @Operation(
      summary = "Get statistics by period",
      description = "Returns statistics between two dates.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsByPeriod(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    return ResponseEntity.ok(statisticsService.getStatisticsByPeriod(startDate, endDate));
  }

  @GetMapping("/goals")
  @Operation(summary = "Get statistics with goals", description = "Returns entries with goals.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsWithGoals() {
    return ResponseEntity.ok(statisticsService.getStatisticsWithGoals());
  }

  @GetMapping("/cards")
  @Operation(
      summary = "Get statistics with cards",
      description = "Returns entries with yellow or red cards.")
  public ResponseEntity<List<StatisticsDTO>> getStatisticsWithCards() {
    return ResponseEntity.ok(statisticsService.getStatisticsWithCards());
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update statistics", description = "Updates an existing statistics entry.")
  public ResponseEntity<StatisticsDTO> updateStatistics(
      @PathVariable Long id, @Valid @RequestBody StatisticsDTO dto) {
    return ResponseEntity.ok(statisticsService.updateStatistics(id, dto));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete statistics", description = "Deletes an existing statistics entry.")
  public ResponseEntity<Void> deleteStatistics(@PathVariable Long id) {
    statisticsService.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
