package pt.ul.fc.css.soccernow.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.soccernow.models.Admin;
import pt.ul.fc.css.soccernow.models.Referee;
import pt.ul.fc.css.soccernow.models.User;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  public CustomUserDetailsService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
    User user =
        userRepository
            .findByUsernameIgnoreCase(identifier)
            .or(() -> userRepository.findByEmailIgnoreCase(identifier))
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + identifier));

    String role = resolveRole(user);

    return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
        .password(user.getPassword())
        .roles(role)
        .build();
  }

  private String resolveRole(User user) {
    if (user instanceof Admin) {
      return "ADMIN";
    }
    if (user instanceof Referee) {
      return "REFEREE";
    }
    return "PLAYER";
  }
}
