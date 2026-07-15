import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class GamePane extends Pane {

    public static final double GRAVITY = 0.45;
    public static final double JUMP_STRENGTH = -9.5;

    private static final double GROUND_HEIGHT = 95;
    private static final double START_PIPE_SPEED = 2.6;
    private static final double MAX_PIPE_SPEED = 5.2;
    private static final double START_GRAVITY = 0.45;
    private static final double MAX_GRAVITY = 0.66;
    private static final double MIN_PIPE_GAP = 230;
    private static final double MAX_PIPE_GAP = 295;
    private static final double MIN_PIPE_DISTANCE = 390;
    private static final double MAX_PIPE_DISTANCE = 500;
    private static final double FIRST_PIPE_X = 1360;
    private static final double NORMAL_PIPE_X = 1040;
    private static final double GAME_BIRD_SCALE = 0.46;
    private static final Path PLAYERS_FILE = Path.of("players.txt");
    private static final double MAX_PLAY_TIME_FOR_DIFFICULTY = 90;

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
    private final Bird menuBird;
    private final ArrayList<Pipe> pipes = new ArrayList<>();
    private final ArrayList<Button> menuButtons = new ArrayList<>();
    private final ArrayList<Player> players = new ArrayList<>();
    private final Random random = new Random();

    private Screen currentScreen = Screen.MAIN_MENU;
    private Player currentPlayer;
    private int score;
    private int pipePairsCreated;
    private double nextPipeDistance;
    private double groundScroll;
    private double animationTime;
    private double playTimeSeconds;
    private double lastGapCenter = -1;

    private Text titleText;
    private Text scoreText;
    private Text playerText;
    private Text messageText;
    private Text subMessageText;
    private Text gameOverScoreText;
    private Text highScoreText;
    private Text restartText;
    private Text menuText;
    private Text leaderboardText;

    private MediaPlayer mainMenuMusic;
    private MediaPlayer gameplayMusic;
    private AudioClip jumpSound;
    private AudioClip deathSound;
    private AudioClip scoreSound;

    public GamePane(int width, int height) {
        this.width = width;
        this.height = height;

        setPrefSize(width, height);
        setFocusTraversable(true);

        backgroundCanvas = new Canvas(width, height);
        graphics = backgroundCanvas.getGraphicsContext2D();
        getChildren().add(backgroundCanvas);

        bird = new Bird(230, height / 2.0);
        bird.getView().setScaleX(GAME_BIRD_SCALE);
        bird.getView().setScaleY(GAME_BIRD_SCALE);
        getChildren().add(bird.getView());

        menuBird = new Bird(width / 2.0, 275);
        menuBird.getView().setScaleX(1.25);
        menuBird.getView().setScaleY(1.25);
        getChildren().add(menuBird.getView());

        loadPlayers();
        createText();
        createButtons();
        loadSounds();
        setupKeyboard();
        showMainMenu();
        startLoop();
    }

    private void createText() {
        titleText = createCartoonText("Flappy Bird - Angry Bird", 48, Color.YELLOW);
        titleText.setLayoutX(215);
        titleText.setLayoutY(82);

        scoreText = createCartoonText("SCORE: 0", 34, Color.WHITE);
        scoreText.setLayoutX(35);
        scoreText.setLayoutY(55);

        playerText = createCartoonText("", 20, Color.WHITE);
        playerText.setLayoutX(35);
        playerText.setLayoutY(86);

        messageText = createCartoonText("", 48, Color.WHITE);
        messageText.setLayoutX(300);
        messageText.setLayoutY(395);

        subMessageText = createCartoonText("", 30, Color.rgb(255, 245, 160));
        subMessageText.setLayoutX(405);
        subMessageText.setLayoutY(438);

        gameOverScoreText = createCartoonText("Score: 0", 28, Color.WHITE);
        gameOverScoreText.setLayoutX(425);
        gameOverScoreText.setLayoutY(350);

        highScoreText = createCartoonText("Highest Score: 0", 28, Color.WHITE);
        highScoreText.setLayoutX(365);
        highScoreText.setLayoutY(392);

        restartText = createCartoonText("Press R to Restart", 30, Color.WHITE);
        restartText.setLayoutX(365);
        restartText.setLayoutY(445);

        menuText = createCartoonText("Press M for Main Menu", 26, Color.WHITE);
        menuText.setLayoutX(350);
        menuText.setLayoutY(485);

        leaderboardText = createCartoonText("", 24, Color.WHITE);
        leaderboardText.setLayoutX(165);
        leaderboardText.setLayoutY(160);

        getChildren().addAll(titleText, scoreText, playerText, messageText, subMessageText,
                gameOverScoreText, highScoreText, restartText, menuText, leaderboardText);
    }

    private Text createCartoonText(String words, int size, Color fill) {
        Text text = new Text(words);
        text.setFont(Font.font("Verdana", FontWeight.EXTRA_BOLD, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(45, 45, 45));
        text.setStrokeWidth(2);
        return text;
    }

    private void createButtons() {
        addMenuButton("1. Create Account", 390, 485, () -> createAccount());
        addMenuButton("2. Login", 390, 535, () -> login());
        addMenuButton("3. Leaderboard", 390, 585, () -> showLeaderboard());
        addMenuButton("4. Exit", 390, 635, () -> Platform.exit());
    }

    private void addMenuButton(String text, double x, double y, Runnable action) {
        Button button = new Button(text);
        button.setLayoutX(x);
        button.setLayoutY(y);
        button.setPrefSize(220, 38);
        button.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        button.setStyle(normalButtonStyle());
        button.setOnMouseEntered(event -> button.setStyle(hoverButtonStyle()));
        button.setOnMouseExited(event -> button.setStyle(normalButtonStyle()));
        button.setOnAction(event -> {
            action.run();
            requestFocus();
        });
        menuButtons.add(button);
        getChildren().add(button);
    }

    private String normalButtonStyle() {
        return "-fx-background-color: linear-gradient(#ffe26a, #ff9b19);"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #8a4a00;"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 14;"
                + "-fx-text-fill: #3a2400;";
    }

    private String hoverButtonStyle() {
        return "-fx-background-color: linear-gradient(#fff5a3, #ffbd31);"
                + "-fx-background-radius: 14;"
                + "-fx-border-color: #4f2b00;"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 14;"
                + "-fx-text-fill: #1f1300;";
    }

    private void setupKeyboard() {
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.SPACE) {
                if (currentScreen == Screen.MAIN_MENU) {
                    startNewGame();
                } else if (currentScreen == Screen.PLAYING) {
                    bird.jump(getCurrentJumpStrength());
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

            if (currentScreen == Screen.MAIN_MENU) {
                if (event.getCode() == KeyCode.DIGIT1) {
                    createAccount();
                } else if (event.getCode() == KeyCode.DIGIT2) {
                    login();
                } else if (event.getCode() == KeyCode.DIGIT3) {
                    showLeaderboard();
                } else if (event.getCode() == KeyCode.DIGIT4) {
                    Platform.exit();
                }
            }
        });
    }

    private void startLoop() {
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                animationTime += 0.016;
                updateGame();
                drawBackground();
                animateMenuBird();
            }
        };
        gameLoop.start();
    }

    private void updateGame() {
        groundScroll = (groundScroll + getPipeSpeed()) % 48;

        if (currentScreen != Screen.PLAYING) {
            return;
        }

        playTimeSeconds += 0.016;
        bird.update(getCurrentGravity());
        movePipes();
        addPipeIfNeeded();
        checkScore();
        checkCollisions();
    }

    private void animateMenuBird() {
        if (currentScreen == Screen.MAIN_MENU) {
            menuBird.getView().setLayoutY(275 + Math.sin(animationTime * 2.2) * 9);
            menuBird.getView().setRotate(Math.sin(animationTime * 2.2) * 4);
        }
    }

    private void showMainMenu() {
        currentScreen = Screen.MAIN_MENU;
        clearPipes();
        stopLoopingMusic();

        bird.getView().setVisible(false);
        menuBird.getView().setVisible(true);
        setMenuButtonsVisible(true);
        setGameOverTextVisible(false);

        titleText.setVisible(true);
        scoreText.setVisible(false);
        playerText.setVisible(true);
        leaderboardText.setVisible(false);
        messageText.setText("Tap Space To Fly");
        messageText.setLayoutX(290);
        messageText.setLayoutY(395);
        messageText.setVisible(true);
        subMessageText.setText("Don't Crash!");
        subMessageText.setLayoutX(400);
        subMessageText.setVisible(true);
        updatePlayerText();
        playMenuMusic();
        requestFocus();
    }

    private void startNewGame() {
        if (currentPlayer == null) {
            loadPlayers();
        }

        currentScreen = Screen.PLAYING;
        clearPipes();
        stopLoopingMusic();
        setMenuButtonsVisible(false);
        setGameOverTextVisible(false);

        score = 0;
        pipePairsCreated = 0;
        nextPipeDistance = MAX_PIPE_DISTANCE;
        playTimeSeconds = 0;
        lastGapCenter = -1;

        currentPlayer.gamesPlayed++;
        savePlayers();

        bird.reset(230, height / 2.0);
        bird.getView().setVisible(true);
        menuBird.getView().setVisible(false);
        addPipe(FIRST_PIPE_X);

        titleText.setVisible(false);
        scoreText.setText("SCORE: 0");
        scoreText.setVisible(true);
        playerText.setVisible(true);
        leaderboardText.setVisible(false);
        messageText.setVisible(false);
        subMessageText.setVisible(false);
        updatePlayerText();
        playGameplayMusic();
        requestFocus();
    }

    private void showLeaderboard() {
        currentScreen = Screen.LEADERBOARD;
        clearPipes();
        stopLoopingMusic();

        bird.getView().setVisible(false);
        menuBird.getView().setVisible(false);
        setMenuButtonsVisible(false);
        setGameOverTextVisible(false);

        titleText.setVisible(true);
        scoreText.setVisible(false);
        playerText.setVisible(false);
        messageText.setText("LEADERBOARD");
        messageText.setLayoutX(315);
        messageText.setLayoutY(112);
        messageText.setVisible(true);
        subMessageText.setText("Press ESC for Main Menu");
        subMessageText.setLayoutX(325);
        subMessageText.setLayoutY(675);
        subMessageText.setVisible(true);
        leaderboardText.setText(buildLeaderboardText());
        leaderboardText.setVisible(true);
        requestFocus();
    }

    private void setGameOverTextVisible(boolean visible) {
        gameOverScoreText.setVisible(visible);
        highScoreText.setVisible(visible);
        restartText.setVisible(visible);
        menuText.setVisible(visible);
    }

    private void setMenuButtonsVisible(boolean visible) {
        for (Button button : menuButtons) {
            button.setVisible(visible);
            button.setManaged(visible);
        }
    }

    private void movePipes() {
        Iterator<Pipe> iterator = pipes.iterator();
        while (iterator.hasNext()) {
            Pipe pipe = iterator.next();
            pipe.move(getPipeSpeed());

            if (pipe.isOffScreen()) {
                getChildren().remove(pipe.getView());
                iterator.remove();
            }
        }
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

        // Pipes sit above the painted background and behind the bird/UI.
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
            lastGapCenter = 350;
            return lastGapCenter;
        }

        if (pipePairsCreated == 1) {
            lastGapCenter = 425;
            return lastGapCenter;
        }

        double groundTop = height - GROUND_HEIGHT;
        double minCenter = Math.max(190, gapHeight / 2 + 55);
        double maxCenter = Math.min(515, groundTop - gapHeight / 2 - 55);
        double minStep = 80;
        double maxStep = 160;
        double step = minStep + random.nextDouble() * (maxStep - minStep);
        double direction = random.nextBoolean() ? 1 : -1;
        double nextCenter = lastGapCenter + direction * step;

        if (nextCenter < minCenter || nextCenter > maxCenter) {
            nextCenter = lastGapCenter - direction * step;
        }

        nextCenter = Math.max(minCenter, Math.min(maxCenter, nextCenter));

        if (Math.abs(nextCenter - lastGapCenter) < minStep) {
            nextCenter = nextCenter >= lastGapCenter
                    ? Math.min(maxCenter, lastGapCenter + minStep)
                    : Math.max(minCenter, lastGapCenter - minStep);
        }

        lastGapCenter = nextCenter;
        return nextCenter;
    }

    private double choosePipeDistance() {
        if (pipePairsCreated <= 2) {
            return MAX_PIPE_DISTANCE;
        }

        return MIN_PIPE_DISTANCE + random.nextDouble() * (MAX_PIPE_DISTANCE - MIN_PIPE_DISTANCE);
    }

    private double getPipeSpeed() {
        double difficulty = Math.min(1.0, playTimeSeconds / MAX_PLAY_TIME_FOR_DIFFICULTY);
        return START_PIPE_SPEED + (MAX_PIPE_SPEED - START_PIPE_SPEED) * difficulty;
    }

    private double getCurrentGravity() {
        double difficulty = Math.min(1.0, playTimeSeconds / MAX_PLAY_TIME_FOR_DIFFICULTY);
        return START_GRAVITY + (MAX_GRAVITY - START_GRAVITY) * difficulty;
    }

    private double getCurrentJumpStrength() {
        double difficulty = Math.min(1.0, playTimeSeconds / MAX_PLAY_TIME_FOR_DIFFICULTY);
        return JUMP_STRENGTH - difficulty * 0.8;
    }

    private void checkScore() {
        for (Pipe pipe : pipes) {
            if (pipe.isPassedBy(bird.getView().getLayoutX())) {
                score++;
                pipe.markScored();
                scoreText.setText("SCORE: " + score);
                playSound(scoreSound);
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
            boolean hitTopPipe = bird.getBounds().intersects(pipe.getTopBounds());
            boolean hitBottomPipe = bird.getBounds().intersects(pipe.getBottomBounds());

            if (hitTopPipe || hitBottomPipe) {
                endGame();
                return;
            }
        }
    }

    private void endGame() {
        if (currentScreen == Screen.GAME_OVER) {
            return;
        }

        currentScreen = Screen.GAME_OVER;
        stopLoopingMusic();
        playSound(deathSound);

        currentPlayer.addScore(score);
        savePlayers();

        messageText.setText("GAME OVER");
        messageText.setLayoutX(350);
        messageText.setLayoutY(300);
        messageText.setVisible(true);
        subMessageText.setText("You hit a pipe or the ground.");
        subMessageText.setLayoutX(300);
        subMessageText.setLayoutY(345);
        subMessageText.setVisible(true);
        gameOverScoreText.setText("Score: " + score);
        highScoreText.setText("Highest Score: " + currentPlayer.highestScore);
        setGameOverTextVisible(true);
        updatePlayerText();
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
        drawHillsAndCity();
        drawGround();
    }

    private void drawSky() {
        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(82, 196, 255)),
                new Stop(0.62, Color.rgb(147, 224, 255)),
                new Stop(1, Color.rgb(198, 244, 255))
        ));
        graphics.fillRect(0, 0, width, height);
    }

    private void drawClouds() {
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
        drawCloud(90 + Math.sin(animationTime * 0.35) * 16, 135, 1.05);
        drawCloud(390 + Math.sin(animationTime * 0.28) * 14, 92, 0.85);
        drawCloud(720 + Math.sin(animationTime * 0.22) * 20, 150, 1.15);
        drawCloud(835 + Math.sin(animationTime * 0.3) * 10, 75, 0.7);
    }

    private void drawCloud(double x, double y, double scale) {
        graphics.fillOval(x, y, 76 * scale, 38 * scale);
        graphics.fillOval(x + 30 * scale, y - 24 * scale, 74 * scale, 60 * scale);
        graphics.fillOval(x + 82 * scale, y, 82 * scale, 40 * scale);
        graphics.setFill(Color.rgb(210, 240, 255, 0.35));
        graphics.fillOval(x + 17 * scale, y + 25 * scale, 126 * scale, 15 * scale);
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
    }

    private void drawHillsAndCity() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(92, 203, 74));
        graphics.fillOval(-115, groundTop - 140, 440, 240);
        graphics.setFill(Color.rgb(72, 184, 80));
        graphics.fillOval(210, groundTop - 160, 500, 270);
        graphics.setFill(Color.rgb(105, 216, 91));
        graphics.fillOval(610, groundTop - 130, 450, 225);

        graphics.setFill(Color.rgb(67, 164, 123));
        for (int i = 0; i < 11; i++) {
            double buildingX = i * 96 + 8;
            double buildingHeight = 55 + (i % 4) * 20;
            graphics.fillRoundRect(buildingX, groundTop - buildingHeight, 62, buildingHeight, 8, 8);
            graphics.setFill(Color.rgb(255, 240, 130, 0.7));
            graphics.fillRect(buildingX + 12, groundTop - buildingHeight + 18, 9, 10);
            graphics.fillRect(buildingX + 36, groundTop - buildingHeight + 34, 9, 10);
            graphics.setFill(Color.rgb(67, 164, 123));
        }
    }

    private void drawGround() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(48, 174, 55));
        graphics.fillRect(0, groundTop, width, 28);

        graphics.setFill(Color.rgb(105, 213, 65));
        for (double x = -groundScroll; x < width; x += 32) {
            graphics.fillOval(x, groundTop + 4, 30, 16);
        }

        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(239, 206, 112)),
                new Stop(1, Color.rgb(204, 159, 79))
        ));
        graphics.fillRect(0, groundTop + 28, width, GROUND_HEIGHT - 28);

        graphics.setFill(Color.rgb(173, 125, 58, 0.8));
        for (double x = -groundScroll; x < width; x += 48) {
            graphics.fillRoundRect(x, groundTop + 55, 24, 6, 5, 5);
            graphics.fillOval(x + 29, groundTop + 75, 8, 5);
        }
    }

    private void createAccount() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Account");
        dialog.setHeaderText("Create a new player account");
        dialog.setContentText("Player name:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }

        String name = result.get().trim();
        if (name.isEmpty()) {
            showMessage("Name cannot be empty.");
            return;
        }

        Player player = new Player(name, makePlayerId());
        players.add(player);
        currentPlayer = player;
        savePlayers();
        updatePlayerText();
        showMessage("Account created!\nName: " + player.name + "\nID: " + player.id);
    }

    private void login() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Login");
        dialog.setHeaderText("Login with your player ID");
        dialog.setContentText("Player ID:");

        Optional<String> result = dialog.showAndWait();
        if (result.isEmpty()) {
            return;
        }

        String id = result.get().trim();
        for (Player player : players) {
            if (player.id.equalsIgnoreCase(id)) {
                currentPlayer = player;
                updatePlayerText();
                showMessage("Welcome back, " + player.name + "!");
                return;
            }
        }

        showMessage("No player found with ID: " + id);
    }

    private String buildLeaderboardText() {
        ArrayList<Player> sortedPlayers = new ArrayList<>(players);
        sortedPlayers.sort(Comparator.comparingInt((Player player) -> player.highestScore).reversed());

        StringBuilder text = new StringBuilder();
        text.append(String.format("%-18s %-10s %-15s %-13s%n",
                "Name", "ID", "Highest Score", "Games Played"));
        text.append("---------------------------------------------------------------\n");

        int count = Math.min(10, sortedPlayers.size());
        for (int i = 0; i < count; i++) {
            Player player = sortedPlayers.get(i);
            text.append(String.format("%-18s %-10s %-15d %-13d%n",
                    player.name, player.id, player.highestScore, player.gamesPlayed));
        }

        if (count == 0) {
            text.append("No players yet.");
        }

        return text.toString();
    }

    private void loadPlayers() {
        players.clear();

        try {
            if (Files.exists(PLAYERS_FILE)) {
                List<String> lines = Files.readAllLines(PLAYERS_FILE);
                for (String line : lines) {
                    Player player = Player.fromLine(line);
                    if (player != null) {
                        players.add(player);
                    }
                }
            }
        } catch (Exception exception) {
            System.out.println("Could not load players.txt");
        }

        if (players.isEmpty()) {
            players.add(new Player("Guest", "GUEST1"));
        }

        currentPlayer = players.get(0);
    }

    private void savePlayers() {
        try {
            ArrayList<String> lines = new ArrayList<>();
            for (Player player : players) {
                lines.add(player.toLine());
            }

            Files.write(PLAYERS_FILE, lines, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception exception) {
            System.out.println("Could not save players.txt");
        }
    }

    private String makePlayerId() {
        int number = 1000 + random.nextInt(9000);
        String id = "P" + number;

        boolean alreadyExists = true;
        while (alreadyExists) {
            alreadyExists = false;
            for (Player player : players) {
                if (player.id.equals(id)) {
                    alreadyExists = true;
                    number = 1000 + random.nextInt(9000);
                    id = "P" + number;
                    break;
                }
            }
        }

        return id;
    }

    private void updatePlayerText() {
        playerText.setText("Player: " + currentPlayer.name + "   ID: " + currentPlayer.id);
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Flappy Bird - Angry Bird");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void loadSounds() {
        mainMenuMusic = loadMusic("number 1.mp3");
        gameplayMusic = loadMusic("number 2.mp3");
        jumpSound = loadAudioClip("jump.wav");
        deathSound = loadAudioClip("death.wav");
        scoreSound = loadAudioClip("number 3.mp3");
    }

    private MediaPlayer loadMusic(String fileName) {
        String source = findSoundSource(fileName);
        if (source == null) {
            return null;
        }

        try {
            Media media = new Media(source);
            MediaPlayer player = new MediaPlayer(media);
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

    // Keep only one looping track active across menu/gameplay states.
    private void playMenuMusic() {
        playLoopingMusic(mainMenuMusic);
    }

    private void playGameplayMusic() {
        playLoopingMusic(gameplayMusic);
    }

    private void playLoopingMusic(MediaPlayer player) {
        if (player != null) {
            player.stop();
            player.play();
        }
    }

    private void stopLoopingMusic() {
        stopMusic(mainMenuMusic);
        stopMusic(gameplayMusic);
    }

    private void stopMusic(MediaPlayer player) {
        if (player != null) {
            player.stop();
        }
    }

    private void playSound(AudioClip clip) {
        if (clip != null) {
            clip.play();
        }
    }

    private static class Player {
        private String name;
        private String id;
        private int highestScore;
        private int gamesPlayed;
        private final ArrayList<Integer> scoreHistory = new ArrayList<>();

        private Player(String name, String id) {
            this.name = clean(name);
            this.id = clean(id);
        }

        private void addScore(int score) {
            highestScore = Math.max(highestScore, score);
            scoreHistory.add(score);
        }

        private String toLine() {
            StringBuilder history = new StringBuilder();
            for (int i = 0; i < scoreHistory.size(); i++) {
                if (i > 0) {
                    history.append(",");
                }
                history.append(scoreHistory.get(i));
            }

            return name + "|" + id + "|" + highestScore + "|" + gamesPlayed + "|" + history;
        }

        private static Player fromLine(String line) {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 4) {
                return null;
            }

            Player player = new Player(parts[0], parts[1]);
            try {
                player.highestScore = Integer.parseInt(parts[2]);
                player.gamesPlayed = Integer.parseInt(parts[3]);

                if (parts.length >= 5 && !parts[4].isEmpty()) {
                    String[] scores = parts[4].split(",");
                    for (String score : scores) {
                        player.scoreHistory.add(Integer.parseInt(score));
                    }
                }
            } catch (NumberFormatException exception) {
                return null;
            }

            return player;
        }

        private static String clean(String text) {
            return text.replace("|", "").replace(",", "").trim();
        }
    }
}
