package pipes;

import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

public final class PipeViewFactory {

    // =====================================================
    // UI CREATION
    // =====================================================

    private PipeViewFactory() {
    }

    // Applies the visual shadow to the pipe pair group.
    public static void applyPipeShadow(Group view) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setOffsetX(3);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(0, 70, 20, 0.32));
        view.setEffect(shadow);
    }

    // Creates the main body rectangle for one pipe.
    public static Rectangle createPipeBody(double x, double y, double width, double height) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setFill(new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 132, 98)),
                new Stop(0.18, Color.rgb(80, 255, 181)),
                new Stop(0.58, Color.rgb(18, 205, 134)),
                new Stop(1, Color.rgb(0, 104, 84))
        ));
        rectangle.setStroke(Color.rgb(0, 80, 63));
        rectangle.setStrokeWidth(4);
        rectangle.setArcWidth(18);
        rectangle.setArcHeight(18);
        return rectangle;
    }

    // Creates the cap rectangle for one pipe.
    public static Rectangle createPipeCap(double x, double y, double width, double height) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setFill(new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(0, 116, 90)),
                new Stop(0.2, Color.rgb(116, 255, 194)),
                new Stop(0.72, Color.rgb(34, 216, 149)),
                new Stop(1, Color.rgb(0, 108, 83))
        ));
        rectangle.setStroke(Color.rgb(0, 84, 66));
        rectangle.setStrokeWidth(4);
        rectangle.setArcWidth(20);
        rectangle.setArcHeight(20);
        return rectangle;
    }

    // Creates the bright highlight stripe on one pipe.
    public static Rectangle createHighlight(double x, double y, double height) {
        Rectangle rectangle = new Rectangle(x, y, 18, height);
        rectangle.setFill(Color.rgb(210, 255, 237, 0.48));
        rectangle.setArcWidth(10);
        rectangle.setArcHeight(10);
        return rectangle;
    }

    // Creates the darker side shadow stripe on one pipe.
    public static Rectangle createShadowBand(double x, double y, double height) {
        Rectangle rectangle = new Rectangle(x, y, 14, height);
        rectangle.setFill(Color.rgb(0, 84, 66, 0.18));
        rectangle.setArcWidth(10);
        rectangle.setArcHeight(10);
        return rectangle;
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Pipes have no direct input handlers.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains pipe visual creation only.
}
