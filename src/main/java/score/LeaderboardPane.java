package score;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import player.Player;

import java.util.List;

public class LeaderboardPane extends VBox {

    private static final String BACK_BUTTON_STYLE = "-fx-background-color: linear-gradient(#fff1a7, #ffc55a);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: #57d8ff;"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 18;"
            + "-fx-text-fill: #17344b;";
    private static final String BACK_BUTTON_HOVER_STYLE = "-fx-background-color: linear-gradient(#fff7c8, #ffd37a);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: #57d8ff;"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 18;"
            + "-fx-text-fill: #17344b;";

    // =====================================================
    // LEADERBOARD
    // =====================================================

    private final Text titleText = new Text("Leaderboard");
    private final Text leaderboardText = new Text();
    private final Button backButton = new Button("Back to Menu");

    // =====================================================
    // LEADERBOARD SCREEN
    // =====================================================

    public LeaderboardPane() {
        setSpacing(18);
        setPadding(new Insets(28, 32, 28, 32));
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(552);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(11,34,70,0.9), rgba(28,79,122,0.92), rgba(41,119,139,0.92));"
                + "-fx-background-radius: 24;"
                + "-fx-border-color: rgba(134,235,255,0.95);"
                + "-fx-border-width: 2.6;"
                + "-fx-border-radius: 24;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.34), 18, 0.18, 0, 8);");

        titleText.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        titleText.setFill(Color.rgb(255, 241, 190));

        leaderboardText.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        leaderboardText.setFill(Color.rgb(231, 248, 255));
        leaderboardText.setWrappingWidth(466);

        backButton.setPrefWidth(220);
        backButton.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 15));
        backButton.setStyle(BACK_BUTTON_STYLE);
        backButton.setOnMouseEntered(event -> backButton.setStyle(BACK_BUTTON_HOVER_STYLE));
        backButton.setOnMouseExited(event -> backButton.setStyle(BACK_BUTTON_STYLE));

        getChildren().addAll(titleText, leaderboardText, backButton);
    }

    // =====================================================
    // BEST SCORE
    // =====================================================

    public void updatePlayers(List<Player> players) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%-18s %-14s %-10s%n",
                "Name", "ID", "Best Score"));
        text.append("--------------------------------------------\n");

        if (players.isEmpty()) {
            text.append("No players yet.");
        } else {
            int limit = Math.min(players.size(), 10);
            for (int i = 0; i < limit; i++) {
                Player player = players.get(i);
                text.append(String.format("%-18s %-14s %-10d%n",
                        player.getName(),
                        player.getIdNumber(),
                        player.getHighestScore()));
            }
        }

        leaderboardText.setText(text.toString());
    }

    // =====================================================
    // MENU BUTTONS
    // =====================================================

    public Button getBackButton() {
        return backButton;
    }
}
