package pt.ul.fc.css.soccernow.javafx.config;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class ApiConfig {
  public static final String BASE_URL =
      System.getenv().getOrDefault("SOCCERNOW_API_URL", "http://localhost:8080/api");

  public static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

  private static final String DEFAULT_ROLE = "PLAYER";

  private static volatile String authHeader = null;
  private static volatile String currentUser = null;
  private static volatile String currentRole = DEFAULT_ROLE;

  private ApiConfig() {}

  public static String encodeBasicAuth(String username, String password) {
    String token =
        Base64.getEncoder()
            .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    return "Basic " + token;
  }

  public static void setCredentials(
      String loginIdentifier, String displayName, String password, String role) {
    currentUser = displayName != null && !displayName.isBlank() ? displayName : loginIdentifier;
    currentRole = role != null && !role.isBlank() ? role : DEFAULT_ROLE;
    authHeader = encodeBasicAuth(loginIdentifier, password);
  }

  public static void clearCredentials() {
    currentUser = null;
    currentRole = DEFAULT_ROLE;
    authHeader = null;
  }

  public static String getCurrentUser() {
    return currentUser;
  }

  public static String getCurrentRole() {
    return currentRole;
  }

  public static boolean isAdmin() {
    return "ADMIN".equalsIgnoreCase(currentRole);
  }

  public static boolean canManageMatches() {
    return "ADMIN".equalsIgnoreCase(currentRole) || "REFEREE".equalsIgnoreCase(currentRole);
  }

  public static HttpRequest.Builder requestBuilder(String path) {
    HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(BASE_URL + path));
    if (authHeader != null) {
      builder.header("Authorization", authHeader);
    }
    return builder;
  }
}
