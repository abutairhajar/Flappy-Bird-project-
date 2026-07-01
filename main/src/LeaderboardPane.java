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
        setSpacing(18);
        setPadding(new Insets(28));
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(520);
        setStyle("-fx-background-color: linear-gradient(to bottom, rgba(255,255,255,0.97), rgba(222,243,255,0.95));"
                + "-fx-background-radius: 22;"
                + "-fx-border-color: #2d6f9e;"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 22;");

        titleText.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, 28));
        titleText.setFill(Color.rgb(28, 103, 159));

        leaderboardText.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        leaderboardText.setFill(Color.rgb(20, 58, 88));
        leaderboardText.setWrappingWidth(430);

        backButton.setPrefWidth(220);
        backButton.setFont(Font.font("Verdana", FontWeight.BOLD, 15));
        backButton.setStyle("-fx-background-color: linear-gradient(#e7f6ff, #8dd4ff);"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: #296897;"
                + "-fx-border-width: 2;"
                + "-fx-border-radius: 16;");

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
