package gameplay;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class GameHudView {

    // =====================================================
    // UI CREATION
    // =====================================================

    private final Rectangle hudPanel = new Rectangle(18, 18, 304, 148);
    private final Rectangle hudDivider = new Rectangle(38, 92, 264, 2.3);
    private final Text scoreIconText = GameTextFactory.createHudIcon("\uD83C\uDFC6", 24, Color.rgb(255, 200, 54));
    private final Text playerIconText = GameTextFactory.createHudIcon("\uD83D\uDC64", 24, Color.rgb(255, 101, 88));
    private final Text scoreText = GameTextFactory.createText("SCORE\n0", 24, Color.rgb(255, 208, 62));
    private final Text playerText = GameTextFactory.createText("PLAYER\nNONE", 18, Color.rgb(244, 248, 255));

    // Builds the HUD view with the same visual defaults.
    public GameHudView() {
        hudPanel.setArcWidth(34);
        hudPanel.setArcHeight(34);
        hudPanel.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(6, 41, 98, 0.9)),
                new Stop(0.58, Color.rgb(9, 33, 78, 0.9)),
                new Stop(1, Color.rgb(5, 24, 60, 0.92))
        ));
        hudPanel.setStroke(Color.rgb(72, 210, 255, 0.94));
        hudPanel.setStrokeWidth(2.6);

        hudDivider.setArcWidth(4);
        hudDivider.setArcHeight(4);
        hudDivider.setFill(Color.rgb(74, 187, 255, 0.54));

        scoreIconText.setLayoutX(42);
        scoreIconText.setLayoutY(61);
        playerIconText.setLayoutX(44);
        playerIconText.setLayoutY(126);
        scoreText.setLayoutX(96);
        scoreText.setLayoutY(55);
        playerText.setLayoutX(96);
        playerText.setLayoutY(122);
    }

    // Adds the HUD nodes to the game pane.
    public void addTo(Pane pane) {
        pane.getChildren().addAll(hudPanel, hudDivider, scoreIconText, playerIconText, scoreText, playerText);
    }

    // Configures the compact player card used on the menu.
    public void configureMenuPlayerCard() {
        hudPanel.setX(18);
        hudPanel.setY(18);
        hudPanel.setWidth(246);
        hudPanel.setHeight(82);
        hudPanel.setVisible(true);
        hudDivider.setVisible(false);
        hudPanel.setArcWidth(28);
        hudPanel.setArcHeight(28);
        hudPanel.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(8, 34, 84, 0.94)),
                new Stop(0.6, Color.rgb(8, 29, 74, 0.94)),
                new Stop(1, Color.rgb(5, 21, 55, 0.95))
        ));
        hudPanel.setStroke(Color.rgb(90, 221, 255, 0.92));
        hudPanel.setStrokeWidth(2.3);

        scoreIconText.setVisible(false);
        scoreText.setVisible(false);

        playerIconText.setText("\uD83D\uDC64");
        playerIconText.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 22));
        playerIconText.setLayoutX(34);
        playerIconText.setLayoutY(67);
        playerIconText.setFill(Color.rgb(96, 206, 255));
        playerIconText.setVisible(true);

        playerText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 19));
        playerText.setLayoutX(76);
        playerText.setLayoutY(67);
        playerText.setFill(Color.rgb(255, 228, 103));
        playerText.setStroke(Color.rgb(8, 24, 48, 0.62));
        playerText.setStrokeWidth(1.0);
        playerText.setVisible(true);
    }

    // Configures the gameplay HUD with score and player labels.
    public void configureGameplayHud() {
        hudPanel.setX(18);
        hudPanel.setY(18);
        hudPanel.setWidth(304);
        hudPanel.setHeight(148);
        hudPanel.setVisible(true);
        hudDivider.setVisible(true);

        scoreIconText.setText("\uD83C\uDFC6");
        scoreIconText.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 24));
        scoreIconText.setLayoutX(42);
        scoreIconText.setLayoutY(61);
        scoreIconText.setVisible(true);

        playerIconText.setText("\uD83D\uDC64");
        playerIconText.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 24));
        playerIconText.setLayoutX(44);
        playerIconText.setLayoutY(126);
        playerIconText.setVisible(true);

        scoreText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 24));
        scoreText.setLayoutX(96);
        scoreText.setLayoutY(55);
        scoreText.setFill(Color.rgb(255, 208, 62));
        scoreText.setStroke(Color.rgb(10, 24, 44, 0.72));
        scoreText.setStrokeWidth(1.9);
        scoreText.setVisible(true);

        playerText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 18));
        playerText.setLayoutX(96);
        playerText.setLayoutY(122);
        playerText.setFill(Color.rgb(244, 248, 255));
        playerText.setStroke(Color.rgb(10, 24, 44, 0.56));
        playerText.setStrokeWidth(1.0);
        playerText.setVisible(true);
    }

    // Shows or hides every HUD node.
    public void setVisible(boolean visible) {
        hudPanel.setVisible(visible);
        hudDivider.setVisible(visible);
        scoreIconText.setVisible(visible);
        playerIconText.setVisible(visible);
        scoreText.setVisible(visible);
        playerText.setVisible(visible);
    }

    // Moves the HUD nodes above gameplay objects.
    public void toFront() {
        hudPanel.toFront();
        hudDivider.toFront();
        scoreIconText.toFront();
        playerIconText.toFront();
        scoreText.toFront();
        playerText.toFront();
    }

    // Updates the current score label.
    public void setScore(int score) {
        scoreText.setText("SCORE\n" + score);
    }

    // Updates the current player label.
    public void setPlayerName(String playerName) {
        playerText.setText("PLAYER\n" + playerName);
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // This view has no direct input handlers.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains display updates only.
}
