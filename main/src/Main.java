import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    public static final int WINDOW_WIDTH = 1000;
    public static final int WINDOW_HEIGHT = 750;

    @Override
    public void start(Stage stage) {
        GamePane gamePane = new GamePane(WINDOW_WIDTH, WINDOW_HEIGHT);
        Scene scene = new Scene(gamePane, WINDOW_WIDTH, WINDOW_HEIGHT);

        stage.setTitle("Flappy Bird - Angry Bird");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        // Keyboard input only works after the pane has focus.
        gamePane.requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
