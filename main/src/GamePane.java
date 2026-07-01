import javafx.animation.AnimationTimer;
import javafx.application.Platform;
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
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GamePane extends Pane {

    public static final double GRAVITY = 0.45;
    public static final double JUMP_STRENGTH = -9.5;

    private static final double GROUND_HEIGHT = 95;
    private static final double START_PIPE_SPEED = 2.6;
    private static final double MAX_PIPE_SPEED = 3.5;
    private static final double MIN_PIPE_GAP = 255;
    private static final double MAX_PIPE_GAP = 300;
    private static final double MIN_PIPE_DISTANCE = 400;
    private static final double MAX_PIPE_DISTANCE = 500;
    private static final double FIRST_PIPE_X = 1340;
    private static final double NORMAL_PIPE_X = 1040;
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
    private boolean gameResultRecorded;

    private final Text scoreText;
    private final Text playerText;
    private final Text messageText;
    private final Text subMessageText;
    private final Text gameOverScoreText;
    private final Text highScoreText;
    private final Text restartText;
    private final Text menuText;

    private MediaPlayer backgroundMusic;
    private AudioClip jumpSound;
    private AudioClip deathSound;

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

        scoreText = createText("SCORE: 0", 34, Color.WHITE);
        scoreText.setLayoutX(30);
        scoreText.setLayoutY(50);

        playerText = createText("Player: none", 20, Color.WHITE);
        playerText.setLayoutX(30);
        playerText.setLayoutY(80);

        messageText = createText("", 44, Color.WHITE);
        messageText.setLayoutX(250);
        messageText.setLayoutY(320);

        subMessageText = createText("", 24, Color.rgb(255, 248, 180));
        subMessageText.setLayoutX(250);
        subMessageText.setLayoutY(360);

        gameOverScoreText = createText("Score: 0", 28, Color.WHITE);
        gameOverScoreText.setLayoutX(370);
        gameOverScoreText.setLayoutY(400);

        highScoreText = createText("Highest Score: 0", 28, Color.WHITE);
        highScoreText.setLayoutX(330);
        highScoreText.setLayoutY(440);

        restartText = createText("Press R to Restart", 28, Color.WHITE);
        restartText.setLayoutX(345);
        restartText.setLayoutY(485);

        menuText = createText("Press M for Main Menu", 24, Color.WHITE);
        menuText.setLayoutX(332);
        menuText.setLayoutY(522);

        getChildren().addAll(scoreText, playerText, messageText, subMessageText,
                gameOverScoreText, highScoreText, restartText, menuText);

        mainMenuPane.setLayoutX((width - 320) / 2.0);
        mainMenuPane.setLayoutY(165);
        leaderboardPane.setLayoutX((width - 520) / 2.0);
        leaderboardPane.setLayoutY(120);
        getChildren().addAll(mainMenuPane, leaderboardPane);

        wireMenuActions();
        loadSounds();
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
        text.setStroke(Color.rgb(40, 40, 40));
        text.setStrokeWidth(1.8);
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
                    bird.jump();
                    playSound(jumpSound);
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

        bird.update();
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
        playerText.setVisible(true);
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

        bird.reset(240, height / 2.0);
        bird.getView().setVisible(true);
        addPipe(FIRST_PIPE_X);

        mainMenuPane.setVisible(false);
        leaderboardPane.setVisible(false);
        messageText.setVisible(false);
        subMessageText.setVisible(false);

        scoreText.setText("SCORE: 0");
        scoreText.setVisible(true);
        playerText.setText("Player: " + currentPlayer.getName() + "   ID: " + currentPlayer.getIdNumber());
        playerText.setVisible(true);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        playBackgroundMusic();
        requestFocus();
    }

    private void endGame() {
        if (currentScreen == Screen.GAME_OVER) {
            return;
        }

        currentScreen = Screen.GAME_OVER;
        stopBackgroundMusic();
        playSound(deathSound);

        if (!gameResultRecorded && currentPlayer != null) {
            currentPlayer.recordGame(score, score > 0);
            playerManager.savePlayers();
            gameResultRecorded = true;
        }

        messageText.setText("GAME OVER");
        messageText.setLayoutX(340);
        messageText.setLayoutY(310);
        messageText.setVisible(true);
        subMessageText.setText("The pipes won this round.");
        subMessageText.setLayoutX(340);
        subMessageText.setLayoutY(345);
        subMessageText.setVisible(true);

        gameOverScoreText.setText("Score: " + score);
        highScoreText.setText("Highest Score: " + (currentPlayer == null ? 0 : currentPlayer.getHighestScore()));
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
    }

    private double chooseGapHeight() {
        if (pipePairsCreated < 2) {
            return MAX_PIPE_GAP;
        }
        return MIN_PIPE_GAP + random.nextDouble() * (MAX_PIPE_GAP - MIN_PIPE_GAP);
    }

    private double chooseGapCenter(double gapHeight) {
        if (pipePairsCreated == 0) {
            return 350;
        }
        if (pipePairsCreated == 1) {
            return 390;
        }

        double groundTop = height - GROUND_HEIGHT;
        double minCenter = Math.max(220, gapHeight / 2 + 80);
        double maxCenter = Math.min(500, groundTop - gapHeight / 2 - 80);
        return minCenter + random.nextDouble() * (maxCenter - minCenter);
    }

    private double choosePipeDistance() {
        if (pipePairsCreated <= 2) {
            return MAX_PIPE_DISTANCE;
        }
        return MIN_PIPE_DISTANCE + random.nextDouble() * (MAX_PIPE_DISTANCE - MIN_PIPE_DISTANCE);
    }

    private double getPipeSpeed() {
        return Math.min(MAX_PIPE_SPEED, START_PIPE_SPEED + score * 0.04);
    }

    private void checkScore() {
        for (Pipe pipe : pipes) {
            if (pipe.isPassedBy(bird.getView().getLayoutX())) {
                score++;
                pipe.markScored();
                scoreText.setText("SCORE: " + score);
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

        for (Pipe pipe : pipes) {
            if (bird.getBounds().intersects(pipe.getTopBounds()) || bird.getBounds().intersects(pipe.getBottomBounds())) {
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
                new Stop(0, Color.rgb(72, 180, 255)),
                new Stop(0.6, Color.rgb(150, 225, 255)),
                new Stop(1, Color.rgb(224, 247, 255))
        ));
        graphics.fillRect(0, 0, width, height);
    }

    private void drawClouds() {
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
        drawCloud(90 + Math.sin(animationTime * 0.28) * 18, 95, 1.0);
        drawCloud(355 + Math.sin(animationTime * 0.24) * 14, 155, 0.9);
        drawCloud(680 + Math.sin(animationTime * 0.18) * 22, 80, 1.1);
    }

    private void drawCloud(double x, double y, double scale) {
        graphics.fillOval(x, y, 90 * scale, 42 * scale);
        graphics.fillOval(x + 35 * scale, y - 18 * scale, 78 * scale, 56 * scale);
        graphics.fillOval(x + 82 * scale, y, 86 * scale, 40 * scale);
    }

    private void drawHillsAndTrees() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(94, 201, 88));
        graphics.fillOval(-120, groundTop - 140, 440, 230);
        graphics.setFill(Color.rgb(73, 184, 87));
        graphics.fillOval(180, groundTop - 180, 520, 290);
        graphics.setFill(Color.rgb(105, 214, 95));
        graphics.fillOval(620, groundTop - 135, 430, 220);

        for (int i = 0; i < 9; i++) {
            double treeX = 55 + i * 105;
            graphics.setFill(Color.rgb(101, 72, 38));
            graphics.fillRoundRect(treeX, groundTop - 65, 16, 65, 8, 8);
            graphics.setFill(Color.rgb(39, 142, 62));
            graphics.fillOval(treeX - 22, groundTop - 118, 62, 54);
            graphics.fillOval(treeX - 6, groundTop - 132, 54, 50);
        }
    }

    private void drawGround() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(53, 174, 57));
        graphics.fillRect(0, groundTop, width, 28);

        graphics.setFill(Color.rgb(128, 218, 77));
        for (double x = -groundScroll; x < width; x += 30) {
            graphics.fillOval(x, groundTop + 4, 30, 14);
        }

        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(227, 202, 119)),
                new Stop(1, Color.rgb(188, 146, 70))
        ));
        graphics.fillRect(0, groundTop + 28, width, GROUND_HEIGHT - 28);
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
        backgroundMusic = loadMusic("background.mp3");
        jumpSound = loadAudioClip("jump.wav");
        deathSound = loadAudioClip("death.wav");
    }

    private MediaPlayer loadMusic(String fileName) {
        String source = findSoundSource(fileName);
        if (source == null) {
            return null;
        }

        try {
            MediaPlayer player = new MediaPlayer(new Media(source));
            player.setVolume(0.22);
            player.setCycleCount(MediaPlayer.INDEFINITE);
            return player;
        } catch (Exception exception) {
            System.out.println("Could not load music: " + fileName);
            return null;
        }
    }

    private AudioClip loadAudioClip(String fileName) {
        String source = findSoundSource(fileName);
        if (source == null) {
            return null;
        }

        try {
            AudioClip clip = new AudioClip(source);
            clip.setVolume(0.78);
            return clip;
        } catch (Exception exception) {
            System.out.println("Could not load sound: " + fileName);
            return null;
        }
    }

    private String findSoundSource(String fileName) {
        URL resource = getClass().getResource("/sounds/" + fileName);
        if (resource != null) {
            return resource.toExternalForm();
        }

        String[] possiblePaths = {
                "src/main/resources/sounds/" + fileName,
                "main/src/main/resources/sounds/" + fileName,
                "main/src/sounds/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return file.toURI().toString();
            }
        }

        System.out.println("Missing sound file, game continues without it: " + fileName);
        return null;
    }

    private void playBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.play();
        }
    }

    private void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    private void playSound(AudioClip clip) {
        if (clip != null) {
            clip.play();
        }
    }

    private record AccountDetails(String name, String idNumber, String password) {
    }
}
