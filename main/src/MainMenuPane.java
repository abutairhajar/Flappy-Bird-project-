import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class MainMenuPane extends VBox {

    private final Text titleText = new Text("Flappy Bird - Angry Bird");
    private final Text statusText = new Text("Create an account or login to start.");
    private final Button createAccountButton = new Button("Create Account");
    private final Button loginButton = new Button("Login");
    private final Button startGameButton = new Button("Start Game");
    private final Button leaderboardButton = new Button("Leaderboard");
    private final Button exitButton = new Button("Exit");

    public MainMenuPane() {
        setSpacing(18);
        setPadding(new Insets(36, 34, 36, 34));
        setAlignment(Pos.CENTER);
        setPrefWidth(360);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(16,33,69,0.86), rgba(22,67,96,0.88) 55%, rgba(29,111,124,0.88));"
                + "-fx-background-radius: 28;"
                + "-fx-border-color: rgba(132,234,255,0.95);"
                + "-fx-border-width: 2.5;"
                + "-fx-border-radius: 28;"
                + "-fx-effect: dropshadow(gaussian, rgba(7,20,49,0.38), 20, 0.25, 0, 8);");

        titleText.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        titleText.setFill(Color.rgb(255, 244, 187));
        titleText.setStroke(Color.rgb(22, 120, 145));
        titleText.setStrokeWidth(1.8);

        statusText.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 14));
        statusText.setFill(Color.rgb(225, 247, 255));
        statusText.setWrappingWidth(286);

        styleButton(createAccountButton);
        styleButton(loginButton);
        styleButton(startGameButton);
        styleButton(leaderboardButton);
        styleButton(exitButton);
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

    private void styleButton(Button button) {
        button.setPrefWidth(244);
        button.setPrefHeight(46);
        button.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 16));
        button.setStyle(baseButtonStyle("#ffe88f", "#ffb84b", "#17344b"));
        button.setOnMouseEntered(event -> button.setStyle(baseButtonStyle("#fff3bc", "#ffc96a", "#17344b")));
        button.setOnMouseExited(event -> button.setStyle(baseButtonStyle("#ffe88f", "#ffb84b", "#17344b")));
        button.setOnMousePressed(event -> button.setStyle(baseButtonStyle("#ffd86a", "#f49d2d", "#17344b")));
        button.setOnMouseReleased(event -> {
            if (button.isHover()) {
                button.setStyle(baseButtonStyle("#fff3bc", "#ffc96a", "#17344b"));
            } else {
                button.setStyle(baseButtonStyle("#ffe88f", "#ffb84b", "#17344b"));
            }
        });
    }

    private String baseButtonStyle(String top, String bottom, String textColor) {
        return "-fx-background-color: linear-gradient(" + top + ", " + bottom + ");"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: #58d8ff;"
                + "-fx-border-width: 2.2;"
                + "-fx-border-radius: 18;"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.22), 10, 0.18, 0, 3);";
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
    }

    public void showLoggedInState(Player player) {
        statusText.setText("Logged in as " + player.getName() + " (ID: " + player.getIdNumber() + ")");
        startGameButton.setDisable(false);
    }
}
