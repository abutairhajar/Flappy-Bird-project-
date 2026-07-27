package gameplay;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class GameOverView {

    // =====================================================
    // UI CREATION
    // =====================================================

    private final Rectangle gameOverOverlay;
    private final Rectangle gameOverPanel = new Rectangle(248, 120, 504, 408);
    private final Text messageText = GameTextFactory.createText("", 54, Color.rgb(21, 39, 84));
    private final Text subMessageText = GameTextFactory.createText("", 18, Color.rgb(228, 246, 255));
    private final Text gameOverScoreText = GameTextFactory.createText("SCORE\n0", 34, Color.rgb(18, 44, 92));
    private final Text highScoreText = GameTextFactory.createText("BEST SCORE\n0", 30, Color.rgb(18, 44, 92));
    private final Text restartText = GameTextFactory.createText("PRESS R TO RESTART", 22, Color.rgb(88, 60, 28));
    private final Text menuText = GameTextFactory.createText("PRESS M FOR MAIN MENU", 22, Color.rgb(88, 60, 28));

    // Builds the game-over overlay and its text nodes.
    public GameOverView(int width, int height) {
        gameOverOverlay = new Rectangle(0, 0, width, height);
        gameOverOverlay.setFill(Color.rgb(9, 18, 44, 0.28));

        gameOverPanel.setArcWidth(40);
        gameOverPanel.setArcHeight(40);
        gameOverPanel.setFill(Color.rgb(255, 245, 221, 0.98));
        gameOverPanel.setStroke(Color.rgb(243, 170, 56, 0.98));
        gameOverPanel.setStrokeWidth(4.0);

        messageText.setWrappingWidth(440);
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageText.setLayoutX(280);
        messageText.setLayoutY(184);

        subMessageText.setVisible(false);

        placeText(gameOverScoreText, 320, 278, 360);
        placeText(highScoreText, 320, 372, 360);
        placeText(restartText, 300, 470, 400);
        placeText(menuText, 300, 510, 400);
    }

    // Places centered game-over text at the requested coordinates.
    private void placeText(Text text, double x, double y, double width) {
        text.setWrappingWidth(width);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setLayoutX(x);
        text.setLayoutY(y);
    }

    // Adds the game-over nodes to the game pane.
    public void addTo(Pane pane) {
        pane.getChildren().addAll(gameOverOverlay, gameOverPanel, messageText, subMessageText,
                gameOverScoreText, highScoreText, restartText, menuText);
    }

    // Shows the finished-game score and best score.
    public void show(int score, int bestScore) {
        gameOverOverlay.setVisible(true);
        gameOverPanel.setVisible(true);

        messageText.setText("GAME OVER");
        messageText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 56));
        messageText.setWrappingWidth(440);
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageText.setLayoutX(280);
        messageText.setLayoutY(184);
        messageText.setFill(Color.rgb(30, 44, 88));
        messageText.setStroke(Color.rgb(255, 255, 255, 0.42));
        messageText.setStrokeWidth(1.3);
        messageText.setVisible(true);

        gameOverScoreText.setText("SCORE\n" + score);
        gameOverScoreText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 34));
        gameOverScoreText.setWrappingWidth(360);
        gameOverScoreText.setTextAlignment(TextAlignment.CENTER);
        gameOverScoreText.setLayoutX(320);
        gameOverScoreText.setLayoutY(278);
        gameOverScoreText.setFill(Color.rgb(18, 44, 92));
        gameOverScoreText.setStroke(Color.rgb(255, 255, 255, 0.3));
        gameOverScoreText.setStrokeWidth(1.3);

        highScoreText.setText("BEST SCORE\n" + bestScore);
        highScoreText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 30));
        highScoreText.setWrappingWidth(360);
        highScoreText.setTextAlignment(TextAlignment.CENTER);
        highScoreText.setLayoutX(320);
        highScoreText.setLayoutY(372);
        highScoreText.setFill(Color.rgb(18, 44, 92));
        highScoreText.setStroke(Color.rgb(255, 255, 255, 0.28));
        highScoreText.setStrokeWidth(1.2);

        restartText.setText("PRESS R TO RESTART");
        restartText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 22));
        restartText.setWrappingWidth(400);
        restartText.setTextAlignment(TextAlignment.CENTER);
        restartText.setLayoutX(300);
        restartText.setLayoutY(470);
        restartText.setFill(Color.rgb(88, 60, 28));
        restartText.setStroke(Color.rgb(255, 255, 255, 0.24));
        restartText.setStrokeWidth(1.0);

        menuText.setText("PRESS M FOR MAIN MENU");
        menuText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 22));
        menuText.setWrappingWidth(400);
        menuText.setTextAlignment(TextAlignment.CENTER);
        menuText.setLayoutX(300);
        menuText.setLayoutY(510);
        menuText.setFill(Color.rgb(88, 60, 28));
        menuText.setStroke(Color.rgb(255, 255, 255, 0.24));
        menuText.setStrokeWidth(1.0);

        gameOverScoreText.setVisible(true);
        highScoreText.setVisible(true);
        restartText.setVisible(true);
        menuText.setVisible(true);
        subMessageText.setVisible(false);
        toFront();
    }

    // Hides every game-over node.
    public void hide() {
        gameOverOverlay.setVisible(false);
        gameOverPanel.setVisible(false);
        messageText.setVisible(false);
        subMessageText.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);
    }

    // Moves the game-over nodes above other nodes.
    public void toFront() {
        gameOverOverlay.toFront();
        gameOverPanel.toFront();
        messageText.toFront();
        gameOverScoreText.toFront();
        highScoreText.toFront();
        restartText.toFront();
        menuText.toFront();
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Keyboard controls are handled by GamePane.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains display updates only.
}
