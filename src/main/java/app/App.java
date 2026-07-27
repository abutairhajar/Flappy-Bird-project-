package app;

import gameplay.GamePane;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    // Window setup is created when JavaFX starts the app.

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Input handlers are managed by GamePane.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    @Override
    // Creates the main scene and shows the game window.
    public void start(Stage stage) {
        GamePane gamePane = new GamePane(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
        Scene scene = new Scene(gamePane, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);

        stage.setTitle("Flappy Bird");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        gamePane.requestFocus();
    }
}
