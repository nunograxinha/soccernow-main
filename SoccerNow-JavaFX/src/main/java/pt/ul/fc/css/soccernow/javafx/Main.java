package pt.ul.fc.css.soccernow.javafx;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.json.JSONArray;
import org.json.JSONObject;
import pt.ul.fc.css.soccernow.javafx.config.ApiConfig;
import pt.ul.fc.css.soccernow.javafx.view.ChampionshipListView;
import pt.ul.fc.css.soccernow.javafx.view.ChampionshipRegisterView;
import pt.ul.fc.css.soccernow.javafx.view.MatchListView;
import pt.ul.fc.css.soccernow.javafx.view.MatchRegisterView;
import pt.ul.fc.css.soccernow.javafx.view.TeamListView;
import pt.ul.fc.css.soccernow.javafx.view.TeamRegisterView;
import pt.ul.fc.css.soccernow.javafx.view.UserListView;
import pt.ul.fc.css.soccernow.javafx.view.UserRegisterView;

public class Main extends Application {

  private static final String FONT_FAMILY = "Segoe UI";
  private static final String ERROR_LABEL_STYLE = "-fx-text-fill: #dc2626; -fx-font-size: 12px;";
  private static final String SECONDARY_BTN_CLASS = "button-secondary";

  private static final double DEFAULT_WIDTH = 960;
  private static final double DEFAULT_HEIGHT = 640;

  public static Scene themedScene(Parent root, double width, double height) {
    Scene scene = new Scene(root, width, height);
    URL css = Main.class.getResource("/css/theme.css");
    if (css != null) {
      scene.getStylesheets().add(css.toExternalForm());
    }
    return scene;
  }

