package pt.ul.fc.css.soccernow.javafx.view;

import java.net.URL;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.image.Image;
import javafx.scene.text.Text;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import pt.ul.fc.css.soccernow.javafx.Main;

final class UiComponents {

  private UiComponents() {}

  static VBox pageBanner(String titleText, String subtitleText) {
    Label title = new Label(titleText);
    title.getStyleClass().add("page-banner-title");
    Label subtitle = new Label(subtitleText);
    subtitle.getStyleClass().add("page-banner-sub");
    VBox banner = new VBox(3, title, subtitle);
    banner.getStyleClass().add("page-banner");
    return banner;
  }

  static VBox sectionCard(String titleText, Node body) {
    Label title = new Label(titleText);
    title.getStyleClass().add("section-title");
    VBox card = new VBox(10, title, body);
    card.getStyleClass().add("section-card");
    return card;
  }

  static VBox labeledField(String labelText, Node field) {
    Label lbl = new Label(labelText);
    lbl.getStyleClass().add("field-label");
    return new VBox(5, lbl, field);
  }

  static GridPane twoColumnGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(16);
    grid.setVgap(12);
    ColumnConstraints c1 = new ColumnConstraints();
    c1.setPercentWidth(50);
    ColumnConstraints c2 = new ColumnConstraints();
    c2.setPercentWidth(50);
    grid.getColumnConstraints().addAll(c1, c2);
    return grid;
  }

  static Label errorLabel() {
    Label lbl = new Label();
    lbl.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 12px;");
    lbl.setWrapText(true);
    return lbl;
  }

  static ScrollPane scrollable(Node content) {
    ScrollPane scrollPane = new ScrollPane(content);
    scrollPane.setFitToWidth(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
    return scrollPane;
  }

  static HBox footerBar(Node leftNode, Button... rightButtons) {
    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);
    HBox footer = new HBox(12);
    if (leftNode != null) {
      footer.getChildren().add(leftNode);
    }
    footer.getChildren().add(spacer);
    footer.getChildren().addAll(rightButtons);
    footer.setAlignment(Pos.CENTER_LEFT);
    footer.getStyleClass().add("footer-bar");
    return footer;
  }

  static BorderPane pageShell(
      String title, String subtitle, Node centerContent, HBox footer) {
    BorderPane root = new BorderPane();
    root.setTop(pageBanner(title, subtitle));
    root.setCenter(centerContent);
    root.setBottom(footer);
    return root;
  }

  static VBox paddedContent(Node... children) {
    VBox box = new VBox(14, children);
    box.setPadding(new Insets(18, 22, 18, 22));
    return box;
  }

  static void styleDialog(Dialog<?> dialog) {
    DialogPane pane = dialog.getDialogPane();
    URL css = Main.class.getResource("/css/theme.css");
    if (css != null) {
      pane.getStylesheets().add(css.toExternalForm());
    }
    pane.setStyle("-fx-background-color: #ffffff; -fx-padding: 16;");
    Node cancelBtn = pane.lookupButton(ButtonType.CANCEL);
    if (cancelBtn != null) {
      cancelBtn.getStyleClass().add("button-secondary");
    }
    dialog.setOnShowing(
        e -> {
          Node buttonBarNode = pane.lookup(".button-bar");
          if (buttonBarNode instanceof ButtonBar buttonBar) {
            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_MAC_OS);
          }
        });
    if (pane.getScene() != null && pane.getScene().getWindow() instanceof Stage dialogStage) {
      URL iconUrl = Main.class.getResource("/icons/app-icon.png");
      if (iconUrl != null) {
        dialogStage.getIcons().add(new Image(iconUrl.toExternalForm()));
      }
    }
  }

  static void showAlert(Alert.AlertType type, String message) {
    boolean isError = type == Alert.AlertType.ERROR;
    Alert alert = new Alert(type, message, ButtonType.OK);
    alert.setTitle(isError ? "SoccerNow — Error" : "SoccerNow — Success");
    alert.setHeaderText(null);
    alert.setGraphic(alertBadge(isError));
    styleDialog(alert);
    alert.showAndWait();
  }

  static boolean confirmDelete(String entityType, String entityName) {
    ButtonType deleteBtn = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);
    String target =
        entityName != null && !entityName.isBlank()
            ? entityType + " \"" + entityName + "\""
            : "this " + entityType;
    Alert alert =
        new Alert(
            Alert.AlertType.CONFIRMATION,
            "Are you sure you want to delete " + target + "? This action cannot be undone.",
            ButtonType.CANCEL,
            deleteBtn);
    alert.setTitle("SoccerNow — Confirm Delete");
    alert.setHeaderText(null);
    alert.setGraphic(alertBadge(true));
    styleDialog(alert);
    Node deleteNode = alert.getDialogPane().lookupButton(deleteBtn);
    if (deleteNode != null) {
      deleteNode.getStyleClass().add("button-danger");
    }
    return alert.showAndWait().orElse(ButtonType.CANCEL) == deleteBtn;
  }

  private static StackPane alertBadge(boolean isError) {
    Circle bg = new Circle(18, Color.web(isError ? "#fef2f2" : "#edf7f1"));
    bg.setStroke(Color.web(isError ? "#fecaca" : "#bfe0d0"));
    bg.setStrokeWidth(1.5);
    Label symbol = new Label(isError ? "!" : "\u2713");
    symbol.setStyle(
        "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: "
            + (isError ? "#dc2626;" : "#176b55;"));
    return new StackPane(bg, symbol);
  }

  static <S> void enableTextWrap(TableColumn<S, String> column) {
    column.setCellFactory(
        col ->
            new TableCell<>() {
              private final Text text = new Text();

              {
                text.wrappingWidthProperty().bind(col.widthProperty().subtract(20));
                text.getStyleClass().add("text");
              }

              @Override
              protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                  setGraphic(null);
                  setText(null);
                } else {
                  text.setText(item);
                  setGraphic(text);
                }
              }
            });
  }
}
