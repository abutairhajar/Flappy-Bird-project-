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
        setSpacing(14);
        setPadding(new Insets(32));
        setAlignment(Pos.CENTER);
        setPrefWidth(320);
        setStyle("-fx-background-color: rgba(255,248,221,0.92);"
                + "-fx-background-radius: 20;"
                + "-fx-border-color: #8a4a00;"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 20;");

        titleText.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, 26));
        titleText.setFill(Color.rgb(174, 32, 35));
        titleText.setStroke(Color.rgb(60, 25, 5));
        titleText.setStrokeWidth(1.4);

        statusText.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        statusText.setFill(Color.rgb(70, 45, 15));
        statusText.setWrappingWidth(250);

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
        button.setPrefWidth(220);
        button.setPrefHeight(42);
        button.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        button.setStyle("-fx-background-color: linear-gradient(#ffe58a, #ffab2e);"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #7a3d00;"
                + "-fx-border-width: 2.5;"
                + "-fx-border-radius: 14;"
                + "-fx-text-fill: #331a00;");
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
