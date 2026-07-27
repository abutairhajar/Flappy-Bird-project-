package gameplay;

import audio.AudioManager;
import bird.Bird;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import menu.MainMenuPane;
import pipes.Pipe;
import player.Player;
import player.PlayerManager;
import score.LeaderboardPane;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;

public class GamePane extends Pane {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    public static final double GRAVITY = 0.45;
    public static final double JUMP_STRENGTH = -9.5;

    private static final double GROUND_HEIGHT = 95;
    private static final double START_PIPE_SPEED = 3.0;
    private static final double MAX_PIPE_SPEED = 6.15;
    private static final double START_GRAVITY = 0.46;
    private static final double MAX_GRAVITY = 0.71;
    private static final double START_JUMP = -9.8;
    private static final double END_JUMP = -10.35;
    private static final double MIN_PIPE_GAP = 214;
    private static final double MAX_PIPE_GAP = 302;
    private static final double MIN_PIPE_DISTANCE = 360;
    private static final double MAX_PIPE_DISTANCE = 505;
    private static final double FIRST_PIPE_X = 1340;
    private static final double NORMAL_PIPE_X = 1040;
    private static final double DIFFICULTY_RAMP_SECONDS = 72;

    // =====================================================
    // PLAYER STORAGE
    // =====================================================

    private static final Path PLAYERS_FILE = Path.of("players.txt");

    // =====================================================
    // GAME STATE
    // =====================================================

    private enum Screen {
        MAIN_MENU,
        PLAYING,
        GAME_OVER,
        LEADERBOARD
    }

    // =====================================================
    // GAME INITIALIZATION VARIABLES
    // =====================================================

    private final int width;
    private final int height;

    // =====================================================
    // BACKGROUND IMAGES
    // =====================================================

    private final BackgroundView backgroundView;

    // =====================================================
    // BIRD AND PIPE OBJECTS
    // =====================================================

    private final Bird bird;
    private final ArrayList<Pipe> pipes = new ArrayList<>();
    private final Random random = new Random();

    // =====================================================
    // PLAYER LOGIN
    // =====================================================

    private final PlayerManager playerManager = new PlayerManager(PLAYERS_FILE);

    // =====================================================
    // START SCREEN AND LEADERBOARD UI
    // =====================================================

    private final MainMenuPane mainMenuPane = new MainMenuPane();
    private final LeaderboardPane leaderboardPane = new LeaderboardPane();

    // =====================================================
    // GAME STATE
    // =====================================================

    private Screen currentScreen = Screen.MAIN_MENU;
    private Player currentPlayer;

    // =====================================================
    // CURRENT SCORE
    // =====================================================

    private int score;

    // =====================================================
    // DIFFICULTY SYSTEM
    // =====================================================

    private int pipePairsCreated;
    private double nextPipeDistance;
    private double groundScroll;
    private double animationTime;
    private double playTimeSeconds;
    private double lastGapCenter = Double.NaN;
    private double lastGapHeight = Double.NaN;
    private boolean gameResultRecorded;

    // =====================================================
    // SCORE DISPLAY
    // =====================================================

    private final GameHudView hudView = new GameHudView();

    // =====================================================
    // GAME OVER SCREEN
    // =====================================================

    private final GameOverView gameOverView;

    // =====================================================
    // PLAYER LOGIN UI
    // =====================================================

    private final AuthView authView;
    private boolean createAccountMode;

    // =====================================================
    // AUDIO CONTROL
    // =====================================================

    private final AudioManager audioManager = new AudioManager();

