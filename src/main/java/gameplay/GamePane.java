package gameplay;

import audio.AudioManager;
import bird.Bird;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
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
import javafx.scene.text.TextAlignment;
import menu.MainMenuPane;
import pipes.Pipe;
import player.Player;
import player.PlayerManager;
import score.LeaderboardPane;

import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;

public class GamePane extends Pane {

    // =====================================================
    // GAME SPEED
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
    private static final String OVERLAY_INPUT_STYLE = "-fx-background-color: rgba(255,255,255,0.96);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(109,214,255,0.92);"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 18;"
            + "-fx-text-fill: #14345b;"
            + "-fx-prompt-text-fill: rgba(20,52,91,0.55);";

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

    private final Canvas backgroundCanvas;
    private final GraphicsContext graphics;
    private final Image backgroundImage;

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

    private final Text scoreText;
    private final Text playerText;
    private final Text messageText;
    private final Text subMessageText;
    private final Text gameOverScoreText;
    private final Text highScoreText;
    private final Text restartText;
    private final Text menuText;
    private final Text scoreIconText;
    private final Text playerIconText;

    // =====================================================
    // GAME OVER SCREEN
    // =====================================================

    private final Rectangle hudPanel;
    private final Rectangle hudDivider;
    private final Rectangle gameOverOverlay;
    private final Rectangle gameOverPanel;

    // =====================================================
    // PLAYER LOGIN UI
    // =====================================================

    private final Pane authPane = new Pane();
    private final Rectangle authOverlay;
    private final Rectangle authPanel;
    private final Text authTitleText;
    private final Text authSubtitleText;
    private final Text authFeedbackText;
    private final Text nameLabelText;
    private final Text idLabelText;
    private final Text passwordLabelText;
    private final TextField authNameField;
    private final TextField authIdField;
    private final PasswordField authPasswordField;
    private final Button authSubmitButton;
    private final Button authCancelButton;
    private boolean createAccountMode;

    // =====================================================
    // AUDIO CONTROL
    // =====================================================

    private final AudioManager audioManager = new AudioManager();

    // =====================================================
    // GAME INITIALIZATION
    // =====================================================

