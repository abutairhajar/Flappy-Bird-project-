import javafx.geometry.BoundingBox;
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

public class Bird {

    private static final double HITBOX_WIDTH = 42;
    private static final double HITBOX_HEIGHT = 36;

    private final Group root = new Group();
    private final Group wingGroup = new Group();
    private final Group browGroup = new Group();
    private final Circle leftPupil;
    private final Circle rightPupil;
    private double velocityY;
    private double flapTime;

    public Bird(double x, double y) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetX(2);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(70, 8, 16, 0.34));
        root.setEffect(shadow);

        Polygon tailBack = new Polygon(
                -28, -4,
                -56, -23,
                -44, -2,
                -58, 18,
                -26, 10
        );
        tailBack.setFill(Color.rgb(148, 8, 24));

        Polygon tailFront = new Polygon(
                -24, -2,
                -48, -16,
                -40, -1,
                -50, 12,
                -22, 8
        );
        tailFront.setFill(Color.rgb(208, 38, 58));

        Circle body = new Circle(0, 0, 34);
        body.setFill(new RadialGradient(
                0,
                0,
                -0.25,
                -0.35,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 189, 110)),
                new Stop(0.22, Color.rgb(255, 108, 86)),
                new Stop(0.6, Color.rgb(233, 44, 52)),
                new Stop(1, Color.rgb(140, 6, 20))
        ));
        body.setStroke(Color.rgb(92, 8, 12));
        body.setStrokeWidth(3);

        Ellipse belly = new Ellipse(4, 16, 18, 10);
        belly.setFill(Color.rgb(255, 227, 180));
        belly.setStroke(Color.rgb(186, 105, 43));
        belly.setStrokeWidth(1.6);

        Ellipse cheek = new Ellipse(14, 10, 8, 6);
        cheek.setFill(Color.rgb(255, 170, 120, 0.35));

        Ellipse wingBack = new Ellipse(-18, 8, 12, 19);
        wingBack.setFill(new LinearGradient(
                0,
                0,
                1,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(246, 104, 90)),
                new Stop(1, Color.rgb(125, 4, 14))
        ));
        wingBack.setStroke(Color.rgb(92, 4, 12));
        wingBack.setStrokeWidth(2);
        wingGroup.getChildren().add(wingBack);
        wingGroup.setTranslateX(-6);
        wingGroup.setTranslateY(4);

        Polygon featherOne = new Polygon(-11, -27, -6, -49, 0, -28);
        Polygon featherTwo = new Polygon(0, -30, 10, -54, 12, -27);
        featherOne.setFill(Color.rgb(169, 12, 28));
        featherTwo.setFill(Color.rgb(213, 25, 35));
        featherOne.setStroke(Color.rgb(95, 0, 10));
        featherTwo.setStroke(Color.rgb(95, 0, 10));

        Polygon beakTop = new Polygon(18, -5, 52, 0, 18, 8);
        beakTop.setFill(new LinearGradient(
                0,
                0,
                1,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 241, 118)),
                new Stop(1, Color.rgb(255, 153, 18))
        ));
        beakTop.setStroke(Color.rgb(145, 82, 0));
        beakTop.setStrokeWidth(2);

        Polygon beakBottom = new Polygon(18, 6, 45, 15, 18, 18);
        beakBottom.setFill(Color.rgb(241, 118, 10));
        beakBottom.setStroke(Color.rgb(145, 82, 0));
        beakBottom.setStrokeWidth(2);

        Circle leftEye = new Circle(4, -10, 11, Color.WHITE);
        Circle rightEye = new Circle(22, -10, 11, Color.WHITE);
        leftEye.setStroke(Color.rgb(35, 35, 35));
        rightEye.setStroke(Color.rgb(35, 35, 35));
        leftEye.setStrokeWidth(2);
        rightEye.setStrokeWidth(2);

        leftPupil = new Circle(8, -8, 4.4, Color.BLACK);
        rightPupil = new Circle(18, -8, 4.4, Color.BLACK);

        Polygon leftBrow = new Polygon(
                -8, -25,
                20, -17,
                18, -9,
                -10, -17
        );
        Polygon rightBrow = new Polygon(
                10, -18,
                38, -25,
                40, -17,
                12, -9
        );
        leftBrow.setFill(Color.rgb(46, 19, 9));
        rightBrow.setFill(Color.rgb(46, 19, 9));
        browGroup.getChildren().addAll(leftBrow, rightBrow);

        Ellipse shine = new Ellipse(-12, -15, 11, 7);
        shine.setFill(Color.rgb(255, 220, 205, 0.42));
        shine.setRotate(-28);

        root.getChildren().addAll(
                tailBack,
                tailFront,
                wingGroup,
                body,
                cheek,
                belly,
                shine,
                featherOne,
                featherTwo,
                beakTop,
                beakBottom,
                leftEye,
                rightEye,
                leftPupil,
                rightPupil,
                browGroup
        );

        setPosition(x, y);
    }

    public void update(double gravity, double deltaTime) {
        velocityY += gravity;
        root.setLayoutY(root.getLayoutY() + velocityY);

        flapTime += deltaTime * (6.2 + Math.abs(velocityY) * 0.18);
        double flap = Math.sin(flapTime);
        wingGroup.setRotate(-25 + flap * 24);
        wingGroup.setScaleY(0.9 + (flap + 1) * 0.14);
        wingGroup.setTranslateY(4 + flap * 4);

        browGroup.setTranslateY(Math.max(-2, Math.min(3, velocityY * 0.28)));
        leftPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));
        rightPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));

        root.setRotate(Math.max(-28, Math.min(42, velocityY * 3.4)));
    }

    public void jump(double jumpStrength) {
        velocityY = jumpStrength;
        flapTime += 0.7;
    }

    public void reset(double x, double y) {
        velocityY = 0;
        flapTime = 0;
        wingGroup.setRotate(-18);
        wingGroup.setScaleY(1);
        wingGroup.setTranslateY(4);
        browGroup.setTranslateY(0);
        leftPupil.setTranslateY(0);
        rightPupil.setTranslateY(0);
        root.setRotate(0);
        setPosition(x, y);
    }

    private void setPosition(double x, double y) {
        root.setLayoutX(x);
        root.setLayoutY(y);
    }

    public Group getView() {
        return root;
    }

    public Bounds getBounds() {
        return new BoundingBox(
                root.getLayoutX() - HITBOX_WIDTH / 2.0,
                root.getLayoutY() - HITBOX_HEIGHT / 2.0,
                HITBOX_WIDTH,
                HITBOX_HEIGHT
        );
    }
}
