import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GamePane extends Pane {

    public static final double GRAVITY = 0.45;
    public static final double JUMP_STRENGTH = -9.5;

    private static final boolean AUDIO_ENABLED = false;
    private static final double GROUND_HEIGHT = 95;
    private static final double START_PIPE_SPEED = 2.6;
    private static final double MAX_PIPE_SPEED = 5.6;
    private static final double START_GRAVITY = 0.45;
    private static final double MAX_GRAVITY = 0.7;
    private static final double START_JUMP = -9.5;
    private static final double END_JUMP = -10.15;
    private static final double MIN_PIPE_GAP = 214;
    private static final double MAX_PIPE_GAP = 302;
    private static final double MIN_PIPE_DISTANCE = 360;
    private static final double MAX_PIPE_DISTANCE = 505;
    private static final double FIRST_PIPE_X = 1340;
    private static final double NORMAL_PIPE_X = 1040;
    private static final double DIFFICULTY_RAMP_SECONDS = 80;
    private static final Path PLAYERS_FILE = Path.of("players.txt");

    private enum Screen {
        MAIN_MENU,
        PLAYING,
        GAME_OVER,
        LEADERBOARD
    }

    private final int width;
    private final int height;
    private final Canvas backgroundCanvas;
    private final GraphicsContext graphics;
    private final Bird bird;
    private final ArrayList<Pipe> pipes = new ArrayList<>();
    private final Random random = new Random();
    private final PlayerManager playerManager = new PlayerManager(PLAYERS_FILE);
    private final MainMenuPane mainMenuPane = new MainMenuPane();
    private final LeaderboardPane leaderboardPane = new LeaderboardPane();

    private Screen currentScreen = Screen.MAIN_MENU;
    private Player currentPlayer;
    private int score;
    private int pipePairsCreated;
    private double nextPipeDistance;
    private double groundScroll;
    private double animationTime;
    private double playTimeSeconds;
    private double lastGapCenter = Double.NaN;
    private double lastGapHeight = Double.NaN;
    private boolean gameResultRecorded;

    private final Text scoreText;
    private final Text playerText;
    private final Text messageText;
    private final Text subMessageText;
    private final Text gameOverScoreText;
    private final Text highScoreText;
    private final Text restartText;
    private final Text menuText;
    private final Rectangle hudPanel;
    private final Rectangle gameOverPanel;

    public GamePane(int width, int height) {
        this.width = width;
        this.height = height;

        setPrefSize(width, height);
        setFocusTraversable(true);

        backgroundCanvas = new Canvas(width, height);
        graphics = backgroundCanvas.getGraphicsContext2D();
        getChildren().add(backgroundCanvas);

        bird = new Bird(240, height / 2.0);
        bird.getView().setVisible(false);
        getChildren().add(bird.getView());

        hudPanel = new Rectangle(18, 18, 252, 84);
        hudPanel.setArcWidth(20);
        hudPanel.setArcHeight(20);
        hudPanel.setFill(Color.rgb(255, 255, 255, 0.2));
        hudPanel.setStroke(Color.rgb(255, 255, 255, 0.38));
        hudPanel.setStrokeWidth(1.4);

        gameOverPanel = new Rectangle(248, 252, 504, 238);
        gameOverPanel.setArcWidth(28);
        gameOverPanel.setArcHeight(28);
        gameOverPanel.setFill(Color.rgb(255, 248, 234, 0.92));
        gameOverPanel.setStroke(Color.rgb(177, 84, 22, 0.95));
        gameOverPanel.setStrokeWidth(3);

        scoreText = createText("Score 0", 24, Color.WHITE);
        scoreText.setLayoutX(38);
        scoreText.setLayoutY(52);

        playerText = createText("Player none", 15, Color.WHITE);
        playerText.setLayoutX(38);
        playerText.setLayoutY(82);

        messageText = createText("", 38, Color.WHITE);
        messageText.setLayoutX(280);
        messageText.setLayoutY(150);

        subMessageText = createText("", 18, Color.rgb(255, 248, 180));
        subMessageText.setLayoutX(250);
        subMessageText.setLayoutY(186);

        gameOverScoreText = createText("Score 0", 22, Color.rgb(84, 48, 20));
        gameOverScoreText.setLayoutX(325);
        gameOverScoreText.setLayoutY(378);

        highScoreText = createText("Best 0", 22, Color.rgb(84, 48, 20));
        highScoreText.setLayoutX(325);
        highScoreText.setLayoutY(414);

        restartText = createText("Press R to restart", 17, Color.rgb(103, 63, 31));
        restartText.setLayoutX(325);
        restartText.setLayoutY(458);

        menuText = createText("Press M for main menu", 17, Color.rgb(103, 63, 31));
        menuText.setLayoutX(325);
        menuText.setLayoutY(486);

        getChildren().addAll(hudPanel, gameOverPanel, scoreText, playerText, messageText, subMessageText,
                gameOverScoreText, highScoreText, restartText, menuText);

        mainMenuPane.setLayoutX((width - 320) / 2.0);
        mainMenuPane.setLayoutY(155);
        leaderboardPane.setLayoutX((width - 520) / 2.0);
        leaderboardPane.setLayoutY(112);
        getChildren().addAll(mainMenuPane, leaderboardPane);

        wireMenuActions();
        playerManager.loadPlayers();
        setupKeyboard();
        showMainMenu();
        startLoop();
    }

    private void wireMenuActions() {
        mainMenuPane.getCreateAccountButton().setOnAction(event -> {
            createAccount();
            requestFocus();
        });
        mainMenuPane.getLoginButton().setOnAction(event -> {
            login();
            requestFocus();
        });
        mainMenuPane.getStartGameButton().setOnAction(event -> {
            startNewGame();
            requestFocus();
        });
        mainMenuPane.getLeaderboardButton().setOnAction(event -> {
            showLeaderboard();
            requestFocus();
        });
        mainMenuPane.getExitButton().setOnAction(event -> Platform.exit());
        leaderboardPane.getBackButton().setOnAction(event -> {
            showMainMenu();
            requestFocus();
        });
    }

    private Text createText(String value, int size, Color fill) {
        Text text = new Text(value);
        text.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(40, 40, 40, 0.65));
        text.setStrokeWidth(size >= 24 ? 1.5 : 0.8);
        return text;
    }

    private void setupKeyboard() {
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                if (currentScreen == Screen.MAIN_MENU) {
                    if (currentPlayer != null) {
                        startNewGame();
                    } else {
                        showMessage("Login or create an account first.");
                    }
                } else if (currentScreen == Screen.PLAYING) {
                    bird.jump(getCurrentJumpStrength());
                }
            }

            if (event.getCode() == KeyCode.R && currentScreen == Screen.GAME_OVER) {
                startNewGame();
            }

            if (event.getCode() == KeyCode.M && currentScreen == Screen.GAME_OVER) {
                showMainMenu();
            }

            if (event.getCode() == KeyCode.ESCAPE && currentScreen == Screen.LEADERBOARD) {
                showMainMenu();
            }
        });
    }

    private void startLoop() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                animationTime += 0.016;
                updateGame();
                drawBackground();
            }
        };
        timer.start();
    }

    private void updateGame() {
        groundScroll = (groundScroll + getPipeSpeed()) % 48;

        if (currentScreen != Screen.PLAYING) {
            return;
        }

        playTimeSeconds += 0.016;
        bird.update(getCurrentGravity(), 0.016);
        movePipes();
        addPipeIfNeeded();
        checkScore();
        checkCollisions();
    }

    private void showMainMenu() {
        currentScreen = Screen.MAIN_MENU;
        clearPipes();
        stopBackgroundMusic();

        bird.getView().setVisible(false);
        scoreText.setVisible(false);
        hudPanel.setVisible(false);
        playerText.setVisible(true);
        gameOverPanel.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        messageText.setText("Ready to Fly?");
        messageText.setLayoutX(330);
        messageText.setLayoutY(130);
        messageText.setVisible(true);

        subMessageText.setText(currentPlayer == null
                ? "Create an account or login, then press Start Game."
                : "Press Start Game or SPACE to begin.");
        subMessageText.setLayoutX(185);
        subMessageText.setLayoutY(165);
        subMessageText.setVisible(true);

        mainMenuPane.setVisible(true);
        leaderboardPane.setVisible(false);

        if (currentPlayer == null) {
            mainMenuPane.showLoggedOutState();
            playerText.setText("Player: none");
        } else {
            mainMenuPane.showLoggedInState(currentPlayer);
            playerText.setText("Player: " + currentPlayer.getName() + "   ID: " + currentPlayer.getIdNumber());
        }

        requestFocus();
    }

    private void showLeaderboard() {
        currentScreen = Screen.LEADERBOARD;
        clearPipes();
        stopBackgroundMusic();

        bird.getView().setVisible(false);
        mainMenuPane.setVisible(false);
        leaderboardPane.setVisible(true);
        leaderboardPane.updatePlayers(playerManager.getTopPlayers());

        scoreText.setVisible(false);
        playerText.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        messageText.setText("");
        subMessageText.setText("");
        requestFocus();
    }

    private void startNewGame() {
        if (currentPlayer == null) {
            showMessage("Login or create an account first.");
            return;
        }

        currentScreen = Screen.PLAYING;
        gameResultRecorded = false;
        clearPipes();

        score = 0;
        pipePairsCreated = 0;
        nextPipeDistance = MAX_PIPE_DISTANCE;
        playTimeSeconds = 0;
        lastGapCenter = Double.NaN;
        lastGapHeight = Double.NaN;

        bird.reset(240, height / 2.0);
        bird.getView().setVisible(true);
        addPipe(FIRST_PIPE_X);
        bird.getView().toFront();

        mainMenuPane.setVisible(false);
        leaderboardPane.setVisible(false);
        messageText.setVisible(false);
        subMessageText.setVisible(false);

        scoreText.setText("Score 0");
        scoreText.setVisible(true);
        hudPanel.setVisible(true);
        playerText.setText("Player " + currentPlayer.getName() + "   ID " + currentPlayer.getIdNumber());
        playerText.setVisible(true);
        gameOverPanel.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        requestFocus();
    }

    private void endGame() {
        if (currentScreen == Screen.GAME_OVER) {
            return;
        }

        currentScreen = Screen.GAME_OVER;

        if (!gameResultRecorded && currentPlayer != null) {
            currentPlayer.recordGame(score, score > 0);
            playerManager.savePlayers();
            gameResultRecorded = true;
        }

        messageText.setText("Game Over");
        messageText.setLayoutX(364);
        messageText.setLayoutY(318);
        messageText.setVisible(true);
        subMessageText.setText("Stay centered and pass through the next gap.");
        subMessageText.setLayoutX(286);
        subMessageText.setLayoutY(346);
        subMessageText.setVisible(true);

        gameOverPanel.setVisible(true);
        gameOverScoreText.setText("Score  " + score);
        highScoreText.setText("Best  " + (currentPlayer == null ? 0 : currentPlayer.getHighestScore()));
        gameOverScoreText.setVisible(true);
        highScoreText.setVisible(true);
        restartText.setVisible(true);
        menuText.setVisible(true);
    }

    private void movePipes() {
        pipes.removeIf(pipe -> {
            pipe.move(getPipeSpeed());
            if (pipe.isOffScreen()) {
                getChildren().remove(pipe.getView());
                return true;
            }
            return false;
        });
    }

    private void addPipeIfNeeded() {
        if (pipes.isEmpty()) {
            addPipe(FIRST_PIPE_X);
            return;
        }

        Pipe lastPipe = pipes.get(pipes.size() - 1);
        if (lastPipe.getLeftEdge() <= width - nextPipeDistance) {
            addPipe(NORMAL_PIPE_X);
        }
    }

    private void addPipe(double pipeX) {
        double gapHeight = chooseGapHeight();
        double gapCenter = chooseGapCenter(gapHeight);
        double gapY = gapCenter - gapHeight / 2;

        Pipe pipe = new Pipe(pipeX, gapY, gapHeight, height, GROUND_HEIGHT);
        pipes.add(pipe);
        pipePairsCreated++;
        nextPipeDistance = choosePipeDistance();

        getChildren().add(1, pipe.getView());
        bird.getView().toFront();
        hudPanel.toFront();
        scoreText.toFront();
        playerText.toFront();
        messageText.toFront();
        subMessageText.toFront();
        gameOverPanel.toFront();
        gameOverScoreText.toFront();
        highScoreText.toFront();
        restartText.toFront();
        menuText.toFront();
    }

    private double chooseGapHeight() {
        if (pipePairsCreated == 0) {
            lastGapHeight = 286;
            return lastGapHeight;
        }

        double nextGapHeight = MIN_PIPE_GAP + random.nextDouble() * (MAX_PIPE_GAP - MIN_PIPE_GAP);
        if (!Double.isNaN(lastGapHeight) && Math.abs(nextGapHeight - lastGapHeight) < 18) {
            nextGapHeight += nextGapHeight > lastGapHeight ? 20 : -20;
        }

        nextGapHeight = Math.max(MIN_PIPE_GAP, Math.min(MAX_PIPE_GAP, nextGapHeight));
        lastGapHeight = nextGapHeight;
        return nextGapHeight;
    }

    private double chooseGapCenter(double gapHeight) {
        if (pipePairsCreated == 0) {
            lastGapCenter = 332;
            return lastGapCenter;
        }

        double groundTop = height - GROUND_HEIGHT;
        double minCenter = Math.max(170, gapHeight / 2 + 44);
        double maxCenter = Math.min(540, groundTop - gapHeight / 2 - 42);

        if (pipePairsCreated == 1) {
            lastGapCenter = 448;
            return Math.max(minCenter, Math.min(maxCenter, lastGapCenter));
        }

        double minStep = 72;
        double maxStep = 175;
        double step = minStep + random.nextDouble() * (maxStep - minStep);
        double direction = random.nextBoolean() ? 1 : -1;
        double nextCenter = lastGapCenter + direction * step;

        if (nextCenter < minCenter || nextCenter > maxCenter) {
            nextCenter = lastGapCenter - direction * step;
        }

        nextCenter = Math.max(minCenter, Math.min(maxCenter, nextCenter));

        if (Math.abs(nextCenter - lastGapCenter) < minStep) {
            nextCenter = nextCenter > lastGapCenter
                    ? Math.min(maxCenter, lastGapCenter + minStep)
                    : Math.max(minCenter, lastGapCenter - minStep);
        }

        lastGapCenter = nextCenter;
        return nextCenter;
    }

    private double choosePipeDistance() {
        if (pipePairsCreated <= 1) {
            return MAX_PIPE_DISTANCE;
        }

        double difficulty = getDifficultyProgress();
        double maxDistanceNow = MAX_PIPE_DISTANCE - difficulty * 60;
        return MIN_PIPE_DISTANCE + random.nextDouble() * (maxDistanceNow - MIN_PIPE_DISTANCE);
    }

    private double getPipeSpeed() {
        return START_PIPE_SPEED + (MAX_PIPE_SPEED - START_PIPE_SPEED) * getDifficultyProgress();
    }

    private double getCurrentGravity() {
        return START_GRAVITY + (MAX_GRAVITY - START_GRAVITY) * getDifficultyProgress();
    }

    private double getCurrentJumpStrength() {
        return START_JUMP + (END_JUMP - START_JUMP) * getDifficultyProgress();
    }

    private double getDifficultyProgress() {
        return Math.min(1.0, playTimeSeconds / DIFFICULTY_RAMP_SECONDS);
    }

    private void checkScore() {
        for (Pipe pipe : pipes) {
            if (pipe.isPassedBy(bird.getView().getLayoutX())) {
                score++;
                pipe.markScored();
                scoreText.setText("Score " + score);
            }
        }
    }

    private void checkCollisions() {
        boolean hitTop = bird.getBounds().getMinY() <= 0;
        boolean hitGround = bird.getBounds().getMaxY() >= height - GROUND_HEIGHT;

        if (hitTop || hitGround) {
            endGame();
            return;
        }

        Bounds birdBounds = bird.getBounds();
        for (Pipe pipe : pipes) {
            if (pipe.collides(birdBounds)) {
                endGame();
                return;
            }
        }
    }

    private void clearPipes() {
        for (Pipe pipe : pipes) {
            getChildren().remove(pipe.getView());
        }
        pipes.clear();
    }

    private void drawBackground() {
        drawSky();
        drawClouds();
        drawHillsAndTrees();
        drawGround();
    }

    private void drawSky() {
        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(74, 194, 255)),
                new Stop(0.45, Color.rgb(135, 225, 255)),
                new Stop(1, Color.rgb(248, 250, 255))
        ));
        graphics.fillRect(0, 0, width, height);

        graphics.setFill(new RadialGradient(
                0, 0,
                0.8, 0.15,
                0.25,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 249, 183, 0.95)),
                new Stop(1, Color.rgb(255, 249, 183, 0))
        ));
        graphics.fillOval(720, 28, 180, 180);
    }

    private void drawClouds() {
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
        drawCloud(70 + Math.sin(animationTime * 0.24) * 20, 92, 1.06);
        drawCloud(320 + Math.sin(animationTime * 0.21) * 16, 150, 0.94);
        drawCloud(640 + Math.sin(animationTime * 0.17) * 24, 76, 1.18);
        drawCloud(845 + Math.sin(animationTime * 0.19) * 18, 132, 0.78);
    }

    private void drawCloud(double x, double y, double scale) {
        graphics.fillOval(x, y, 90 * scale, 42 * scale);
        graphics.fillOval(x + 35 * scale, y - 18 * scale, 78 * scale, 56 * scale);
        graphics.fillOval(x + 82 * scale, y, 86 * scale, 40 * scale);
        graphics.setFill(Color.rgb(215, 240, 255, 0.33));
        graphics.fillOval(x + 20 * scale, y + 24 * scale, 120 * scale, 12 * scale);
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
    }

    private void drawHillsAndTrees() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(116, 224, 102));
        graphics.fillOval(-140, groundTop - 136, 420, 218);
        graphics.setFill(Color.rgb(73, 192, 92));
        graphics.fillOval(145, groundTop - 178, 540, 286);
        graphics.setFill(Color.rgb(129, 230, 114));
        graphics.fillOval(610, groundTop - 126, 432, 212);

        for (int i = 0; i < 9; i++) {
            double treeX = 55 + i * 105;
            graphics.setFill(Color.rgb(109, 77, 42));
            graphics.fillRoundRect(treeX, groundTop - 68, 16, 68, 8, 8);
            graphics.setFill(Color.rgb(44, 156, 72));
            graphics.fillOval(treeX - 24, groundTop - 120, 66, 58);
            graphics.setFill(Color.rgb(79, 188, 88));
            graphics.fillOval(treeX - 8, groundTop - 135, 56, 54);
        }
    }

    private void drawGround() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(58, 182, 64));
        graphics.fillRect(0, groundTop, width, 28);

        graphics.setFill(Color.rgb(151, 236, 87));
        for (double x = -groundScroll; x < width; x += 30) {
            graphics.fillOval(x, groundTop + 4, 30, 14);
        }

        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(234, 206, 123)),
                new Stop(1, Color.rgb(183, 143, 71))
        ));
        graphics.fillRect(0, groundTop + 28, width, GROUND_HEIGHT - 28);

        graphics.setFill(Color.rgb(161, 118, 55, 0.75));
        for (double x = -groundScroll; x < width + 60; x += 46) {
            graphics.fillRoundRect(x, groundTop + 56, 24, 6, 6, 6);
            graphics.fillOval(x + 30, groundTop + 76, 8, 4);
        }
    }

    private void createAccount() {
        Optional<AccountDetails> result = showAccountDialog("Create Account", "Create a new player account", true);
        if (result.isEmpty()) {
            return;
        }

        AccountDetails details = result.get();
        if (playerManager.findByName(details.name()) != null) {
            showMessage("That name already exists.");
            return;
        }
        if (playerManager.findByIdNumber(details.idNumber()) != null) {
            showMessage("That ID number already exists.");
            return;
        }

        currentPlayer = playerManager.createPlayer(details.name(), details.idNumber(), details.password());
        if (currentPlayer == null) {
            showMessage("Could not create the account.");
            return;
        }

        mainMenuPane.showLoggedInState(currentPlayer);
        showMessage("Account created. You can press Start Game now.");
        showMainMenu();
    }

    private void login() {
        Optional<AccountDetails> result = showAccountDialog("Login", "Login with your name and password", false);
        if (result.isEmpty()) {
            return;
        }

        AccountDetails details = result.get();
        Player player = playerManager.login(details.name(), details.password());
        if (player == null) {
            showMessage("Wrong name or password.");
            return;
        }

        currentPlayer = player;
        mainMenuPane.showLoggedInState(currentPlayer);
        showMessage("Login successful. Press Start Game or SPACE.");
        showMainMenu();
    }

    private Optional<AccountDetails> showAccountDialog(String title, String header, boolean includeId) {
        Dialog<AccountDetails> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);

        ButtonType submitButton = new ButtonType(title, ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submitButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER_LEFT);

        TextField nameField = new TextField();
        TextField idField = new TextField();
        PasswordField passwordField = new PasswordField();

        nameField.setPromptText("Name");
        idField.setPromptText("ID Number");
        passwordField.setPromptText("Password");

        grid.add(createDialogLabel("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        if (includeId) {
            grid.add(createDialogLabel("ID Number:"), 0, 1);
            grid.add(idField, 1, 1);
            grid.add(createDialogLabel("Password:"), 0, 2);
            grid.add(passwordField, 1, 2);
        } else {
            grid.add(createDialogLabel("Password:"), 0, 1);
            grid.add(passwordField, 1, 1);
        }

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(buttonType -> {
            if (buttonType != submitButton) {
                return null;
            }

            String name = Player.clean(nameField.getText());
            String idNumber = Player.clean(idField.getText());
            String password = Player.clean(passwordField.getText());

            if (name.isEmpty() || password.isEmpty() || (includeId && idNumber.isEmpty())) {
                return null;
            }

            return new AccountDetails(name, idNumber, password);
        });

        Optional<AccountDetails> result = dialog.showAndWait();
        boolean hasTypedData = !nameField.getText().isBlank() || !passwordField.getText().isBlank() || !idField.getText().isBlank();
        if (result.isEmpty() && hasTypedData) {
            showMessage(includeId
                    ? "Name, ID number, and password are all required."
                    : "Name and password are required.");
        }
        return result;
    }

    private Text createDialogLabel(String text) {
        Text label = new Text(text);
        label.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        return label;
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Flappy Bird - Angry Bird");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadSounds() {
        // Audio is intentionally disabled for this iteration.
    }

    private void playBackgroundMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }
    }

    private void stopBackgroundMusic() {
        if (!AUDIO_ENABLED) {
            return;
        }
    }

    private void playSound(Object ignoredClip) {
        if (!AUDIO_ENABLED) {
            return;
        }
    }

    private record AccountDetails(String name, String idNumber, String password) {
    }
}
