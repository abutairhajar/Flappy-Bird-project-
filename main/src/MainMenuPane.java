import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class MainMenuPane extends VBox {

    private final Text titleText = new Text("FLAPPY\nBIRD");
    private final Text statusText = new Text("Create an account or login to start.");
    private final Button createAccountButton = new Button("Create Account");
    private final Button loginButton = new Button("Login");
    private final Button startGameButton = new Button("Start Game");
    private final Button leaderboardButton = new Button("Leaderboard");
    private final Button exitButton = new Button("Exit");

    public MainMenuPane() {
        setSpacing(16);
        setPadding(new Insets(26, 30, 28, 30));
        setAlignment(Pos.CENTER);
        setPrefWidth(388);
        setMaxWidth(USE_PREF_SIZE);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(9,39,92,0.84), rgba(7,31,74,0.82) 58%, rgba(6,25,58,0.86));"
                + "-fx-background-radius: 30;"
                + "-fx-border-color: linear-gradient(to bottom, rgba(255,229,140,0.96), rgba(255,191,58,0.96) 55%, rgba(255,156,26,0.96));"
                + "-fx-border-width: 3.2;"
                + "-fx-border-radius: 30;"
                + "-fx-effect: dropshadow(gaussian, rgba(4,16,45,0.34), 24, 0.22, 0, 8);");

        titleText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 43));
        titleText.setFill(Color.rgb(255, 247, 235));
        titleText.setStroke(Color.rgb(18, 45, 110));
        titleText.setStrokeWidth(3.1);
        titleText.setTextAlignment(TextAlignment.CENTER);
        titleText.setLineSpacing(0);
        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(8, 22, 54, 0.48));
        titleShadow.setRadius(16);
        titleShadow.setOffsetY(5);
        titleText.setEffect(titleShadow);

        statusText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        statusText.setFill(Color.rgb(234, 247, 255));
        statusText.setWrappingWidth(292);
        statusText.setTextAlignment(TextAlignment.CENTER);
        statusText.setOpacity(0.96);

        styleButton(createAccountButton, "#ffd654", "#ff9e11", "#ffffff", "#c46a00");
        styleButton(loginButton, "#43b8ff", "#1178ff", "#ffffff", "#0950b0");
        styleButton(startGameButton, "#86df27", "#39a811", "#ffffff", "#1d7900");
        styleButton(leaderboardButton, "#b66cff", "#7431db", "#ffffff", "#5220a7");
        styleButton(exitButton, "#ff6a54", "#dc1f1f", "#ffffff", "#a81616");
        startGameButton.setDisable(true);

        getChildren().addAll(
                titleText,
                statusText,
                createAccountButton,
                loginButton,
                startGameButton,
                leaderboardButton,
                exitButton
        );
    }

    private void styleButton(Button button, String top, String bottom, String textColor, String borderColor) {
        button.setPrefWidth(300);
        button.setPrefHeight(56);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 18));
        button.setStyle(baseButtonStyle(top, bottom, textColor, borderColor, 0));
        button.setOnMouseEntered(event -> button.setStyle(baseButtonStyle(lighten(top), lighten(bottom), textColor, borderColor, 0)));
        button.setOnMouseExited(event -> button.setStyle(baseButtonStyle(top, bottom, textColor, borderColor, 0)));
        button.setOnMousePressed(event -> button.setStyle(baseButtonStyle(darken(top), darken(bottom), textColor, borderColor, 1)));
        button.setOnMouseReleased(event -> {
            if (button.isHover()) {
                button.setStyle(baseButtonStyle(lighten(top), lighten(bottom), textColor, borderColor, 0));
            } else {
                button.setStyle(baseButtonStyle(top, bottom, textColor, borderColor, 0));
            }
        });
    }

    private String baseButtonStyle(String top, String bottom, String textColor, String borderColor, int pressedOffset) {
        return "-fx-background-color: linear-gradient(" + top + ", " + bottom + ");"
                + "-fx-background-radius: 20;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.4;"
                + "-fx-border-radius: 20;"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-background-insets: 0;"
                + "-fx-padding: 0 16 0 16;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.22), 12, 0.18, 0, " + (3 + pressedOffset) + ");";
    }

    private String lighten(String color) {
        return switch (color) {
            case "#ffd654" -> "#ffe27f";
            case "#ff9e11" -> "#ffb03f";
            case "#43b8ff" -> "#6bc8ff";
            case "#1178ff" -> "#3791ff";
            case "#86df27" -> "#9ceb43";
            case "#39a811" -> "#52bb27";
            case "#b66cff" -> "#c588ff";
            case "#7431db" -> "#8a4be5";
            case "#ff6a54" -> "#ff8674";
            case "#dc1f1f" -> "#ef3c3c";
            default -> color;
        };
    }

    private String darken(String color) {
        return switch (color) {
            case "#ffd654" -> "#f5c231";
            case "#ff9e11" -> "#f18f00";
            case "#43b8ff" -> "#22a5f3";
            case "#1178ff" -> "#0566e5";
            case "#86df27" -> "#72cb17";
            case "#39a811" -> "#2c9709";
            case "#b66cff" -> "#a455f4";
            case "#7431db" -> "#6422cb";
            case "#ff6a54" -> "#f2523a";
            case "#dc1f1f" -> "#c61515";
            default -> color;
        };
    }

    public Button getCreateAccountButton() {
        return createAccountButton;
    }

    public Button getLoginButton() {
        return loginButton;
    }

    public Button getStartGameButton() {
        return startGameButton;
    }

    public Button getLeaderboardButton() {
        return leaderboardButton;
    }

    public Button getExitButton() {
        return exitButton;
    }

    public void showLoggedOutState() {
        statusText.setText("Create an account or login to start.");
        startGameButton.setDisable(true);
        startGameButton.setOpacity(0.76);
    }

    public void showLoggedInState(Player player) {
        statusText.setText("Logged in as " + player.getName() + " (ID: " + player.getIdNumber() + ")");
        startGameButton.setDisable(false);
        startGameButton.setOpacity(1.0);
    }
}
