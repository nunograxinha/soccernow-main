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
import pt.ul.fc.css.soccernow.dtos.RefereeDTO;
import pt.ul.fc.css.soccernow.services.RefereeService;

@RestController
@RequestMapping("/api/referees")
@Tag(name = "Referees", description = "Referee management endpoints")
public class RefereeController {

  private final RefereeService refereeService;

  public RefereeController(RefereeService refereeService) {
    this.refereeService = refereeService;
  }

  @GetMapping
  @Operation(summary = "List all referees", description = "Returns all registered referees.")
  public ResponseEntity<List<RefereeDTO>> getAllReferees() {
    return ResponseEntity.ok(refereeService.getAllReferees());
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get referee by ID", description = "Returns a referee given its ID.")
  public ResponseEntity<RefereeDTO> getRefereeById(@PathVariable Long id) {
    return refereeService
        .getRefereeById(id)
        .map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.notFound().build());
  }

  @PostMapping
  @Operation(summary = "Create a referee", description = "Registers a new referee.")
  public ResponseEntity<RefereeDTO> createReferee(@Valid @RequestBody RefereeDTO dto) {
    return ResponseEntity.status(HttpStatus.CREATED).body(refereeService.registerReferee(dto));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a referee", description = "Updates an existing referee.")
  public ResponseEntity<RefereeDTO> updateReferee(
      @PathVariable Long id, @Valid @RequestBody RefereeDTO dto) {
    return ResponseEntity.ok(refereeService.updateReferee(id, dto));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a referee", description = "Deletes an existing referee.")
  public ResponseEntity<Void> deleteReferee(@PathVariable Long id) {
    refereeService.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
