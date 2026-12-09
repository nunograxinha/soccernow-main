package pt.ul.fc.css.soccernow;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import pt.ul.fc.css.soccernow.models.User;
import pt.ul.fc.css.soccernow.repositories.UserRepository;

@SpringBootTest
@Transactional
class SecurityRbacTest {

  @Autowired private WebApplicationContext context;
  @Autowired private UserRepository userRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  void playerCanReadApiButCannotMutateResources() throws Exception {
    mockMvc
        .perform(get("/api/players").with(httpBasic("joao.silva@soccernow.io", "pass123")))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            post("/api/players")
                .with(httpBasic("joao.silva@soccernow.io", "pass123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"Hacker\",\"email\":\"h@test.io\",\"password\":\"123456\"}"))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            delete("/api/players/1").with(httpBasic("joao.silva@soccernow.io", "pass123")))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            put("/api/matches/1/status")
                .with(httpBasic("joao.silva@soccernow.io", "pass123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"IN_PROGRESS\"}"))
        .andExpect(status().isForbidden());
  }

  @Test
  void playerUiHidesManagementControlsAndShowsMyTeam() throws Exception {
    mockMvc
        .perform(get("/players").with(httpBasic("joao.silva@soccernow.io", "pass123")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("My Team Only")))
        .andExpect(content().string(not(containsString("+ Register Player"))))
        .andExpect(content().string(not(containsString("openEditPlayerModal"))))
        .andExpect(content().string(not(containsString("Swagger REST API"))));

    mockMvc
        .perform(get("/menu").with(httpBasic("joao.silva@soccernow.io", "pass123")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("My Team")))
        .andExpect(content().string(containsString("Benfica")));
  }

  @Test
  void refereeCanManageMatchStatusButCannotDeletePlayers() throws Exception {
    mockMvc
        .perform(delete("/api/players/1").with(httpBasic("mark.ref@soccernow.io", "ref123")))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(get("/matches").with(httpBasic("mark.ref@soccernow.io", "ref123")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("openStatusModal")))
        .andExpect(content().string(not(containsString("+ Schedule Match"))));
  }

  @Test
  void adminSeesFullManagementControls() throws Exception {
    mockMvc
        .perform(get("/players").with(httpBasic("admin", "admin123")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("+ Register Player")))
        .andExpect(content().string(containsString("openEditPlayerModal")))
        .andExpect(content().string(containsString("Swagger REST API")));
  }

  @Test
  void playerCanChangeOwnPasswordAfterVerifyingCurrentPassword() throws Exception {
    mockMvc
        .perform(
            put("/api/auth/password")
                .with(httpBasic("joao.silva@soccernow.io", "pass123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"wrongpass\",\"newPassword\":\"newpass123\"}"))
        .andExpect(status().isBadRequest());

    mockMvc
        .perform(
            put("/api/auth/password")
                .with(httpBasic("joao.silva@soccernow.io", "pass123"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"pass123\",\"newPassword\":\"newpass123\"}"))
        .andExpect(status().isOk());

    User updated = userRepository.findByEmailIgnoreCase("joao.silva@soccernow.io").orElseThrow();
    assertTrue(passwordEncoder.matches("newpass123", updated.getPassword()));
  }

  @Test
  void sessionAuthenticatedApiMutationRequiresCsrfToken() throws Exception {
    mockMvc
        .perform(
            put("/api/auth/password")
                .with(user("João Silva").roles("PLAYER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"pass123\",\"newPassword\":\"newpass123\"}"))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            put("/api/auth/password")
                .with(user("João Silva").roles("PLAYER"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"pass123\",\"newPassword\":\"newpass123\"}"))
        .andExpect(status().isOk());
  }
}
