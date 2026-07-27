package gameplay;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public final class GameTextFactory {

    // =====================================================
    // UI CREATION
    // =====================================================

    private static final String OVERLAY_INPUT_STYLE = "-fx-background-color: rgba(255,255,255,0.96);"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(109,214,255,0.92);"
            + "-fx-border-width: 2;"
            + "-fx-border-radius: 18;"
            + "-fx-text-fill: #14345b;"
            + "-fx-prompt-text-fill: rgba(20,52,91,0.55);";

    // Prevents creating utility class instances.
    private GameTextFactory() {
    }

    // Creates a styled text node for the game screens.
    public static Text createText(String value, int size, Color fill) {
        Text text = new Text(value);
        text.setFont(Font.font("Segoe UI", FontWeight.BLACK, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(10, 24, 44, size >= 24 ? 0.76 : 0.56));
        text.setStrokeWidth(size >= 24 ? 1.9 : 1.0);
        return text;
    }

    // Creates a styled icon text node for the HUD.
    public static Text createHudIcon(String value, int size, Color fill) {
        Text text = new Text(value);
        text.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, size));
        text.setFill(fill);
        text.setStroke(Color.rgb(9, 22, 42, 0.5));
        text.setStrokeWidth(0.9);
        return text;
    }

    // Creates a styled text field for the login overlay.
    public static TextField createOverlayTextField(String prompt) {
        TextField field = new TextField();
        configureOverlayInput(field, prompt);
        return field;
    }

    // Creates a styled password field for the login overlay.
    public static PasswordField createOverlayPasswordField(String prompt) {
        PasswordField field = new PasswordField();
        configureOverlayInput(field, prompt);
        return field;
    }

    // Applies the shared style to an overlay input field.
    private static void configureOverlayInput(TextInputControl field, String prompt) {
        field.setPromptText(prompt);
        field.setPrefWidth(320);
        field.setPrefHeight(44);
        field.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 15));
        field.setStyle(OVERLAY_INPUT_STYLE);
    }

    // Creates a styled button for the login overlay.
    public static Button createOverlayButton(String text, String top, String bottom, String borderColor) {
        Button button = new Button(text);
        button.setPrefWidth(142);
        button.setPrefHeight(48);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 17));
        button.setStyle(overlayButtonStyle(top, bottom, borderColor));
        button.setOnMouseEntered(event -> button.setStyle(overlayButtonStyle(lightenColor(top), lightenColor(bottom), borderColor)));
        button.setOnMouseExited(event -> button.setStyle(overlayButtonStyle(top, bottom, borderColor)));
        return button;
    }

    // Builds the CSS string for overlay buttons.
    private static String overlayButtonStyle(String top, String bottom, String borderColor) {
        return "-fx-background-color: linear-gradient(" + top + ", " + bottom + ");"
                + "-fx-background-radius: 18;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.2;"
                + "-fx-border-radius: 18;"
                + "-fx-text-fill: white;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.24), 10, 0.18, 0, 3);";
    }

    // Returns the hover color for overlay buttons.
    private static String lightenColor(String color) {
        return switch (color) {
            case "#73df2d" -> "#8fea4f";
            case "#2fa80e" -> "#46bb24";
            case "#4dbdff" -> "#78d0ff";
            case "#176dff" -> "#3583ff";
            default -> color;
        };
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Hover events are attached by createOverlayButton.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains no gameplay logic.
}
