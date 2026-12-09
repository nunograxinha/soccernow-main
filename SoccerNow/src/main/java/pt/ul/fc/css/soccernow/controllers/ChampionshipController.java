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
import pt.ul.fc.css.soccernow.dtos.ChampionshipDTO;
import pt.ul.fc.css.soccernow.services.ChampionshipService;

@RestController
@RequestMapping("/api/championships")
@Tag(name = "Championships", description = "Championship management endpoints")
public class ChampionshipController {

  private final ChampionshipService championshipService;

  public ChampionshipController(ChampionshipService championshipService) {
    this.championshipService = championshipService;
  }

  @PostMapping
  @Operation(summary = "Create a championship", description = "Creates a new championship.")
  public ResponseEntity<ChampionshipDTO> createChampionship(
      @Valid @RequestBody ChampionshipDTO championship) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(championshipService.createChampionship(championship));
  }

  @GetMapping
  @Operation(summary = "List all championships", description = "Returns all championships.")
  public ResponseEntity<List<ChampionshipDTO>> getAllChampionships() {
    return ResponseEntity.ok(championshipService.getAllChampionshipDTOs());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get championship by ID", description = "Returns a championship by its ID.")
  public ResponseEntity<ChampionshipDTO> getChampionshipById(@PathVariable Long id) {
    return ResponseEntity.ok(championshipService.getChampionshipDTOById(id));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a championship", description = "Updates an existing championship.")
  public ResponseEntity<ChampionshipDTO> updateChampionship(
      @PathVariable Long id, @Valid @RequestBody ChampionshipDTO championship) {
    return ResponseEntity.ok(championshipService.updateChampionship(id, championship));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a championship", description = "Deletes an existing championship.")
  public ResponseEntity<Void> deleteChampionship(@PathVariable Long id) {
    championshipService.deleteChampionship(id);
    return ResponseEntity.noContent().build();
  }
}