    public GamePane(int width, int height) {
        this.width = width;
        this.height = height;

        setPrefSize(width, height);
        setFocusTraversable(true);

        backgroundCanvas = new Canvas(width, height);
        graphics = backgroundCanvas.getGraphicsContext2D();
        getChildren().add(backgroundCanvas);
        Image premiumBackground = loadImageAsset("background-modern-v2.png");
        backgroundImage = premiumBackground != null ? premiumBackground : loadImageAsset("background-modern.png");

        bird = new Bird(240, height / 2.0);
        bird.getView().setVisible(false);
        getChildren().add(bird.getView());

        hudPanel = new Rectangle(18, 18, 304, 148);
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

        hudDivider = new Rectangle(38, 92, 264, 2.3);
        hudDivider.setArcWidth(4);
        hudDivider.setArcHeight(4);
        hudDivider.setFill(Color.rgb(74, 187, 255, 0.54));

        gameOverOverlay = new Rectangle(0, 0, width, height);
        gameOverOverlay.setFill(Color.rgb(9, 18, 44, 0.28));

        gameOverPanel = new Rectangle(248, 120, 504, 408);
        gameOverPanel.setArcWidth(40);
        gameOverPanel.setArcHeight(40);
        gameOverPanel.setFill(Color.rgb(255, 245, 221, 0.98));
        gameOverPanel.setStroke(Color.rgb(243, 170, 56, 0.98));
        gameOverPanel.setStrokeWidth(4.0);

        authOverlay = new Rectangle(0, 0, width, height);
        authOverlay.setFill(Color.rgb(8, 18, 42, 0.44));

        authPanel = new Rectangle(290, 148, 420, 380);
        authPanel.setArcWidth(34);
        authPanel.setArcHeight(34);
        authPanel.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(10, 40, 94, 0.98)),
                new Stop(0.62, Color.rgb(8, 32, 74, 0.98)),
                new Stop(1, Color.rgb(6, 24, 56, 0.99))
        ));
        authPanel.setStroke(Color.rgb(255, 193, 69, 0.96));
        authPanel.setStrokeWidth(3.0);

        authTitleText = createText("", 34, Color.rgb(255, 244, 225));
        authTitleText.setWrappingWidth(320);
        authTitleText.setTextAlignment(TextAlignment.CENTER);
        authTitleText.setLayoutX(340);
        authTitleText.setLayoutY(198);

        authSubtitleText = createText("", 16, Color.rgb(214, 236, 255));
        authSubtitleText.setWrappingWidth(320);
        authSubtitleText.setTextAlignment(TextAlignment.CENTER);
        authSubtitleText.setLayoutX(340);
        authSubtitleText.setLayoutY(234);

        nameLabelText = createText("NAME", 15, Color.rgb(255, 214, 88));
        nameLabelText.setLayoutX(340);
        nameLabelText.setLayoutY(286);

        idLabelText = createText("ID NUMBER", 15, Color.rgb(255, 214, 88));
        idLabelText.setLayoutX(340);
        idLabelText.setLayoutY(358);

        passwordLabelText = createText("PASSWORD", 15, Color.rgb(255, 214, 88));
        passwordLabelText.setLayoutX(340);
        passwordLabelText.setLayoutY(430);

        authNameField = createOverlayTextField("Enter your name...");
        authNameField.setLayoutX(340);
        authNameField.setLayoutY(298);

        authIdField = createOverlayTextField("Enter your ID number...");
        authIdField.setLayoutX(340);
        authIdField.setLayoutY(370);

        authPasswordField = createOverlayPasswordField("Enter your password...");
        authPasswordField.setLayoutX(340);
        authPasswordField.setLayoutY(442);

        authFeedbackText = createText("", 14, Color.rgb(255, 236, 180));
        authFeedbackText.setWrappingWidth(320);
        authFeedbackText.setTextAlignment(TextAlignment.CENTER);
        authFeedbackText.setLayoutX(340);
        authFeedbackText.setLayoutY(486);

        authSubmitButton = createOverlayButton("", "#73df2d", "#2fa80e", "#1d7900");
        authSubmitButton.setLayoutX(340);
        authSubmitButton.setLayoutY(522);
        authSubmitButton.setOnAction(event -> submitAuthForm());

        authCancelButton = createOverlayButton("Back", "#4dbdff", "#176dff", "#0d4fb7");
        authCancelButton.setLayoutX(518);
        authCancelButton.setLayoutY(522);
        authCancelButton.setOnAction(event -> closeAuthOverlay());

        authPane.getChildren().addAll(
                authOverlay,
                authPanel,
                authTitleText,
                authSubtitleText,
                nameLabelText,
                idLabelText,
                passwordLabelText,
                authNameField,
                authIdField,
                authPasswordField,
                authFeedbackText,
                authSubmitButton,
                authCancelButton
        );
        authPane.setVisible(false);

        scoreIconText = createHudIcon("\uD83C\uDFC6", 24, Color.rgb(255, 200, 54));
        scoreIconText.setLayoutX(42);
        scoreIconText.setLayoutY(61);

        playerIconText = createHudIcon("\uD83D\uDC64", 24, Color.rgb(255, 101, 88));
        playerIconText.setLayoutX(44);
        playerIconText.setLayoutY(126);

        scoreText = createText("SCORE\n0", 24, Color.rgb(255, 208, 62));
        scoreText.setLayoutX(96);
        scoreText.setLayoutY(55);

        playerText = createText("PLAYER\nNONE", 18, Color.rgb(244, 248, 255));
        playerText.setLayoutX(96);
        playerText.setLayoutY(122);

        messageText = createText("", 54, Color.rgb(21, 39, 84));
        messageText.setWrappingWidth(440);
        messageText.setTextAlignment(TextAlignment.CENTER);
        messageText.setLayoutX(280);
        messageText.setLayoutY(184);

        subMessageText = createText("", 18, Color.rgb(228, 246, 255));
        subMessageText.setVisible(false);

        gameOverScoreText = createText("SCORE\n0", 34, Color.rgb(18, 44, 92));
        gameOverScoreText.setWrappingWidth(360);
        gameOverScoreText.setTextAlignment(TextAlignment.CENTER);
        gameOverScoreText.setLayoutX(320);
        gameOverScoreText.setLayoutY(278);

        highScoreText = createText("BEST SCORE\n0", 30, Color.rgb(18, 44, 92));
        highScoreText.setWrappingWidth(360);
        highScoreText.setTextAlignment(TextAlignment.CENTER);
        highScoreText.setLayoutX(320);
        highScoreText.setLayoutY(372);

        restartText = createText("PRESS R TO RESTART", 22, Color.rgb(88, 60, 28));
        restartText.setWrappingWidth(400);
        restartText.setTextAlignment(TextAlignment.CENTER);
        restartText.setLayoutX(300);
        restartText.setLayoutY(470);

        menuText = createText("PRESS M FOR MAIN MENU", 22, Color.rgb(88, 60, 28));
        menuText.setWrappingWidth(400);
        menuText.setTextAlignment(TextAlignment.CENTER);
        menuText.setLayoutX(300);
        menuText.setLayoutY(510);

        getChildren().addAll(hudPanel, hudDivider, scoreIconText, playerIconText,
                gameOverOverlay, gameOverPanel, scoreText, playerText, messageText, subMessageText,
                gameOverScoreText, highScoreText, restartText, menuText);

        mainMenuPane.setLayoutX((width - 362) / 2.0);
        mainMenuPane.setLayoutY(116);
        leaderboardPane.setLayoutX((width - 552) / 2.0);
        leaderboardPane.setLayoutY(112);
        getChildren().addAll(mainMenuPane, leaderboardPane);
        getChildren().add(authPane);

        wireMenuActions();
        playerManager.loadPlayers();
        setupKeyboard();
        showMainMenu();
        startLoop();
    }

    // =====================================================
    // START SCREEN EVENTS
    // =====================================================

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

    // =====================================================
    // UI HELPER METHODS
    // =====================================================

    private Text createText(String value, int size, Color fill) {
        Text text = new Text(value);
        text.setFont(Font.font("Segoe UI", FontWeight.BLACK, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(10, 24, 44, size >= 24 ? 0.76 : 0.56));
        text.setStrokeWidth(size >= 24 ? 1.9 : 1.0);
        return text;
    }

    private Text createHudIcon(String value, int size, Color fill) {
        Text text = new Text(value);
        text.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(9, 22, 42, 0.5));
        text.setStrokeWidth(0.9);
        return text;
    }

    private TextField createOverlayTextField(String prompt) {
        TextField field = new TextField();
        configureOverlayInput(field, prompt);
        return field;
    }

    private PasswordField createOverlayPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        configureOverlayInput(field, prompt);
        return field;
    }

    private void configureOverlayInput(TextInputControl field, String prompt) {
        field.setPromptText(prompt);
        field.setPrefWidth(320);
        field.setPrefHeight(44);
        field.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        field.setStyle(OVERLAY_INPUT_STYLE);
    }

    private Button createOverlayButton(String text, String top, String bottom, String borderColor) {
        Button button = new Button(text);
        button.setPrefWidth(142);
        button.setPrefHeight(48);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 17));
        button.setStyle(overlayButtonStyle(top, bottom, borderColor));
        button.setOnMouseEntered(event -> button.setStyle(overlayButtonStyle(lightenColor(top), lightenColor(bottom), borderColor)));
        button.setOnMouseExited(event -> button.setStyle(overlayButtonStyle(top, bottom, borderColor)));
        return button;
    }

    private String overlayButtonStyle(String top, String bottom, String borderColor) {
        return "-fx-background-color: linear-gradient(" + top + ", " + bottom + ");"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.2;"
                + "-fx-border-radius: 18;"
                + "-fx-text-fill: white;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.24), 10, 0.18, 0, 3);";
    }

    private String lightenColor(String color) {
        return switch (color) {
            case "#73df2d" -> "#8fea4f";
            case "#2fa80e" -> "#46bb24";
            case "#4dbdff" -> "#78d0ff";
            case "#176dff" -> "#3583ff";
            default -> color;
        };
    }

    // =====================================================
    // SCORE DISPLAY
    // =====================================================

    private void configureMenuPlayerCard() {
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

    private void configureGameplayHud() {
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

    // =====================================================
    // PLAYER LOGIN
    // =====================================================

    private void openAuthOverlay(boolean createMode) {
        createAccountMode = createMode;
        authPane.setVisible(true);
        authTitleText.setText(createMode ? "Create Account" : "Login");
        authSubtitleText.setText(createMode
                ? "Create a player account inside the game window."
                : "Enter your player name and password.");
        authSubmitButton.setText(createMode ? "Create" : "Login");
        authFeedbackText.setText("");
        authFeedbackText.setFill(Color.rgb(255, 236, 180));

        authNameField.clear();
        authIdField.clear();
        authPasswordField.clear();

        idLabelText.setVisible(createMode);
        authIdField.setVisible(createMode);
        authIdField.setDisable(!createMode);

        passwordLabelText.setLayoutY(createMode ? 430 : 358);
        authPasswordField.setLayoutY(createMode ? 442 : 370);
        authFeedbackText.setLayoutY(createMode ? 486 : 414);
        authSubmitButton.setLayoutY(createMode ? 522 : 450);
        authCancelButton.setLayoutY(createMode ? 522 : 450);
        authPanel.setHeight(createMode ? 438 : 366);

        authPane.toFront();
        authNameField.requestFocus();
    }

    private void closeAuthOverlay() {
        authPane.setVisible(false);
        authFeedbackText.setText("");
        requestFocus();
    }

    private void submitAuthForm() {
        String name = Player.clean(authNameField.getText());
        String idNumber = Player.clean(authIdField.getText());
        String password = Player.clean(authPasswordField.getText());

        if (name.isEmpty() || password.isEmpty() || (createAccountMode && idNumber.isEmpty())) {
            authFeedbackText.setFill(Color.rgb(255, 196, 140));
            authFeedbackText.setText(createAccountMode
                    ? "Name, ID number, and password are required."
                    : "Name and password are required.");
            return;
        }

        if (createAccountMode) {
            if (playerManager.findByName(name) != null) {
                authFeedbackText.setFill(Color.rgb(255, 196, 140));
                authFeedbackText.setText("That name already exists.");
                return;
            }
            if (playerManager.findByIdNumber(idNumber) != null) {
                authFeedbackText.setFill(Color.rgb(255, 196, 140));
                authFeedbackText.setText("That ID number already exists.");
                return;
            }

            Player createdPlayer = playerManager.createPlayer(name, idNumber, password);
            if (createdPlayer == null) {
                authFeedbackText.setFill(Color.rgb(255, 196, 140));
                authFeedbackText.setText("Could not create the account.");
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
            authFeedbackText.setFill(Color.rgb(255, 196, 140));
            authFeedbackText.setText("Wrong name or password.");
            return;
        }

        currentPlayer = player;
        mainMenuPane.showLoggedInState(currentPlayer);
        closeAuthOverlay();
        showMainMenu();
    }

    // =====================================================
    // GAME CONTROLS
    // =====================================================

    private void setupKeyboard() {
        setOnKeyPressed(event -> {
            if (authPane.isVisible()) {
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
    // GAME LOOP
    // =====================================================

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

    // =====================================================
    // GAME UPDATE
    // =====================================================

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

    // =====================================================
    // START SCREEN BACKGROUND
    // =====================================================

    private void showMainMenu() {
        currentScreen = Screen.MAIN_MENU;
        clearPipes();
        audioManager.playMenuMusic();
        authPane.setVisible(false);

        bird.getView().setVisible(false);
        configureMenuPlayerCard();
        gameOverOverlay.setVisible(false);
        gameOverPanel.setVisible(false);
        messageText.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        if (currentPlayer == null) {
            mainMenuPane.showLoggedOutState();
            playerText.setText("PLAYER\nNONE");
        } else {
            mainMenuPane.showLoggedInState(currentPlayer);
            playerText.setText("PLAYER\n" + currentPlayer.getName().toUpperCase());
        }

        mainMenuPane.setVisible(true);
        leaderboardPane.setVisible(false);
        subMessageText.setVisible(false);

        requestFocus();
    }

    // =====================================================
    // LEADERBOARD
    // =====================================================

    private void showLeaderboard() {
        currentScreen = Screen.LEADERBOARD;
        clearPipes();
        audioManager.stopAllSounds();
        authPane.setVisible(false);

        bird.getView().setVisible(false);
        mainMenuPane.setVisible(false);
        leaderboardPane.setVisible(true);
        leaderboardPane.updatePlayers(playerManager.getTopPlayers());

        scoreText.setVisible(false);
        playerText.setVisible(false);
        hudPanel.setVisible(false);
        hudDivider.setVisible(false);
        scoreIconText.setVisible(false);
        playerIconText.setVisible(false);
        gameOverOverlay.setVisible(false);
        gameOverPanel.setVisible(false);
        messageText.setVisible(false);
        gameOverScoreText.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);
        subMessageText.setVisible(false);
        requestFocus();
    }

    // =====================================================
    // GAME INITIALIZATION
    // =====================================================

    private void startNewGame() {
        if (currentPlayer == null) {
            showMessage("Login or create an account first.");
            return;
        }

        currentScreen = Screen.PLAYING;
        audioManager.playGameplayMusic();
        gameResultRecorded = false;
        clearPipes();
        authPane.setVisible(false);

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
        gameOverScoreText.setVisible(false);

        configureGameplayHud();
        scoreText.setText("SCORE\n0");
        playerText.setText("PLAYER\n" + currentPlayer.getName().toUpperCase());
        gameOverOverlay.setVisible(false);
        gameOverPanel.setVisible(false);
        highScoreText.setVisible(false);
        restartText.setVisible(false);
        menuText.setVisible(false);

        requestFocus();
    }

    // =====================================================
    // GAME OVER SCREEN
    // =====================================================

    private void endGame() {
        if (currentScreen == Screen.GAME_OVER) {
            return;
        }

        currentScreen = Screen.GAME_OVER;
        audioManager.stopAllSounds();

        if (!gameResultRecorded && currentPlayer != null) {
            currentPlayer.recordGame(score, score > 0);
            playerManager.savePlayers();
            gameResultRecorded = true;
        }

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

        highScoreText.setText("BEST SCORE\n" + (currentPlayer == null ? 0 : currentPlayer.getHighestScore()));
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

        gameOverOverlay.toFront();
        gameOverPanel.toFront();
        messageText.toFront();
        gameOverScoreText.toFront();
        highScoreText.toFront();
        restartText.toFront();
        menuText.toFront();
    }

    // =====================================================
    // PIPE MOVEMENT
    // =====================================================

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

    // =====================================================
    // PIPE GENERATION
    // =====================================================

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
        hudDivider.toFront();
        scoreIconText.toFront();
        playerIconText.toFront();
        scoreText.toFront();
        playerText.toFront();
        if (currentScreen == Screen.GAME_OVER) {
            gameOverOverlay.toFront();
            gameOverPanel.toFront();
            messageText.toFront();
            gameOverScoreText.toFront();
            highScoreText.toFront();
            restartText.toFront();
            menuText.toFront();
        }
    }

    // =====================================================
    // DIFFICULTY SYSTEM
    // =====================================================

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

    // =====================================================
    // GAME SPEED
    // =====================================================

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

    // =====================================================
    // SCORE UPDATE
    // =====================================================

    private void checkScore() {
        double birdTrailingEdge = bird.getBounds().getMinX();
        for (Pipe pipe : pipes) {
            if (pipe.isPassedBy(birdTrailingEdge)) {
                score++;
                pipe.markScored();
                scoreText.setText("SCORE\n" + score);
            }
        }
    }

    // =====================================================
    // BIRD COLLISION
    // =====================================================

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

    // =====================================================
    // PIPE RESET
    // =====================================================

    private void clearPipes() {
        for (Pipe pipe : pipes) {
            getChildren().remove(pipe.getView());
        }
        pipes.clear();
    }

    // =====================================================
    // BACKGROUND IMAGES
    // =====================================================

    private void drawBackground() {
        if (backgroundImage != null) {
            graphics.drawImage(backgroundImage, 0, 0, width, height);
            graphics.setFill(new LinearGradient(
                    0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(20, 60, 130, 0.14)),
                    new Stop(0.55, Color.rgb(0, 0, 0, 0)),
                    new Stop(1, Color.rgb(18, 76, 54, 0.08))
            ));
            graphics.fillRect(0, 0, width, height);
        } else {
            drawSky();
            drawFarLight();
            drawClouds();
            drawCitySilhouette();
            drawFloatingIslands();
            drawFarMountains();
            drawNearMountains();
            drawForestBand();
            drawGround();
        }
    }

    // =====================================================
    // IMAGE LOADING
    // =====================================================

    private Image loadImageAsset(String fileName) {
        URL resource = getClass().getResource("/images/backgrounds/" + fileName);
        if (resource != null) {
            return new Image(resource.toExternalForm(), true);
        }

        String[] possiblePaths = {
                "src/main/resources/images/backgrounds/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), true);
            }
        }

        return null;
    }

    // =====================================================
    // BACKGROUND RENDERING
    // =====================================================

    private void drawSky() {
        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(63, 113, 224)),
                new Stop(0.28, Color.rgb(111, 186, 255)),
                new Stop(0.58, Color.rgb(148, 240, 238)),
                new Stop(1, Color.rgb(255, 212, 163))
        ));
        graphics.fillRect(0, 0, width, height);
    }

    private void drawFarLight() {
        graphics.setFill(new RadialGradient(
                0, 0,
                0.82, 0.18,
                0.26,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 246, 171, 0.98)),
                new Stop(0.4, Color.rgb(255, 222, 143, 0.65)),
                new Stop(1, Color.rgb(255, 222, 143, 0))
        ));
        graphics.fillOval(700, 12, 210, 210);

        graphics.setFill(Color.rgb(255, 255, 255, 0.08));
        graphics.fillOval(-120, -40, 340, 180);
        graphics.fillOval(320, 10, 420, 140);
    }

    private void drawFloatingIslands() {
        drawIsland(120 + Math.sin(animationTime * 0.22) * 10, 160, 0.78);
        drawIsland(702 + Math.sin(animationTime * 0.17) * 12, 148, 0.92);
    }

    private void drawIsland(double x, double y, double scale) {
        graphics.setFill(Color.rgb(95, 196, 122));
        graphics.fillOval(x, y, 138 * scale, 32 * scale);
        graphics.setFill(Color.rgb(72, 132, 101));
        graphics.fillRoundRect(x + 18 * scale, y + 12 * scale, 92 * scale, 30 * scale, 18, 18);
        graphics.setFill(Color.rgb(103, 82, 66));
        graphics.fillPolygon(
                new double[]{x + 18 * scale, x + 42 * scale, x + 64 * scale, x + 90 * scale, x + 110 * scale},
                new double[]{y + 24 * scale, y + 52 * scale, y + 36 * scale, y + 60 * scale, y + 22 * scale},
                5
        );
        graphics.setFill(Color.rgb(46, 146, 88));
        graphics.fillOval(x + 24 * scale, y - 10 * scale, 24 * scale, 20 * scale);
        graphics.fillOval(x + 46 * scale, y - 18 * scale, 30 * scale, 26 * scale);
        graphics.fillOval(x + 72 * scale, y - 8 * scale, 26 * scale, 18 * scale);
        graphics.setFill(Color.rgb(136, 245, 167, 0.35));
        graphics.fillOval(x + 18 * scale, y + 6 * scale, 86 * scale, 8 * scale);
    }

    private void drawClouds() {
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
        drawCloud(42 + Math.sin(animationTime * 0.24) * 20, 102, 1.1);
        drawCloud(272 + Math.sin(animationTime * 0.21) * 16, 174, 0.98);
        drawCloud(585 + Math.sin(animationTime * 0.17) * 24, 86, 1.24);
        drawCloud(828 + Math.sin(animationTime * 0.19) * 18, 152, 0.82);
    }

    private void drawCloud(double x, double y, double scale) {
        graphics.fillOval(x, y, 90 * scale, 42 * scale);
        graphics.fillOval(x + 35 * scale, y - 18 * scale, 78 * scale, 56 * scale);
        graphics.fillOval(x + 82 * scale, y, 86 * scale, 40 * scale);
        graphics.setFill(Color.rgb(215, 240, 255, 0.33));
        graphics.fillOval(x + 20 * scale, y + 24 * scale, 120 * scale, 12 * scale);
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
    }

    private void drawCitySilhouette() {
        double baseY = height - GROUND_HEIGHT - 42;
        graphics.setFill(Color.rgb(83, 171, 214, 0.18));
        for (int i = 0; i < 8; i++) {
            double x = 40 + i * 118;
            double buildingHeight = 50 + (i % 4) * 24;
            graphics.fillRoundRect(x, baseY - buildingHeight, 52, buildingHeight, 8, 8);
            graphics.fillRoundRect(x + 18, baseY - buildingHeight - 18, 18, 18, 6, 6);
        }
    }

    private void drawFarMountains() {
        double groundTop = height - GROUND_HEIGHT;
        graphics.setFill(Color.rgb(121, 136, 214, 0.55));
        graphics.fillPolygon(
                new double[]{-80, 90, 255, 400, 580, 760, 930, 1090},
                new double[]{groundTop - 8, groundTop - 170, groundTop - 70, groundTop - 220, groundTop - 88, groundTop - 204, groundTop - 96, groundTop - 10},
                8
        );
        graphics.setFill(Color.rgb(255, 255, 255, 0.14));
        graphics.fillPolygon(
                new double[]{68, 140, 194, 246},
                new double[]{groundTop - 148, groundTop - 188, groundTop - 136, groundTop - 98},
                4
        );
    }

    private void drawNearMountains() {
        double groundTop = height - GROUND_HEIGHT;
        graphics.setFill(Color.rgb(84, 166, 180));
        graphics.fillPolygon(
                new double[]{-80, 110, 290, 446, 612, 826, 1040},
                new double[]{groundTop + 10, groundTop - 122, groundTop - 26, groundTop - 162, groundTop - 52, groundTop - 174, groundTop + 14},
                7
        );

        graphics.setFill(Color.rgb(123, 213, 195, 0.24));
        graphics.fillPolygon(
                new double[]{90, 160, 252, 320},
                new double[]{groundTop - 102, groundTop - 122, groundTop - 76, groundTop - 44},
                4
        );
    }

    private void drawForestBand() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(84, 196, 118));
        graphics.fillOval(-120, groundTop - 120, 410, 198);
        graphics.setFill(Color.rgb(58, 168, 117));
        graphics.fillOval(160, groundTop - 154, 520, 252);
        graphics.setFill(Color.rgb(106, 216, 142));
        graphics.fillOval(612, groundTop - 112, 420, 192);

        for (int i = 0; i < 9; i++) {
            double treeX = 55 + i * 105;
            graphics.setFill(Color.rgb(108, 76, 44));
            graphics.fillRoundRect(treeX, groundTop - 72, 16, 72, 8, 8);
            graphics.setFill(Color.rgb(35, 135, 86));
            graphics.fillOval(treeX - 28, groundTop - 126, 70, 64);
            graphics.setFill(Color.rgb(65, 184, 110));
            graphics.fillOval(treeX - 10, groundTop - 142, 58, 56);
            graphics.setFill(Color.rgb(140, 244, 186, 0.28));
            graphics.fillOval(treeX - 8, groundTop - 122, 34, 12);
        }
    }

    private void drawGround() {
        double groundTop = height - GROUND_HEIGHT;

        graphics.setFill(Color.rgb(57, 188, 98));
        graphics.fillRect(0, groundTop, width, 28);

        graphics.setFill(Color.rgb(156, 242, 120));
        for (double x = -groundScroll; x < width; x += 30) {
            graphics.fillOval(x, groundTop + 4, 30, 14);
        }

        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(235, 195, 118)),
                new Stop(1, Color.rgb(170, 123, 74))
        ));
        graphics.fillRect(0, groundTop + 28, width, GROUND_HEIGHT - 28);

        graphics.setFill(Color.rgb(152, 105, 57, 0.72));
        for (double x = -groundScroll; x < width + 60; x += 46) {
            graphics.fillRoundRect(x, groundTop + 56, 24, 6, 6, 6);
            graphics.fillOval(x + 30, groundTop + 76, 8, 4);
        }

        for (int i = 0; i < 14; i++) {
            double flowerX = (i * 78 + groundScroll * 0.6) % (width + 40) - 20;
            double flowerY = groundTop - 2 - (i % 3) * 2;
            graphics.setFill(i % 3 == 0 ? Color.rgb(255, 132, 198) : i % 3 == 1 ? Color.rgb(255, 219, 84) : Color.rgb(169, 146, 255));
            graphics.fillOval(flowerX, flowerY, 6, 6);
            graphics.fillOval(flowerX + 6, flowerY + 1, 5, 5);
            graphics.setFill(Color.rgb(72, 150, 63));
            graphics.fillRect(flowerX + 4, flowerY + 5, 1.5, 7);
        }
    }

    // =====================================================
    // MENU BUTTONS
    // =====================================================

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Flappy Bird");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
