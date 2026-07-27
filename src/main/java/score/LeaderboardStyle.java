package score;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public final class LeaderboardStyle {

    // =====================================================
    // UI CREATION
    // =====================================================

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

    // Prevents creating utility class instances.
    private LeaderboardStyle() {
    }

    // Applies the visual design to the leaderboard pane.
    public static void applyPaneStyle(LeaderboardPane leaderboardPane) {
        leaderboardPane.setSpacing(18);
        leaderboardPane.setPadding(new Insets(28, 32, 28, 32));
        leaderboardPane.setAlignment(Pos.TOP_CENTER);
        leaderboardPane.setPrefWidth(552);
        leaderboardPane.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(11,34,70,0.9), rgba(28,79,122,0.92), rgba(41,119,139,0.92));"
                + "-fx-background-radius: 24;"
                + "-fx-border-color: rgba(134,235,255,0.95);"
                + "-fx-border-width: 2.6;"
                + "-fx-border-radius: 24;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.34), 18, 0.18, 0, 8);");
    }

    // Applies the visual design to the leaderboard title.
    public static void styleTitle(Text titleText) {
        titleText.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 30));
        titleText.setFill(Color.rgb(255, 241, 190));
    }

    // Applies the visual design to the leaderboard rows.
    public static void styleLeaderboardText(Text leaderboardText) {
        leaderboardText.setFont(Font.font("Consolas", FontWeight.BOLD, 16));
        leaderboardText.setFill(Color.rgb(231, 248, 255));
        leaderboardText.setWrappingWidth(466);
    }

    // Applies the visual design and hover behavior to the back button.
    public static void styleBackButton(Button backButton) {
        backButton.setPrefWidth(220);
        backButton.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 15));
        backButton.setStyle(BACK_BUTTON_STYLE);
        backButton.setOnMouseEntered(event -> backButton.setStyle(BACK_BUTTON_HOVER_STYLE));
        backButton.setOnMouseExited(event -> backButton.setStyle(BACK_BUTTON_STYLE));
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Mouse hover events are attached by styleBackButton.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains no gameplay logic.
}
