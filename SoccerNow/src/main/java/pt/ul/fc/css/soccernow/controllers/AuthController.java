package pt.ul.fc.css.soccernow.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pt.ul.fc.css.soccernow.dtos.ChangePasswordRequest;
import pt.ul.fc.css.soccernow.models.User;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Current authenticated user information and password management")
public class AuthController {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @GetMapping("/me")
  @Operation(
      summary = "Get current authenticated user",
      description = "Verifies credentials and returns the authenticated username and roles.")
  public ResponseEntity<Map<String, Object>> currentUser(Authentication authentication) {
    List<String> roles =
        authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    return ResponseEntity.ok(
        Map.of("username", authentication.getName(), "roles", roles));
  }

  @PutMapping("/password")
  @Operation(
      summary = "Change own password",
      description = "Allows the currently authenticated user to change their own password after verifying the current password.")
  public ResponseEntity<Map<String, String>> changePassword(
      Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
    User user =
        userRepository
            .findByUsernameIgnoreCase(authentication.getName())
            .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));

    if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
      throw new IllegalArgumentException("Current password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(request.newPassword()));
    userRepository.save(user);
    return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
  }
}
