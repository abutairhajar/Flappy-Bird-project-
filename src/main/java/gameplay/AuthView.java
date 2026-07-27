package gameplay;

import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

public class AuthView {

    // =====================================================
    // UI CREATION
    // =====================================================

    private final Pane root = new Pane();
    private final Rectangle authOverlay;
    private final Rectangle authPanel = new Rectangle(290, 148, 420, 380);
    private final Text authTitleText = GameTextFactory.createText("", 34, Color.rgb(255, 244, 225));
    private final Text authSubtitleText = GameTextFactory.createText("", 16, Color.rgb(214, 236, 255));
    private final Text authFeedbackText = GameTextFactory.createText("", 14, Color.rgb(255, 236, 180));
    private final Text nameLabelText = GameTextFactory.createText("NAME", 15, Color.rgb(255, 214, 88));
    private final Text idLabelText = GameTextFactory.createText("ID NUMBER", 15, Color.rgb(255, 214, 88));
    private final Text passwordLabelText = GameTextFactory.createText("PASSWORD", 15, Color.rgb(255, 214, 88));
    private final TextField authNameField = GameTextFactory.createOverlayTextField("Enter your name...");
    private final TextField authIdField = GameTextFactory.createOverlayTextField("Enter your ID number...");
    private final PasswordField authPasswordField = GameTextFactory.createOverlayPasswordField("Enter your password...");
    private final Button authSubmitButton = GameTextFactory.createOverlayButton("", "#73df2d", "#2fa80e", "#1d7900");
    private final Button authCancelButton = GameTextFactory.createOverlayButton("Back", "#4dbdff", "#176dff", "#0d4fb7");

    // Builds the login and create-account overlay.
    public AuthView(int width, int height) {
        authOverlay = new Rectangle(0, 0, width, height);
        authOverlay.setFill(Color.rgb(8, 18, 42, 0.44));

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

        placeText(authTitleText, 340, 198, 320);
        placeText(authSubtitleText, 340, 234, 320);
        nameLabelText.setLayoutX(340);
        nameLabelText.setLayoutY(286);
        idLabelText.setLayoutX(340);
        idLabelText.setLayoutY(358);
        passwordLabelText.setLayoutX(340);
        passwordLabelText.setLayoutY(430);

        authNameField.setLayoutX(340);
        authNameField.setLayoutY(298);
        authIdField.setLayoutX(340);
        authIdField.setLayoutY(370);
        authPasswordField.setLayoutX(340);
        authPasswordField.setLayoutY(442);

        placeText(authFeedbackText, 340, 486, 320);
        authSubmitButton.setLayoutX(340);
        authSubmitButton.setLayoutY(522);
        authCancelButton.setLayoutX(518);
        authCancelButton.setLayoutY(522);

        root.getChildren().addAll(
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
        root.setVisible(false);
    }

    // Places centered overlay text at the requested coordinates.
    private void placeText(Text text, double x, double y, double width) {
        text.setWrappingWidth(width);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setLayoutX(x);
        text.setLayoutY(y);
    }

    // Returns the root pane for the auth overlay.
    public Pane getRoot() {
        return root;
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Assigns the submit button action.
    public void setSubmitAction(Runnable action) {
        authSubmitButton.setOnAction(event -> action.run());
    }

    // Assigns the cancel button action.
    public void setCancelAction(Runnable action) {
        authCancelButton.setOnAction(event -> action.run());
    }

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // Opens the overlay in create-account or login mode.
    public void open(boolean createMode) {
        root.setVisible(true);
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

        root.toFront();
        authNameField.requestFocus();
    }

    // Closes the overlay and clears feedback text.
    public void close() {
        root.setVisible(false);
        authFeedbackText.setText("");
    }

    // Returns whether the auth overlay is visible.
    public boolean isVisible() {
        return root.isVisible();
    }

    // Shows an error message in the auth overlay.
    public void showError(String message) {
        authFeedbackText.setFill(Color.rgb(255, 196, 140));
        authFeedbackText.setText(message);
    }

    // Returns the cleaned player name input.
    public String getNameText() {
        return authNameField.getText();
    }

    // Returns the cleaned ID input.
    public String getIdText() {
        return authIdField.getText();
    }

    // Returns the password input.
    public String getPasswordText() {
        return authPasswordField.getText();
    }
}
