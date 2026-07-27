package app;

import javafx.application.Application;

public class Main {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    public static final int WINDOW_WIDTH = 1000;
    public static final int WINDOW_HEIGHT = 750;

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // The launcher class has no direct input handlers.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    // Starts the JavaFX application.
    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
