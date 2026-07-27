package menu;

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import player.Player;

public class MainMenuPane extends VBox {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    private final Text titleText = new Text("FLAPPY\nBIRD");
    private final Text statusText = new Text("Create an account or login to start.");
    private final Button createAccountButton = new Button("Create Account");
    private final Button loginButton = new Button("Login");
    private final Button startGameButton = new Button("Start Game");
    private final Button leaderboardButton = new Button("Leaderboard");
    private final Button exitButton = new Button("Exit");
    private final Text accentText = new Text("\u2605  \u2605  \u2605");

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Button actions are assigned by GamePane.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    // Builds the main menu screen.
    public MainMenuPane() {
        MainMenuStyle.applyPaneStyle(this);
        MainMenuStyle.styleTitle(titleText);
        MainMenuStyle.styleAccent(accentText);
        MainMenuStyle.styleStatus(statusText);
        MainMenuStyle.styleButton(createAccountButton, "#ffd654", "#ff9e11", "#ffffff", "#c46a00", "\u271A");
        MainMenuStyle.styleButton(loginButton, "#43b8ff", "#1178ff", "#ffffff", "#0950b0", "\u27A4");
        MainMenuStyle.styleButton(startGameButton, "#86df27", "#39a811", "#ffffff", "#1d7900", "\u25B6");
        MainMenuStyle.styleButton(leaderboardButton, "#b66cff", "#7431db", "#ffffff", "#5220a7", "\u2605");
        MainMenuStyle.styleButton(exitButton, "#ff6a54", "#dc1f1f", "#ffffff", "#a81616", "\u21A9");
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

    // Returns the create account button.
    public Button getCreateAccountButton() {
        return createAccountButton;
    }

    // Returns the login button.
    public Button getLoginButton() {
        return loginButton;
    }

    // Returns the start game button.
    public Button getStartGameButton() {
        return startGameButton;
    }

    // Returns the leaderboard button.
    public Button getLeaderboardButton() {
        return leaderboardButton;
    }

    // Returns the exit button.
    public Button getExitButton() {
        return exitButton;
    }

    // Shows the menu state for a player who is not logged in.
    public void showLoggedOutState() {
        statusText.setText("Create an account or login to start.");
        startGameButton.setDisable(true);
        startGameButton.setOpacity(0.76);
    }

    // Shows the menu state for the logged-in player.
    public void showLoggedInState(Player player) {
        statusText.setText("Logged in as " + player.getName() + " (ID: " + player.getIdNumber() + ")");
        startGameButton.setDisable(false);
        startGameButton.setOpacity(1.0);
    }
}
