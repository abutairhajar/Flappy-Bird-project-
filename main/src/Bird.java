import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

public class Bird {

    private final Group body;
    private double velocityY;

    public Bird(double x, double y) {
        body = new Group();
        createCartoonBird();
        setPosition(x, y);
    }

    private void createCartoonBird() {
        // Original angry red bird inspired by arcade cartoon style.
        // It is built from simple JavaFX shapes, not copied image assets.
        DropShadow softShadow = new DropShadow();
        softShadow.setRadius(8);
        softShadow.setOffsetY(3);
        softShadow.setColor(Color.rgb(90, 0, 0, 0.35));
        body.setEffect(softShadow);

        Polygon tail = new Polygon(
                -34, -8,
                -58, -21,
                -48, -2,
                -61, 13,
                -34, 10
        );
        tail.setFill(Color.rgb(150, 12, 22));
        tail.setStroke(Color.rgb(95, 0, 10));
        tail.setStrokeWidth(2.5);

        Circle roundBody = new Circle(0, 0, 40);
        roundBody.setFill(new RadialGradient(
                0, 0,
                -0.35, -0.35,
                0.9,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 92, 72)),
                new Stop(0.55, Color.rgb(220, 30, 38)),
                new Stop(1, Color.rgb(150, 10, 24))
        ));
        roundBody.setStroke(Color.rgb(105, 0, 15));
        roundBody.setStrokeWidth(3);

        Ellipse belly = new Ellipse(4, 17, 23, 13);
        belly.setFill(Color.rgb(255, 210, 133));
        belly.setStroke(Color.rgb(170, 70, 30));
        belly.setStrokeWidth(1.5);

        Ellipse leftWing = new Ellipse(-24, 7, 11, 23);
        leftWing.setFill(Color.rgb(180, 15, 28));
        leftWing.setStroke(Color.rgb(100, 0, 12));
        leftWing.setStrokeWidth(2);
        leftWing.setRotate(-28);

        Polygon topFeatherOne = new Polygon(-17, -34, -9, -62, 1, -35);
        Polygon topFeatherTwo = new Polygon(-1, -37, 13, -63, 15, -32);
        topFeatherOne.setFill(Color.rgb(170, 10, 22));
        topFeatherTwo.setFill(Color.rgb(190, 15, 24));
        topFeatherOne.setStroke(Color.rgb(90, 0, 10));
        topFeatherTwo.setStroke(Color.rgb(90, 0, 10));
        topFeatherOne.setStrokeWidth(2);
        topFeatherTwo.setStrokeWidth(2);

        Polygon beakTop = new Polygon(28, -7, 61, 0, 28, 10);
        beakTop.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 235, 79)),
                new Stop(1, Color.rgb(255, 139, 0))
        ));
        beakTop.setStroke(Color.rgb(135, 75, 0));
        beakTop.setStrokeWidth(2);

        Polygon beakBottom = new Polygon(27, 7, 53, 18, 25, 22);
        beakBottom.setFill(Color.rgb(239, 118, 0));
        beakBottom.setStroke(Color.rgb(135, 75, 0));
        beakBottom.setStrokeWidth(2);

        Circle leftEye = new Circle(6, -12, 12, Color.WHITE);
        Circle rightEye = new Circle(25, -12, 12, Color.WHITE);
        leftEye.setStroke(Color.rgb(35, 35, 35));
        rightEye.setStroke(Color.rgb(35, 35, 35));
        leftEye.setStrokeWidth(2);
        rightEye.setStrokeWidth(2);

        Circle leftPupil = new Circle(10, -10, 4, Color.BLACK);
        Circle rightPupil = new Circle(21, -10, 4, Color.BLACK);

        Rectangle leftBrow = new Rectangle(-2, -30, 31, 8);
        Rectangle rightBrow = new Rectangle(16, -30, 31, 8);
        leftBrow.setFill(Color.BLACK);
        rightBrow.setFill(Color.BLACK);
        leftBrow.setRotate(18);
        rightBrow.setRotate(-22);

        Ellipse shine = new Ellipse(-13, -18, 12, 7);
        shine.setFill(Color.rgb(255, 180, 170, 0.45));
        shine.setRotate(-30);

        body.getChildren().addAll(tail, topFeatherOne, topFeatherTwo, roundBody,
                shine, leftWing, belly, beakTop, beakBottom, leftEye, rightEye,
                leftPupil, rightPupil, leftBrow, rightBrow);
    }

    public void update() {
        velocityY += GamePane.GRAVITY;
        body.setLayoutY(body.getLayoutY() + velocityY);

        // Smooth cartoon tilt while flying.
        body.setRotate(Math.max(-22, Math.min(38, velocityY * 3.2)));
    }

    public void jump() {
        velocityY = GamePane.JUMP_STRENGTH;
    }

    public void reset(double x, double y) {
        velocityY = 0;
        body.setRotate(0);
        setPosition(x, y);
    }

    private void setPosition(double x, double y) {
        body.setLayoutX(x);
        body.setLayoutY(y);
    }

    public Group getView() {
        return body;
    }

    public Bounds getBounds() {
        return body.getBoundsInParent();
    }
}
