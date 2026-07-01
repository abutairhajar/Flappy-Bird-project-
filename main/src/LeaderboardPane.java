import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

public class LeaderboardPane extends VBox {

    private final Text titleText = new Text("Leaderboard");
    private final Text leaderboardText = new Text();
    private final Button backButton = new Button("Back to Menu");

    public LeaderboardPane() {
        setSpacing(16);
        setPadding(new Insets(26));
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(520);
        setStyle("-fx-background-color: rgba(248,252,255,0.95);"
                + "-fx-background-radius: 20;"
                + "-fx-border-color: #2d5a80;"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 20;");

        titleText.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, 26));
        titleText.setFill(Color.rgb(35, 75, 120));

        leaderboardText.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        leaderboardText.setFill(Color.rgb(20, 40, 65));

        backButton.setPrefWidth(220);
        backButton.setFont(Font.font("Verdana", FontWeight.BOLD, 15));
        backButton.setStyle("-fx-background-color: linear-gradient(#d8efff, #7dc7ff);"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #295d8b;"
                + "-fx-border-width: 2;"
                + "-fx-border-radius: 14;");

        getChildren().addAll(titleText, leaderboardText, backButton);
    }

    public void updatePlayers(List<Player> players) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%-14s %-10s %-10s %-8s %-8s%n",
                "Name", "ID", "Best", "Wins", "Losses"));
        text.append("------------------------------------------------\n");

        if (players.isEmpty()) {
            text.append("No players yet.");
        } else {
            int limit = Math.min(players.size(), 10);
            for (int i = 0; i < limit; i++) {
                Player player = players.get(i);
                text.append(String.format("%-14s %-10s %-10d %-8d %-8d%n",
                        player.getName(),
                        player.getIdNumber(),
                        player.getHighestScore(),
                        player.getWins(),
                        player.getLosses()));
            }
        }

        leaderboardText.setText(text.toString());
    }

    public Button getBackButton() {
        return backButton;
    }
}
