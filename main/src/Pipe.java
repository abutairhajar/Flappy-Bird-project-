import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

public class Pipe {

    private static final double PIPE_WIDTH = 105;
    private static final double CAP_HEIGHT = 34;

    private final Group view;
    private final Group topGroup;
    private final Group bottomGroup;
    private boolean scored;

    public Pipe(double x, double gapY, double gapHeight, double windowHeight, double groundHeight) {
        view = new Group();

        double bottomPipeY = gapY + gapHeight;
        double bottomPipeHeight = windowHeight - groundHeight - bottomPipeY;

        topGroup = createPipe(x, 0, gapY, true);
        bottomGroup = createPipe(x, bottomPipeY, bottomPipeHeight, false);

        view.getChildren().addAll(topGroup, bottomGroup);
    }

    private Group createPipe(double x, double y, double height, boolean isTopPipe) {
        Group pipeGroup = new Group();

        Rectangle body = createPipeBody(x, y, PIPE_WIDTH, height);
        double capY = isTopPipe ? y + height - CAP_HEIGHT : y;
        Rectangle cap = createPipeCap(x - 10, capY, PIPE_WIDTH + 20, CAP_HEIGHT);

        Rectangle shine = new Rectangle(x + 14, y + 8, 16, Math.max(0, height - 16));
        shine.setFill(Color.rgb(170, 255, 150, 0.55));
        shine.setArcWidth(10);
        shine.setArcHeight(10);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(6);
        shadow.setOffsetX(3);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(0, 70, 20, 0.35));
        pipeGroup.setEffect(shadow);

        pipeGroup.getChildren().addAll(body, shine, cap);
        return pipeGroup;
    }

    private Rectangle createPipeBody(double x, double y, double width, double height) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setFill(new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(16, 138, 45)),
                new Stop(0.22, Color.rgb(75, 230, 80)),
                new Stop(0.72, Color.rgb(35, 185, 60)),
                new Stop(1, Color.rgb(0, 105, 35))
        ));
        rectangle.setStroke(Color.rgb(0, 95, 30));
        rectangle.setStrokeWidth(4);
        rectangle.setArcWidth(14);
        rectangle.setArcHeight(14);
        return rectangle;
    }

    private Rectangle createPipeCap(double x, double y, double width, double height) {
        Rectangle rectangle = new Rectangle(x, y, width, height);
        rectangle.setFill(new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(14, 125, 42)),
                new Stop(0.25, Color.rgb(95, 245, 95)),
                new Stop(0.75, Color.rgb(45, 195, 60)),
                new Stop(1, Color.rgb(0, 105, 35))
        ));
        rectangle.setStroke(Color.rgb(0, 95, 30));
        rectangle.setStrokeWidth(4);
        rectangle.setArcWidth(16);
        rectangle.setArcHeight(16);
        return rectangle;
    }

    public void move(double speed) {
        view.setLayoutX(view.getLayoutX() - speed);
    }

    public boolean isOffScreen() {
        return getRightEdge() < -40;
    }

    public boolean isPassedBy(double birdX) {
        return !scored && getRightEdge() < birdX;
    }

    public void markScored() {
        scored = true;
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

    public Bounds getTopBounds() {
        return topGroup.getBoundsInParent();
    }

    public Bounds getBottomBounds() {
        return bottomGroup.getBoundsInParent();
    }
}
