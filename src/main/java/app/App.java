package app;

import gameplay.GamePane;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    // =====================================================
    // APPLICATION STARTUP
    // =====================================================

    @Override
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
