import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class MainMenuPane extends VBox {

    private final Text titleText = new Text("Flappy Bird");
    private final Text statusText = new Text("Create an account or login to start.");
    private final Button createAccountButton = new Button("Create Account");
    private final Button loginButton = new Button("Login");
    private final Button startGameButton = new Button("Start Game");
    private final Button leaderboardButton = new Button("Leaderboard");
    private final Button exitButton = new Button("Exit");

    public MainMenuPane() {
        setSpacing(20);
        setPadding(new Insets(40, 36, 38, 36));
        setAlignment(Pos.CENTER);
        setPrefWidth(430);
        setMaxWidth(USE_PREF_SIZE);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(8,34,84,0.95), rgba(8,28,68,0.94) 62%, rgba(5,20,56,0.96));"
                + "-fx-background-radius: 34;"
                + "-fx-border-color: linear-gradient(to bottom, #ffe08a, #ffbf35 55%, #ff9d1b);"
                + "-fx-border-width: 4;"
                + "-fx-border-radius: 34;"
                + "-fx-effect: dropshadow(gaussian, rgba(5,18,48,0.42), 28, 0.25, 0, 10);");

        titleText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 46));
        titleText.setFill(Color.rgb(255, 249, 234));
        titleText.setStroke(Color.rgb(14, 38, 94));
        titleText.setStrokeWidth(2.6);

        statusText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        statusText.setFill(Color.rgb(234, 247, 255));
        statusText.setWrappingWidth(338);
        statusText.setTextAlignment(TextAlignment.CENTER);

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
        button.setPrefWidth(332);
        button.setPrefHeight(62);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 19));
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
                + "-fx-background-radius: 22;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.6;"
                + "-fx-border-radius: 22;"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-padding: 0 18 0 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.26), 14, 0.2, 0, " + (4 + pressedOffset) + ");";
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
