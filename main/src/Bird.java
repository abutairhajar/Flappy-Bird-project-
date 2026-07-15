import javafx.geometry.Bounds;
import javafx.geometry.BoundingBox;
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

    private static final double HITBOX_WIDTH = 40;
    private static final double HITBOX_HEIGHT = 32;

    private final Group body;
    private double velocityY;

    public Bird(double x, double y) {
        body = new Group();
        createCartoonBird();
        setPosition(x, y);
    }

    private void createCartoonBird() {
        DropShadow softShadow = new DropShadow();
        softShadow.setRadius(10);
        softShadow.setOffsetY(4);
        softShadow.setColor(Color.rgb(85, 0, 0, 0.36));
        body.setEffect(softShadow);

        Polygon tail = new Polygon(
                -29, -6,
                -52, -19,
                -43, -3,
                -56, 14,
                -28, 9
        );
        tail.setFill(Color.rgb(172, 20, 40));
        tail.setStroke(Color.rgb(95, 0, 10));
        tail.setStrokeWidth(2.2);

        Circle roundBody = new Circle(0, 0, 38);
        roundBody.setFill(new RadialGradient(
                0, 0,
                -0.28, -0.38,
                0.95,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 149, 110)),
                new Stop(0.3, Color.rgb(255, 83, 72)),
                new Stop(0.68, Color.rgb(223, 34, 44)),
                new Stop(1, Color.rgb(145, 8, 26))
        ));
        roundBody.setStroke(Color.rgb(105, 0, 15));
        roundBody.setStrokeWidth(2.8);

        Ellipse belly = new Ellipse(4, 17, 21, 12);
        belly.setFill(Color.rgb(255, 218, 152));
        belly.setStroke(Color.rgb(170, 82, 32));
        belly.setStrokeWidth(1.5);

        Ellipse leftWing = new Ellipse(-22, 8, 12, 21);
        leftWing.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(210, 40, 52)),
                new Stop(1, Color.rgb(132, 8, 18))
        ));
        leftWing.setStroke(Color.rgb(96, 0, 10));
        leftWing.setStrokeWidth(1.8);
        leftWing.setRotate(-26);

        Polygon topFeatherOne = new Polygon(-13, -31, -6, -58, 3, -31);
        Polygon topFeatherTwo = new Polygon(1, -34, 14, -61, 15, -29);
        topFeatherOne.setFill(Color.rgb(168, 8, 24));
        topFeatherTwo.setFill(Color.rgb(195, 18, 30));
        topFeatherOne.setStroke(Color.rgb(90, 0, 10));
        topFeatherTwo.setStroke(Color.rgb(90, 0, 10));
        topFeatherOne.setStrokeWidth(2);
        topFeatherTwo.setStrokeWidth(2);

        Polygon beakTop = new Polygon(24, -5, 56, 0, 24, 8);
        beakTop.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 237, 102)),
                new Stop(1, Color.rgb(255, 142, 24))
        ));
        beakTop.setStroke(Color.rgb(135, 75, 0));
        beakTop.setStrokeWidth(2);

        Polygon beakBottom = new Polygon(24, 6, 49, 16, 23, 19);
        beakBottom.setFill(Color.rgb(239, 118, 0));
        beakBottom.setStroke(Color.rgb(135, 75, 0));
        beakBottom.setStrokeWidth(2);

        Circle leftEye = new Circle(4, -10, 11.5, Color.WHITE);
        Circle rightEye = new Circle(22, -10, 11.5, Color.WHITE);
        leftEye.setStroke(Color.rgb(35, 35, 35));
        rightEye.setStroke(Color.rgb(35, 35, 35));
        leftEye.setStrokeWidth(2);
        rightEye.setStrokeWidth(2);

        Circle leftPupil = new Circle(8, -8, 4.2, Color.BLACK);
        Circle rightPupil = new Circle(18, -8, 4.2, Color.BLACK);

        Polygon leftBrow = new Polygon(
                -7, -24,
                22, -18,
                20, -11,
                -9, -17
        );
        Polygon rightBrow = new Polygon(
                11, -18,
                40, -24,
                42, -17,
                13, -11
        );
        leftBrow.setFill(Color.rgb(42, 18, 10));
        rightBrow.setFill(Color.rgb(42, 18, 10));

        Ellipse shine = new Ellipse(-12, -18, 11, 6);
        shine.setFill(Color.rgb(255, 205, 185, 0.4));
        shine.setRotate(-30);

        body.getChildren().addAll(tail, topFeatherOne, topFeatherTwo, roundBody,
                shine, leftWing, belly, beakTop, beakBottom, leftEye, rightEye,
                leftPupil, rightPupil, leftBrow, rightBrow);
    }

    public void update(double gravity) {
        velocityY += gravity;
        body.setLayoutY(body.getLayoutY() + velocityY);
        body.setRotate(Math.max(-24, Math.min(40, velocityY * 3.35)));
    }

    public void jump(double jumpStrength) {
        velocityY = jumpStrength;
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
        return new BoundingBox(
                body.getLayoutX() - HITBOX_WIDTH / 2.0,
                body.getLayoutY() - HITBOX_HEIGHT / 2.0,
                HITBOX_WIDTH,
                HITBOX_HEIGHT
        );
    }
}
