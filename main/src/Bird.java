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

    private static final double HITBOX_WIDTH = 46;
    private static final double HITBOX_HEIGHT = 40;

    private final Group root = new Group();
    private final Group wingGroup = new Group();
    private final Group browGroup = new Group();
    private final Circle leftPupil;
    private final Circle rightPupil;
    private double velocityY;
    private double flapTime;

    public Bird(double x, double y) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(18);
        shadow.setOffsetX(3);
        shadow.setOffsetY(8);
        shadow.setColor(Color.rgb(70, 8, 16, 0.32));
        root.setEffect(shadow);

        Circle bodyGlow = new Circle(0, 2, 45);
        bodyGlow.setFill(Color.rgb(255, 170, 110, 0.12));

        Polygon tailBack = new Polygon(
                -34, -6,
                -68, -28,
                -53, -3,
                -68, 23,
                -31, 12
        );
        tailBack.setFill(Color.rgb(148, 8, 24));

        Polygon tailFront = new Polygon(
                -29, -2,
                -57, -20,
                -47, -1,
                -59, 15,
                -26, 10
        );
        tailFront.setFill(Color.rgb(224, 45, 65));

        Circle body = new Circle(0, 0, 41);
        body.setFill(new RadialGradient(
                0,
                0,
                -0.25,
                -0.35,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 202, 130)),
                new Stop(0.2, Color.rgb(255, 125, 98)),
                new Stop(0.58, Color.rgb(236, 47, 55)),
                new Stop(1, Color.rgb(140, 6, 20))
        ));
        body.setStroke(Color.rgb(92, 8, 12));
        body.setStrokeWidth(3.2);

        Ellipse belly = new Ellipse(5, 18, 22, 12);
        belly.setFill(Color.rgb(255, 231, 186));
        belly.setStroke(Color.rgb(186, 105, 43));
        belly.setStrokeWidth(1.7);

        Ellipse cheek = new Ellipse(16, 11, 10, 7);
        cheek.setFill(Color.rgb(255, 174, 120, 0.34));

        Ellipse wingBack = new Ellipse(-20, 9, 14, 23);
        wingBack.setFill(new LinearGradient(
                0,
                0,
                1,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 133, 103)),
                new Stop(0.5, Color.rgb(218, 36, 52)),
                new Stop(1, Color.rgb(122, 4, 14))
        ));
        wingBack.setStroke(Color.rgb(92, 4, 12));
        wingBack.setStrokeWidth(2);

        Ellipse wingFront = new Ellipse(-16, 8, 10, 17);
        wingFront.setFill(Color.rgb(255, 167, 130, 0.3));

        Polygon wingTip = new Polygon(
                -24, 9,
                -38, 19,
                -22, 28
        );
        wingTip.setFill(Color.rgb(177, 20, 34));

        wingGroup.getChildren().add(wingBack);
        wingGroup.getChildren().addAll(wingFront, wingTip);
        wingGroup.setTranslateX(-7);
        wingGroup.setTranslateY(4);

        Polygon featherOne = new Polygon(-14, -32, -8, -60, 0, -31);
        Polygon featherTwo = new Polygon(-1, -36, 11, -64, 14, -30);
        featherOne.setFill(Color.rgb(169, 12, 28));
        featherTwo.setFill(Color.rgb(213, 25, 35));
        featherOne.setStroke(Color.rgb(95, 0, 10));
        featherTwo.setStroke(Color.rgb(95, 0, 10));

        Polygon beakTop = new Polygon(20, -5, 60, 0, 20, 10);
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

        Polygon beakBottom = new Polygon(20, 7, 51, 18, 20, 21);
        beakBottom.setFill(Color.rgb(241, 118, 10));
        beakBottom.setStroke(Color.rgb(145, 82, 0));
        beakBottom.setStrokeWidth(2);

        Circle leftEye = new Circle(6, -12, 13, Color.WHITE);
        Circle rightEye = new Circle(27, -12, 13, Color.WHITE);
        leftEye.setStroke(Color.rgb(35, 35, 35));
        rightEye.setStroke(Color.rgb(35, 35, 35));
        leftEye.setStrokeWidth(2);
        rightEye.setStrokeWidth(2);

        leftPupil = new Circle(10, -9, 5.1, Color.BLACK);
        rightPupil = new Circle(23, -9, 5.1, Color.BLACK);

        Polygon leftBrow = new Polygon(
                -8, -31,
                24, -21,
                21, -12,
                -10, -20
        );
        Polygon rightBrow = new Polygon(
                15, -21,
                46, -31,
                48, -21,
                17, -12
        );
        leftBrow.setFill(Color.rgb(46, 19, 9));
        rightBrow.setFill(Color.rgb(46, 19, 9));
        browGroup.getChildren().addAll(leftBrow, rightBrow);

        Ellipse shine = new Ellipse(-16, -18, 14, 8);
        shine.setFill(Color.rgb(255, 220, 205, 0.42));
        shine.setRotate(-28);

        root.getChildren().addAll(
                bodyGlow,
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
        wingGroup.setRotate(-26 + flap * 28);
        wingGroup.setScaleY(0.9 + (flap + 1) * 0.17);
        wingGroup.setScaleX(0.96 + (flap + 1) * 0.05);
        wingGroup.setTranslateY(4 + flap * 5);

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
