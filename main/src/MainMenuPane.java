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
        setSpacing(16);
        setPadding(new Insets(34));
        setAlignment(Pos.CENTER);
        setPrefWidth(340);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(255,255,255,0.96), rgba(240,251,255,0.95));"
                + "-fx-background-radius: 24;"
                + "-fx-border-color: rgba(50,140,198,0.95);"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 24;");

        titleText.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, 28));
        titleText.setFill(Color.rgb(226, 67, 54));
        titleText.setStroke(Color.rgb(40, 93, 138));
        titleText.setStrokeWidth(1.6);

        statusText.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        statusText.setFill(Color.rgb(56, 78, 102));
        statusText.setWrappingWidth(270);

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
        button.setPrefWidth(234);
        button.setPrefHeight(44);
        button.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        button.setStyle("-fx-background-color: linear-gradient(#fff4af, #ffce55);"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: #2f89bf;"
                + "-fx-border-width: 2.4;"
                + "-fx-border-radius: 16;"
                + "-fx-text-fill: #24435b;");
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
