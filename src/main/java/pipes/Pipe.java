package pipes;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

public class Pipe {

    // =====================================================
    // PIPE APPEARANCE
    // =====================================================

    private static final double PIPE_WIDTH = 112;
    private static final double CAP_HEIGHT = 36;
    private static final double CAP_OVERHANG = 14;

    private final Group view;
    private final Rectangle topBody;
    private final Rectangle topCap;
    private final Rectangle bottomBody;
    private final Rectangle bottomCap;

    // =====================================================
    // PIPE SCORING
    // =====================================================

    private boolean scored;

    // =====================================================
    // PIPE GENERATION
    // =====================================================

    public Pipe(double x, double gapY, double gapHeight, double windowHeight, double groundHeight) {
        view = new Group();

        double bottomPipeY = gapY + gapHeight;
        double bottomPipeHeight = windowHeight - groundHeight - bottomPipeY;

        topBody = createPipeBody(x, 0, PIPE_WIDTH, gapY);
        topCap = createPipeCap(x - CAP_OVERHANG, gapY - CAP_HEIGHT, PIPE_WIDTH + CAP_OVERHANG * 2, CAP_HEIGHT);

        bottomBody = createPipeBody(x, bottomPipeY, PIPE_WIDTH, bottomPipeHeight);
        bottomCap = createPipeCap(x - CAP_OVERHANG, bottomPipeY, PIPE_WIDTH + CAP_OVERHANG * 2, CAP_HEIGHT);

        Rectangle topHighlight = createHighlight(x + 15, 8, Math.max(0, gapY - 18));
        Rectangle bottomHighlight = createHighlight(x + 15, bottomPipeY + 8, Math.max(0, bottomPipeHeight - 18));
        Rectangle topShadowBand = createShadowBand(x + 78, 0, Math.max(0, gapY));
        Rectangle bottomShadowBand = createShadowBand(x + 78, bottomPipeY, Math.max(0, bottomPipeHeight));

        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setOffsetX(3);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(0, 70, 20, 0.32));
        view.setEffect(shadow);

        view.getChildren().addAll(topBody, topShadowBand, topHighlight, topCap, bottomBody, bottomShadowBand, bottomHighlight, bottomCap);
    }

    // =====================================================
    // PIPE APPEARANCE HELPERS
    // =====================================================

    private Rectangle createPipeBody(double x, double y, double width, double height) {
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

    private Rectangle createPipeCap(double x, double y, double width, double height) {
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

    private Rectangle createHighlight(double x, double y, double height) {
        Rectangle rectangle = new Rectangle(x, y, 18, height);
        rectangle.setFill(Color.rgb(210, 255, 237, 0.48));
        rectangle.setArcWidth(10);
        rectangle.setArcHeight(10);
        return rectangle;
    }

    private Rectangle createShadowBand(double x, double y, double height) {
        Rectangle rectangle = new Rectangle(x, y, 14, height);
        rectangle.setFill(Color.rgb(0, 84, 66, 0.18));
        rectangle.setArcWidth(10);
        rectangle.setArcHeight(10);
        return rectangle;
    }

    // =====================================================
    // PIPE MOVEMENT
    // =====================================================

    public void move(double speed) {
        view.setLayoutX(view.getLayoutX() - speed);
    }

    // =====================================================
    // PIPE POSITION
    // =====================================================

    public boolean isOffScreen() {
        return getRightEdge() < -40;
    }

    public double getRightEdge() {
        return view.getBoundsInParent().getMaxX();
    }

    public double getLeftEdge() {
        return view.getBoundsInParent().getMinX();
    }

    public Group getView() {
        return view;
    }

    // =====================================================
    // PIPE COLLISION
    // =====================================================

    public boolean collides(Bounds birdBounds) {
        return birdBounds.intersects(getSolidBounds(topBody))
                || birdBounds.intersects(getSolidBounds(topCap))
                || birdBounds.intersects(getSolidBounds(bottomBody))
                || birdBounds.intersects(getSolidBounds(bottomCap));
    }

    private Bounds getSolidBounds(Rectangle rectangle) {
        return new BoundingBox(
                rectangle.getX() + view.getLayoutX(),
                rectangle.getY() + view.getLayoutY(),
                rectangle.getWidth(),
                rectangle.getHeight()
            );
    }

    // =====================================================
    // PIPE SCORING
    // =====================================================

    public boolean isPassedBy(double birdTrailingEdge) {
        return !scored && getRightEdge() < birdTrailingEdge;
    }

    public void markScored() {
        scored = true;
    }
}
