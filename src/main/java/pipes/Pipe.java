package pipes;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;

public class Pipe {

    // =====================================================
    // UI AND DESIGN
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
    // USER INPUT AND CONTROLS
    // =====================================================

    // Pipes have no direct input handlers.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    private boolean scored;

    // Creates a pipe pair with a gap at the requested position.
    public Pipe(double x, double gapY, double gapHeight, double windowHeight, double groundHeight) {
        view = new Group();

        double bottomPipeY = gapY + gapHeight;
        double bottomPipeHeight = windowHeight - groundHeight - bottomPipeY;

        topBody = PipeViewFactory.createPipeBody(x, 0, PIPE_WIDTH, gapY);
        topCap = PipeViewFactory.createPipeCap(x - CAP_OVERHANG, gapY - CAP_HEIGHT, PIPE_WIDTH + CAP_OVERHANG * 2, CAP_HEIGHT);

        bottomBody = PipeViewFactory.createPipeBody(x, bottomPipeY, PIPE_WIDTH, bottomPipeHeight);
        bottomCap = PipeViewFactory.createPipeCap(x - CAP_OVERHANG, bottomPipeY, PIPE_WIDTH + CAP_OVERHANG * 2, CAP_HEIGHT);

        Rectangle topHighlight = PipeViewFactory.createHighlight(x + 15, 8, Math.max(0, gapY - 18));
        Rectangle bottomHighlight = PipeViewFactory.createHighlight(x + 15, bottomPipeY + 8, Math.max(0, bottomPipeHeight - 18));
        Rectangle topShadowBand = PipeViewFactory.createShadowBand(x + 78, 0, Math.max(0, gapY));
        Rectangle bottomShadowBand = PipeViewFactory.createShadowBand(x + 78, bottomPipeY, Math.max(0, bottomPipeHeight));

        PipeViewFactory.applyPipeShadow(view);
        view.getChildren().addAll(topBody, topShadowBand, topHighlight, topCap, bottomBody, bottomShadowBand, bottomHighlight, bottomCap);
    }

    // Moves the pipe pair to the left.
    public void move(double speed) {
        view.setLayoutX(view.getLayoutX() - speed);
    }

    // Checks whether the pipe has moved off the left side.
    public boolean isOffScreen() {
        return getRightEdge() < -40;
    }

    // Returns the right edge of the pipe pair.
    public double getRightEdge() {
        return view.getBoundsInParent().getMaxX();
    }

    // Returns the left edge of the pipe pair.
    public double getLeftEdge() {
        return view.getBoundsInParent().getMinX();
    }

    // Returns the JavaFX view for the pipe pair.
    public Group getView() {
        return view;
    }

    // Checks whether the bird hit any solid pipe part.
    public boolean collides(Bounds birdBounds) {
        return birdBounds.intersects(getSolidBounds(topBody))
                || birdBounds.intersects(getSolidBounds(topCap))
                || birdBounds.intersects(getSolidBounds(bottomBody))
                || birdBounds.intersects(getSolidBounds(bottomCap));
    }

    // Converts one pipe rectangle to scene collision bounds.
    private Bounds getSolidBounds(Rectangle rectangle) {
        return new BoundingBox(
                rectangle.getX() + view.getLayoutX(),
                rectangle.getY() + view.getLayoutY(),
                rectangle.getWidth(),
                rectangle.getHeight()
            );
    }

    // Checks whether this pipe pair should award one point.
    public boolean isPassedBy(double birdTrailingEdge) {
        return !scored && getRightEdge() < birdTrailingEdge;
    }

    // Marks this pipe pair so it cannot score again.
    public void markScored() {
        scored = true;
    }
}