    // Builds the game screen and prepares all UI objects.
    public GamePane(int width, int height) {
        this.width = width;
        this.height = height;

        setPrefSize(width, height);
        setFocusTraversable(true);

        backgroundView = new BackgroundView(width, height, GROUND_HEIGHT);
        getChildren().add(backgroundView.getCanvas());

        bird = new Bird(240, height / 2.0);
        bird.getView().setVisible(false);
        getChildren().add(bird.getView());

        gameOverView = new GameOverView(width, height);
        authView = new AuthView(width, height);
        authView.setSubmitAction(this::submitAuthForm);
        authView.setCancelAction(this::closeAuthOverlay);
        hudView.addTo(this);
        gameOverView.addTo(this);

        mainMenuPane.setLayoutX((width - 362) / 2.0);
        mainMenuPane.setLayoutY(116);
        leaderboardPane.setLayoutX((width - 552) / 2.0);
        leaderboardPane.setLayoutY(112);
        getChildren().addAll(mainMenuPane, leaderboardPane);
        getChildren().add(authView.getRoot());

        wireMenuActions();
        playerManager.loadPlayers();
        setupKeyboard();
        showMainMenu();
        startLoop();
    }

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Connects menu and leaderboard buttons to their actions.
    private void wireMenuActions() {
        mainMenuPane.getCreateAccountButton().setOnAction(event -> {
            openAuthOverlay(true);
            requestFocus();
        });
        mainMenuPane.getLoginButton().setOnAction(event -> {
            openAuthOverlay(false);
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

    // Opens the login or create-account overlay.
    private void openAuthOverlay(boolean createMode) {
        createAccountMode = createMode;
        authView.open(createMode);
    }

    // Closes the login overlay and returns focus to the game pane.
    private void closeAuthOverlay() {
        authView.close();
        requestFocus();
    }

    // Handles login and account creation form submission.
    private void submitAuthForm() {
        String name = Player.clean(authView.getNameText());
        String idNumber = Player.clean(authView.getIdText());
        String password = Player.clean(authView.getPasswordText());

        if (name.isEmpty() || password.isEmpty() || (createAccountMode && idNumber.isEmpty())) {
            authView.showError(createAccountMode
                    ? "Name, ID number, and password are required."
                    : "Name and password are required.");
            return;
        }

        if (createAccountMode) {
            if (playerManager.findByName(name) != null) {
                authView.showError("That name already exists.");
                return;
            }
            if (playerManager.findByIdNumber(idNumber) != null) {
                authView.showError("That ID number already exists.");
                return;
            }

            Player createdPlayer = playerManager.createPlayer(name, idNumber, password);
            if (createdPlayer == null) {
                authView.showError("Could not create the account.");
                return;
            }

            currentPlayer = createdPlayer;
            mainMenuPane.showLoggedInState(currentPlayer);
            closeAuthOverlay();
            showMainMenu();
            return;
        }

        Player player = playerManager.login(name, password);
        if (player == null) {
            authView.showError("Wrong name or password.");
            return;
        }

        currentPlayer = player;
        mainMenuPane.showLoggedInState(currentPlayer);
        closeAuthOverlay();
        showMainMenu();
    }

    // Handles keyboard controls for menu, gameplay, and game over.
    private void setupKeyboard() {
        setOnKeyPressed(event -> {
            if (authView.isVisible()) {
                if (event.getCode() == KeyCode.ESCAPE) {
                    closeAuthOverlay();
                }
                if (event.getCode() == KeyCode.ENTER) {
                    submitAuthForm();
                }
                return;
            }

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

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    // Starts the animation timer that updates and draws the game.
    private void startLoop() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            // Updates one animation frame.
            public void handle(long now) {
                animationTime += 0.016;
                updateGame();
                drawBackground();
            }
        };
        timer.start();
    }

    // Updates gameplay state while the game is running.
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

    // Shows the main menu and starts menu music.
    private void showMainMenu() {
        currentScreen = Screen.MAIN_MENU;
        clearPipes();
        audioManager.playMenuMusic();
        authView.close();

        bird.getView().setVisible(false);
        hudView.configureMenuPlayerCard();
        gameOverView.hide();

        if (currentPlayer == null) {
            mainMenuPane.showLoggedOutState();
            hudView.setPlayerName("NONE");
        } else {
            mainMenuPane.showLoggedInState(currentPlayer);
            hudView.setPlayerName(currentPlayer.getName().toUpperCase());
        }

        mainMenuPane.setVisible(true);
        leaderboardPane.setVisible(false);

        requestFocus();
    }

    // Shows the leaderboard screen with players sorted by best score.
    private void showLeaderboard() {
        currentScreen = Screen.LEADERBOARD;
        clearPipes();
        audioManager.stopAllSounds();
        authView.close();

        bird.getView().setVisible(false);
        mainMenuPane.setVisible(false);
        leaderboardPane.setVisible(true);
        leaderboardPane.updatePlayers(playerManager.getTopPlayers());

        hudView.setVisible(false);
        gameOverView.hide();
        requestFocus();
    }

    // Starts a new game and resets the current score.
    private void startNewGame() {
        if (currentPlayer == null) {
            showMessage("Login or create an account first.");
            return;
        }

        currentScreen = Screen.PLAYING;
        audioManager.playGameplayMusic();
        gameResultRecorded = false;
        clearPipes();
        authView.close();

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

        hudView.configureGameplayHud();
        hudView.setScore(0);
        hudView.setPlayerName(currentPlayer.getName().toUpperCase());
        gameOverView.hide();

        requestFocus();
    }

    // Ends the game, saves the score, and shows the game-over screen.
    private void endGame() {
        if (currentScreen == Screen.GAME_OVER) {
            return;
        }

        currentScreen = Screen.GAME_OVER;
        audioManager.stopAllSounds();

        if (!gameResultRecorded && currentPlayer != null) {
            currentPlayer.recordGame(score);
            playerManager.savePlayers();
            gameResultRecorded = true;
        }

        gameOverView.show(score, currentPlayer == null ? 0 : currentPlayer.getHighestScore());
    }

    // Moves every pipe and removes pipes that left the screen.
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

    // Adds a new pipe pair when spacing reaches the next distance.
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

    // Creates one pipe pair and places it behind the bird.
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
        hudView.toFront();
        if (currentScreen == Screen.GAME_OVER) {
            gameOverView.toFront();
        }
    }

    // Chooses the next pipe gap height.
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

    // Chooses the vertical center for the next pipe gap.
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

    // Chooses the horizontal distance before the next pipe.
    private double choosePipeDistance() {
        if (pipePairsCreated <= 1) {
            return MAX_PIPE_DISTANCE;
        }

        double difficulty = getDifficultyProgress();
        double maxDistanceNow = MAX_PIPE_DISTANCE - difficulty * 60;
        return MIN_PIPE_DISTANCE + random.nextDouble() * (maxDistanceNow - MIN_PIPE_DISTANCE);
    }

    // Returns the current pipe movement speed.
    private double getPipeSpeed() {
        return START_PIPE_SPEED + (MAX_PIPE_SPEED - START_PIPE_SPEED) * getDifficultyProgress();
    }

    // Returns the current gravity value.
    private double getCurrentGravity() {
        return START_GRAVITY + (MAX_GRAVITY - START_GRAVITY) * getDifficultyProgress();
    }

    // Returns the current jump strength value.
    private double getCurrentJumpStrength() {
        return START_JUMP + (END_JUMP - START_JUMP) * getDifficultyProgress();
    }

    // Returns how far the game has progressed into the difficulty ramp.
    private double getDifficultyProgress() {
        return Math.min(1.0, playTimeSeconds / DIFFICULTY_RAMP_SECONDS);
    }

    // Awards one point when the bird fully passes a pipe pair.
    private void checkScore() {
        double birdTrailingEdge = bird.getBounds().getMinX();
        for (Pipe pipe : pipes) {
            if (pipe.isPassedBy(birdTrailingEdge)) {
                score++;
                pipe.markScored();
                hudView.setScore(score);
            }
        }
    }

    // Checks whether the bird hit the world bounds or a pipe.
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

    // Removes all active pipes from the pane.
    private void clearPipes() {
        for (Pipe pipe : pipes) {
            getChildren().remove(pipe.getView());
        }
        pipes.clear();
    }

    // Draws the background image or fallback background art.
    private void drawBackground() {
        backgroundView.draw(animationTime, groundScroll);
    }

    // Shows a simple information message to the player.
    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Flappy Bird");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
