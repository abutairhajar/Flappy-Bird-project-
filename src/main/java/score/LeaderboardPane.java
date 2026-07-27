package score;

import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import player.Player;

import java.util.List;

public class LeaderboardPane extends VBox {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    private final Text titleText = new Text("Leaderboard");
    private final Text leaderboardText = new Text();
    private final Button backButton = new Button("Back to Menu");

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // The back button action is assigned by GamePane.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    // Builds the leaderboard panel.
    public LeaderboardPane() {
        LeaderboardStyle.applyPaneStyle(this);
        LeaderboardStyle.styleTitle(titleText);
        LeaderboardStyle.styleLeaderboardText(leaderboardText);
        LeaderboardStyle.styleBackButton(backButton);
        getChildren().addAll(titleText, leaderboardText, backButton);
    }

    // Displays the leaderboard sorted by highest score.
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

    // Returns the button used to leave the leaderboard.
    public Button getBackButton() {
        return backButton;
    }
}
