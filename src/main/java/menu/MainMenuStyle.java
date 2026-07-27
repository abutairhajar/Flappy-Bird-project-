package menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public final class MainMenuStyle {

    // =====================================================
    // UI CREATION
    // =====================================================

    private MainMenuStyle() {
    }

    // Applies the full visual design to the main menu pane.
    public static void applyPaneStyle(MainMenuPane menuPane) {
        menuPane.setSpacing(13);
        menuPane.setPadding(new Insets(20, 26, 24, 26));
        menuPane.setAlignment(Pos.CENTER);
        menuPane.setPrefWidth(362);
        menuPane.setMaxWidth(MainMenuPane.USE_PREF_SIZE);
        menuPane.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(8,35,86,0.80), rgba(7,29,72,0.78) 58%, rgba(6,24,56,0.82));"
                + "-fx-background-radius: 28;"
                + "-fx-border-color: linear-gradient(to bottom, rgba(255,229,140,0.94), rgba(255,191,58,0.92) 58%, rgba(255,156,26,0.9));"
                + "-fx-border-width: 3;"
                + "-fx-border-radius: 28;"
                + "-fx-effect: dropshadow(gaussian, rgba(4,16,45,0.30), 20, 0.2, 0, 6);");
    }

    // Applies the visual design to the title text.
    public static void styleTitle(Text titleText) {
        titleText.setFont(Font.font("Segoe UI", FontWeight.BLACK, 41));
        titleText.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 255, 255)),
                new Stop(0.45, Color.rgb(255, 246, 222)),
                new Stop(1, Color.rgb(255, 194, 62))
        ));
        titleText.setStroke(Color.rgb(12, 36, 94));
        titleText.setStrokeWidth(3.4);
        titleText.setTextAlignment(TextAlignment.CENTER);
        titleText.setLineSpacing(-4);

        DropShadow titleShadow = new DropShadow();
        titleShadow.setColor(Color.rgb(6, 18, 46, 0.54));
        titleShadow.setRadius(20);
        titleShadow.setOffsetY(6);
        titleText.setEffect(titleShadow);
    }

    // Applies the visual design to the accent text.
    public static void styleAccent(Text accentText) {
        accentText.setFont(Font.font("Segoe UI Symbol", FontWeight.BLACK, 14));
        accentText.setFill(Color.rgb(255, 203, 55));
        accentText.setStroke(Color.rgb(110, 62, 0, 0.42));
        accentText.setStrokeWidth(0.8);
    }

    // Applies the visual design to the status text.
    public static void styleStatus(Text statusText) {
        statusText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        statusText.setFill(Color.rgb(234, 247, 255));
        statusText.setWrappingWidth(274);
        statusText.setTextAlignment(TextAlignment.CENTER);
        statusText.setOpacity(0.94);
    }

    // Applies the visual design and mouse styling to one menu button.
    public static void styleButton(Button button, String top, String bottom, String textColor, String borderColor, String icon) {
        button.setPrefWidth(286);
        button.setPrefHeight(54);
        button.setFont(Font.font("Segoe UI", FontWeight.BLACK, 18));

        Text iconText = new Text(icon);
        iconText.setFont(Font.font("Segoe UI Symbol", FontWeight.BLACK, 22));
        iconText.setFill(Color.rgb(255, 255, 255, 0.96));
        iconText.setStroke(Color.rgb(0, 0, 0, 0.18));
        iconText.setStrokeWidth(0.5);

        button.setGraphic(iconText);
        button.setContentDisplay(ContentDisplay.LEFT);
        button.setGraphicTextGap(16);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(buttonStyle(top, bottom, textColor, borderColor, 0));
        button.setOnMouseEntered(event -> button.setStyle(buttonStyle(lighten(top), lighten(bottom), textColor, borderColor, 0)));
        button.setOnMouseExited(event -> button.setStyle(buttonStyle(top, bottom, textColor, borderColor, 0)));
        button.setOnMousePressed(event -> button.setStyle(buttonStyle(darken(top), darken(bottom), textColor, borderColor, 1)));
        button.setOnMouseReleased(event -> {
            if (button.isHover()) {
                button.setStyle(buttonStyle(lighten(top), lighten(bottom), textColor, borderColor, 0));
            } else {
                button.setStyle(buttonStyle(top, bottom, textColor, borderColor, 0));
            }
        });
    }

    // Builds the CSS string used by menu buttons.
    private static String buttonStyle(String top, String bottom, String textColor, String borderColor, int pressedOffset) {
        return "-fx-background-color: linear-gradient(" + top + ", " + bottom + ");"
                + "-fx-background-radius: 19;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-width: 2.2;"
                + "-fx-border-radius: 19;"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-background-insets: 0;"
                + "-fx-padding: 0 18 0 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(8,21,47,0.22), 11, 0.18, 0, " + (3 + pressedOffset) + ");";
    }

    // Returns the hover color for a button gradient color.
    private static String lighten(String color) {
        return switch (color) {
            case "#ffd654" -> "#ffe27f";
            case "#ff9e11" -> "#ffb03f";
            case "#43b8ff" -> "#6bc8ff";
            case "#1178ff" -> "#3791ff";
            case "#86df27" -> "#9ceb43";
            case "#39a811" -> "#52bb27";
            case "#b66cff" -> "#c588ff";
            case "#7431db" -> "#8a4be5";
            case "#ff6a54" -> "#ff8674";
            case "#dc1f1f" -> "#ef3c3c";
            default -> color;
        };
    }

    // Returns the pressed color for a button gradient color.
    private static String darken(String color) {
        return switch (color) {
            case "#ffd654" -> "#f5c231";
            case "#ff9e11" -> "#f18f00";
            case "#43b8ff" -> "#22a5f3";
            case "#1178ff" -> "#0566e5";
            case "#86df27" -> "#72cb17";
            case "#39a811" -> "#2c9709";
            case "#b66cff" -> "#a455f4";
            case "#7431db" -> "#6422cb";
            case "#ff6a54" -> "#f2523a";
            case "#dc1f1f" -> "#c61515";
            default -> color;
        };
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Button event styling is attached by styleButton.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains no gameplay logic.
}