  public static void setContent(Stage stage, Parent root) {
    Scene current = stage.getScene();
    if (current == null) {
      stage.setScene(themedScene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT));
      stage.setMinWidth(680);
      stage.setMinHeight(500);
    } else {
      current.setRoot(root);
    }
  }

  public static void showMenu(Stage stage) {
    Label pill = new Label("FUTSAL OPERATIONS HUB");
    pill.setStyle(
        "-fx-background-color: #edf7f1; -fx-text-fill: #176b55; -fx-padding: 4 12; -fx-background-radius: 20; -fx-font-size: 11px; -fx-font-weight: bold;");

    Label title = new Label("SoccerNow Desktop");
    title.setFont(Font.font(FONT_FAMILY, FontWeight.EXTRA_BOLD, 28));
    title.setStyle("-fx-text-fill: #0f172a;");

    String who =
        ApiConfig.getCurrentUser() != null
            ? "Signed in as " + ApiConfig.getCurrentUser() + " • " + ApiConfig.getCurrentRole()
            : "Management Console";
    Label subtitle = new Label(who);
    subtitle.setFont(Font.font(FONT_FAMILY, 14));
    subtitle.setStyle("-fx-text-fill: #64748b;");

    VBox header = new VBox(6, pill, title, subtitle);
    header.setAlignment(Pos.CENTER);

    Button btnCreateMatch = new Button("+ Schedule Match");
    Button btnListMatches = new Button("Browse Matches");
    btnListMatches.getStyleClass().add(SECONDARY_BTN_CLASS);

    Button btnRegisterTeam = new Button("+ Register Team");
    Button btnListTeams = new Button("Browse Teams");
    btnListTeams.getStyleClass().add(SECONDARY_BTN_CLASS);

    Button btnCreateChampionship = new Button("+ Create Championship");
    Button btnListChampionships = new Button("Browse Championships");
    btnListChampionships.getStyleClass().add(SECONDARY_BTN_CLASS);

    Button btnRegisterUser = new Button("+ Register User");
    Button btnListUsers = new Button("Browse Users");
    btnListUsers.getStyleClass().add(SECONDARY_BTN_CLASS);

    Button btnLogout = new Button("Sign Out");
    btnLogout.getStyleClass().add("button-danger");
    btnLogout.setMinWidth(160);

    for (Button btn :
        new Button[] {
          btnRegisterUser,
          btnListUsers,
          btnRegisterTeam,
          btnListTeams,
          btnCreateMatch,
          btnListMatches,
          btnCreateChampionship,
          btnListChampionships
        }) {
      btn.setMinWidth(210);
      btn.setPrefHeight(40);
    }

    btnRegisterUser.setOnAction(e -> new UserRegisterView().show(stage));
    btnListUsers.setOnAction(e -> new UserListView().show(stage));
    btnRegisterTeam.setOnAction(e -> new TeamRegisterView().show(stage));
    btnListTeams.setOnAction(e -> new TeamListView().show(stage));
    btnCreateMatch.setOnAction(e -> new MatchRegisterView().show(stage));
    btnListMatches.setOnAction(e -> new MatchListView().show(stage));
    btnCreateChampionship.setOnAction(e -> new ChampionshipRegisterView().show(stage));
    btnListChampionships.setOnAction(e -> new ChampionshipListView().show(stage));
    btnLogout.setOnAction(
        e -> {
          ApiConfig.clearCredentials();
          showLogin(stage);
        });

    GridPane grid = new GridPane();
    grid.setHgap(16);
    grid.setVgap(14);
    grid.setAlignment(Pos.CENTER);
    if (ApiConfig.isAdmin()) {
      grid.add(btnCreateMatch, 0, 0);
      grid.add(btnListMatches, 1, 0);
      grid.add(btnRegisterTeam, 0, 1);
      grid.add(btnListTeams, 1, 1);
      grid.add(btnCreateChampionship, 0, 2);
      grid.add(btnListChampionships, 1, 2);
      grid.add(btnRegisterUser, 0, 3);
      grid.add(btnListUsers, 1, 3);
    } else {
      grid.add(btnListMatches, 0, 0);
      grid.add(btnListTeams, 1, 0);
      grid.add(btnListChampionships, 0, 1);
      grid.add(btnListUsers, 1, 1);
    }

    VBox card = new VBox(26, header, grid, btnLogout);
    card.getStyleClass().add("card-pane");
    card.setAlignment(Pos.CENTER);
    card.setPadding(new Insets(36, 40, 36, 40));
    card.setMaxWidth(520);

    StackPane wrapper = new StackPane(card);
    wrapper.getStyleClass().add("hero-bg");
    wrapper.setPadding(new Insets(32));

    stage.setTitle("SoccerNow — Desktop Hub");
    setContent(stage, wrapper);
  }

  public static void showLogin(Stage stage) {
    Label badge = new Label("SOCCERNOW");
    badge.setStyle(
        "-fx-background-color: #edf7f1; -fx-text-fill: #176b55; -fx-padding: 4 12; -fx-background-radius: 20; -fx-font-size: 11px; -fx-font-weight: bold;");

    Label title = new Label("Welcome Back");
    title.setFont(Font.font(FONT_FAMILY, FontWeight.EXTRA_BOLD, 26));
    title.setStyle("-fx-text-fill: #0f172a;");

    Label subtitle = new Label("Sign in to the Futsal Desktop Console");
    subtitle.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");

    TextField txtUser = new TextField();
    txtUser.setPromptText("Username or Email (e.g. admin)");

    PasswordField txtPass = new PasswordField();
    txtPass.setPromptText("Password (e.g. admin123)");

    Label lblStatus = new Label();
    lblStatus.setStyle(ERROR_LABEL_STYLE);

    Button btnLogin = new Button("Sign In to Console");
    btnLogin.setMaxWidth(Double.MAX_VALUE);
    btnLogin.setPrefHeight(40);

    Button btnDemoAdmin = new Button("Demo: Admin");
    btnDemoAdmin.getStyleClass().add(SECONDARY_BTN_CLASS);
    btnDemoAdmin.setOnAction(
        e -> {
          txtUser.setText("admin");
          txtPass.setText("admin123");
        });

    Button btnDemoRef = new Button("Demo: Referee");
    btnDemoRef.getStyleClass().add(SECONDARY_BTN_CLASS);
    btnDemoRef.setOnAction(
        e -> {
          txtUser.setText("mark.ref@soccernow.io");
          txtPass.setText("ref123");
        });

    HBox demoRow = new HBox(10, btnDemoAdmin, btnDemoRef);
    demoRow.setAlignment(Pos.CENTER);

    btnLogin.setOnAction(
        e -> {
          String username = txtUser.getText().trim();
          String password = txtPass.getText();
          if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setText("Please fill in both fields.");
            return;
          }

          btnLogin.setDisable(true);
          lblStatus.setStyle("-fx-text-fill: #059669; -fx-font-size: 12px;");
          lblStatus.setText("Authenticating...");

          HttpRequest request =
              HttpRequest.newBuilder()
                  .uri(URI.create(ApiConfig.BASE_URL + "/auth/me"))
                  .header("Authorization", ApiConfig.encodeBasicAuth(username, password))
                  .GET()
                  .build();

          ApiConfig.HTTP_CLIENT
              .sendAsync(request, HttpResponse.BodyHandlers.ofString())
              .thenAccept(
                  resp ->
                      Platform.runLater(
                          () -> {
                            btnLogin.setDisable(false);
                            if (resp.statusCode() == 200) {
                              String displayName = username;
                              String role = "PLAYER";
                              try {
                                JSONObject me = new JSONObject(resp.body());
                                displayName = me.optString("username", username);
                                JSONArray roles = me.optJSONArray("roles");
                                if (roles != null && !roles.isEmpty()) {
                                  role = roles.getString(0).replace("ROLE_", "");
                                }
                              } catch (Exception ignored) {
                                // Fallback to login identifier and PLAYER role
                              }
                              ApiConfig.setCredentials(username, displayName, password, role);
                              showMenu(stage);
                            } else if (resp.statusCode() == 401 || resp.statusCode() == 403) {
                              lblStatus.setStyle(ERROR_LABEL_STYLE);
                              lblStatus.setText("Invalid username or password.");
                            } else {
                              lblStatus.setStyle(ERROR_LABEL_STYLE);
                              lblStatus.setText("Unexpected response: HTTP " + resp.statusCode());
                            }
                          }))
              .exceptionally(
                  ex -> {
                    Platform.runLater(
                        () -> {
                          btnLogin.setDisable(false);
                          lblStatus.setStyle(ERROR_LABEL_STYLE);
                          lblStatus.setText("Cannot reach backend at " + ApiConfig.BASE_URL);
                        });
                    return null;
                  });
        });

    VBox card =
        new VBox(14, badge, title, subtitle, txtUser, txtPass, btnLogin, demoRow, lblStatus);
    card.getStyleClass().add("card-pane");
    card.setAlignment(Pos.CENTER);
    card.setPadding(new Insets(36));
    card.setMaxWidth(400);

    StackPane wrapper = new StackPane(card);
    wrapper.getStyleClass().add("hero-bg");
    wrapper.setPadding(new Insets(32));

    stage.setTitle("SoccerNow — Sign In");
    setContent(stage, wrapper);
  }

  @Override
  public void start(Stage primaryStage) {
    URL iconUrl = Main.class.getResource("/icons/app-icon.png");
    if (iconUrl != null) {
      primaryStage.getIcons().add(new Image(iconUrl.toExternalForm()));
    }
    showLogin(primaryStage);
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
