package menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import player.Player;

public class MainMenuPane extends VBox {

    // =====================================================
    // GAME TITLE
    // =====================================================

    private final Text titleText = new Text("FLAPPY\nBIRD");

    // =====================================================
    // PLAYER NAME INPUT
    // =====================================================

    private final Text statusText = new Text("Create an account or login to start.");

    // =====================================================
    // MENU BUTTONS
    // =====================================================

    private final Button createAccountButton = new Button("Create Account");
    private final Button loginButton = new Button("Login");
    private final Button startGameButton = new Button("Start Game");
    private final Button leaderboardButton = new Button("Leaderboard");
    private final Button exitButton = new Button("Exit");
    private final Text accentText = new Text("\u2605  \u2605  \u2605");

    // =====================================================
    // START SCREEN BACKGROUND
    // =====================================================

    public MainMenuPane() {
        setSpacing(13);
        setPadding(new Insets(20, 26, 24, 26));
        setAlignment(Pos.CENTER);
        setPrefWidth(362);
        setMaxWidth(USE_PREF_SIZE);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(8,35,86,0.80), rgba(7,29,72,0.78) 58%, rgba(6,24,56,0.82));"
                + "-fx-background-radius: 28;"
                + "-fx-border-color: linear-gradient(to bottom, rgba(255,229,140,0.94), rgba(255,191,58,0.92) 58%, rgba(255,156,26,0.9));"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 28;"
                + "-fx-effect: dropshadow(gaussian, rgba(4,16,45,0.30), 20, 0.2, 0, 6);");

        titleText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 41));
        titleText.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 255, 255)),
                new Stop(0.45, Color.rgb(255, 246, 222)),
                new Stop(1, Color.rgb(255, 194, 62))
        ));
        titleText.setStroke(Color.rgb(12, 36, 94));
        titleText.setStrokeWidth(3.4);
        titleText.setTextAlignment(TextAlignment.CENTER);
        titleText.setLineSpacing(-4);
        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(6, 18, 46, 0.54));
        titleShadow.setRadius(20);
        titleShadow.setOffsetY(6);
        titleText.setEffect(titleShadow);

        accentText.setFont(Font.font("Segoe UI Symbol", FontWeight.BLACK, 14));
        accentText.setFill(Color.rgb(255, 203, 55));
        accentText.setStroke(Color.rgb(110, 62, 0, 0.42));
        accentText.setStrokeWidth(0.8);

        statusText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        statusText.setFill(Color.rgb(234, 247, 255));
        statusText.setWrappingWidth(274);
        statusText.setTextAlignment(TextAlignment.CENTER);
        statusText.setOpacity(0.94);

        styleButton(createAccountButton, "#ffd654", "#ff9e11", "#ffffff", "#c46a00", "\u271A");
        styleButton(loginButton, "#43b8ff", "#1178ff", "#ffffff", "#0950b0", "\u27A4");
        styleButton(startGameButton, "#86df27", "#39a811", "#ffffff", "#1d7900", "\u25B6");
        styleButton(leaderboardButton, "#b66cff", "#7431db", "#ffffff", "#5220a7", "\u2605");
        styleButton(exitButton, "#ff6a54", "#dc1f1f", "#ffffff", "#a81616", "\u21A9");
        startGameButton.setDisable(true);

        getChildren().addAll(
                titleText,
                accentText,
                statusText,
                createAccountButton,
                loginButton,
                startGameButton,
                leaderboardButton,
                exitButton
        );
    }

    // =====================================================
    // START BUTTON
    // =====================================================

    private void styleButton(Button button, String top, String bottom, String textColor, String borderColor, String icon) {
        button.setPrefWidth(286);
        button.setPrefHeight(54);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 18));
        Text iconText = new Text(icon);
        iconText.setFont(Font.font("Segoe UI Symbol", FontWeight.BLACK, 22));
        iconText.setFill(Color.rgb(255, 255, 255, 0.96));
        iconText.setStroke(Color.rgb(0, 0, 0, 0.18));
        iconText.setStrokeWidth(0.5);
        button.setGraphic(iconText);
        button.setContentDisplay(ContentDisplay.LEFT);
        button.setGraphicTextGap(16);
        button.setAlignment(Pos.CENTER_LEFT);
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
                + "-fx-background-radius: 19;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.2;"
                + "-fx-border-radius: 19;"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-background-insets: 0;"
                + "-fx-padding: 0 18 0 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.22), 11, 0.18, 0, " + (3 + pressedOffset) + ");";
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

    // =====================================================
    // MENU BUTTONS
    // =====================================================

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

    // =====================================================
    // START SCREEN EVENTS
    // =====================================================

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
