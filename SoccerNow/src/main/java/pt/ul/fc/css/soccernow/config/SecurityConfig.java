package pt.ul.fc.css.soccernow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private static final String ROLE_ADMIN = "ADMIN";
  private static final String ROLE_REFEREE = "REFEREE";
  private static final String API_PATTERN = "/api/**";
  private static final String STATISTICS_API_PATTERN = "/api/statistics/**";

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  @SuppressWarnings("java:S4502") // CSRF stays enabled for all cookie/session requests; ignored only for stateless HTTP Basic API clients and dev H2 console.
  public SecurityFilterChain securityFilterChain(HttpSecurity http) {
    http.csrf(
            csrf ->
                csrf.ignoringRequestMatchers("/h2-console/**")
                    .ignoringRequestMatchers(
                        request -> {
                          String authHeader = request.getHeader("Authorization");
                          return authHeader != null && authHeader.startsWith("Basic ");
                        }))
        .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        "/login",
                        "/css/**",
                        "/js/**",
                        "/favicon.svg",
                        "/favicon.ico",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/h2-console/**",
                        "/error")
                    .permitAll()
                    .requestMatchers(HttpMethod.PUT, "/api/auth/password")
                    .authenticated()
                    .requestMatchers(HttpMethod.GET, API_PATTERN)
                    .authenticated()
                    .requestMatchers(
                        HttpMethod.PUT,
                        "/api/matches/*/result",
                        "/api/matches/*/status",
                        "/api/matches/*/cancel")
                    .hasAnyRole(ROLE_ADMIN, ROLE_REFEREE)
                    .requestMatchers(HttpMethod.POST, STATISTICS_API_PATTERN)
                    .hasAnyRole(ROLE_ADMIN, ROLE_REFEREE)
                    .requestMatchers(HttpMethod.PUT, STATISTICS_API_PATTERN)
                    .hasAnyRole(ROLE_ADMIN, ROLE_REFEREE)
                    .requestMatchers(HttpMethod.DELETE, STATISTICS_API_PATTERN)
                    .hasAnyRole(ROLE_ADMIN, ROLE_REFEREE)
                    .requestMatchers(HttpMethod.POST, API_PATTERN)
                    .hasRole(ROLE_ADMIN)
                    .requestMatchers(HttpMethod.PUT, API_PATTERN)
                    .hasRole(ROLE_ADMIN)
                    .requestMatchers(HttpMethod.PATCH, API_PATTERN)
                    .hasRole(ROLE_ADMIN)
                    .requestMatchers(HttpMethod.DELETE, API_PATTERN)
                    .hasRole(ROLE_ADMIN)
                    .anyRequest()
                    .authenticated())
        .formLogin(
            form ->
                form.loginPage("/login")
                    .defaultSuccessUrl("/menu", true)
                    .failureUrl("/login?error")
                    .permitAll())
        .logout(
            logout ->
                logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID")
                    .permitAll())
        .httpBasic(Customizer.withDefaults());

    return http.build();
  }
}
