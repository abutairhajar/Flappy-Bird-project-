package bird;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;

import java.io.File;
import java.net.URL;

public class Bird {


    private static final double HITBOX_WIDTH = 50;
    private static final double HITBOX_HEIGHT = 44;
    private static final double SPRITE_WIDTH = 92;

    private final Group root = new Group();
    private final Group coreGroup = new Group();
    private final Ellipse wingAura = new Ellipse(-15, 14, 26, 16);
    private final Ellipse glowAura = new Ellipse(0, 8, 54, 48);
    private final Ellipse bottomShadow = new Ellipse(0, 45, 22, 7);
    private final Group fallbackWingGroup = new Group();
    private final Group fallbackBrowGroup = new Group();
    private Circle leftPupil;
    private Circle rightPupil;
    private boolean usingSprite;

    // =====================================================
    // BIRD SPEED & PHYSICS
    // =====================================================

    private double velocityY;
    private double flapTime;

    // =====================================================
    // BIRD INITIALIZATION
    // =====================================================

    public Bird(double x, double y) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetX(4);
        shadow.setOffsetY(9);
        shadow.setColor(Color.rgb(48, 8, 16, 0.32));
        root.setEffect(shadow);

        glowAura.setFill(new RadialGradient(
                0,
                0,
                -0.15,
                -0.2,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 192, 96, 0.22)),
                new Stop(0.45, Color.rgb(255, 92, 74, 0.16)),
                new Stop(1, Color.rgb(255, 92, 74, 0))
        ));

        wingAura.setFill(new RadialGradient(
                0,
                0,
                0.22,
                0.3,
                1,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 145, 108, 0.48)),
                new Stop(0.65, Color.rgb(222, 32, 54, 0.26)),
                new Stop(1, Color.rgb(222, 32, 54, 0))
        ));
        wingAura.setRotate(-18);

        bottomShadow.setFill(Color.rgb(18, 32, 64, 0.18));

        Image spriteImage = loadImageAsset("bird-modern.png");
        if (spriteImage != null) {
            usingSprite = true;
            ImageView spriteView = new ImageView(spriteImage);
            spriteView.setPreserveRatio(true);
            spriteView.setFitWidth(SPRITE_WIDTH);
            spriteView.setLayoutX(-SPRITE_WIDTH / 2.0);
            spriteView.setLayoutY(-SPRITE_WIDTH / 2.0 - 3);
            coreGroup.getChildren().add(spriteView);
        } else {
            usingSprite = false;
            coreGroup.getChildren().add(createFallbackBirdArt());
        }

        root.getChildren().addAll(glowAura, bottomShadow, wingAura, coreGroup);
        setPosition(x, y);
    }

    // =====================================================
    // BIRD MOVEMENT
    // =====================================================

    public void update(double gravity, double deltaTime) {
        velocityY += gravity;
        root.setLayoutY(root.getLayoutY() + velocityY);

        flapTime += deltaTime * (6.8 + Math.abs(velocityY) * 0.2);
        double flap = Math.sin(flapTime);
        double liftPulse = (flap + 1) * 0.5;

        wingAura.setScaleX(0.92 + liftPulse * 0.18);
        wingAura.setScaleY(0.78 + liftPulse * 0.44);
        wingAura.setTranslateX(-8 - liftPulse * 8);
        wingAura.setTranslateY(4 + flap * 5);
        wingAura.setOpacity(0.14 + liftPulse * 0.24);
        wingAura.setRotate(-18 + flap * 16);

        glowAura.setScaleX(0.97 + liftPulse * 0.06);
        glowAura.setScaleY(0.94 + liftPulse * 0.1);
        glowAura.setOpacity(0.2 + Math.max(0, velocityY) * 0.008);

        bottomShadow.setScaleX(0.94 + Math.max(0, velocityY) * 0.01);
        bottomShadow.setScaleY(0.92 - Math.min(0.2, Math.abs(velocityY) * 0.01));
        bottomShadow.setOpacity(0.14 + Math.min(0.1, Math.abs(velocityY) * 0.01));

        if (usingSprite) {
            coreGroup.setScaleX(0.985 + liftPulse * 0.05);
            coreGroup.setScaleY(1.02 - liftPulse * 0.06 + Math.max(0, velocityY) * 0.004);
            coreGroup.setTranslateY(-2 + flap * 2.2);
        } else {
            fallbackWingGroup.setRotate(-26 + flap * 28);
            fallbackWingGroup.setScaleY(0.9 + (flap + 1) * 0.17);
            fallbackWingGroup.setScaleX(0.96 + (flap + 1) * 0.05);
            fallbackWingGroup.setTranslateY(4 + flap * 5);

            fallbackBrowGroup.setTranslateY(Math.max(-2, Math.min(3, velocityY * 0.28)));
            leftPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));
            rightPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));
        }

        root.setRotate(Math.max(-30, Math.min(44, velocityY * 3.45)));
    }

    public void jump(double jumpStrength) {
        velocityY = jumpStrength;
        flapTime += 0.85;
    }

    // =====================================================
    // BIRD RESET
    // =====================================================

    public void reset(double x, double y) {
        velocityY = 0;
        flapTime = 0;
        wingAura.setScaleX(1);
        wingAura.setScaleY(1);
        wingAura.setTranslateX(0);
        wingAura.setTranslateY(0);
        wingAura.setOpacity(0.2);
        glowAura.setScaleX(1);
        glowAura.setScaleY(1);
        glowAura.setOpacity(0.2);
        bottomShadow.setScaleX(1);
        bottomShadow.setScaleY(1);
        bottomShadow.setOpacity(0.16);
        coreGroup.setScaleX(1);
        coreGroup.setScaleY(1);
        coreGroup.setTranslateY(0);

        if (!usingSprite) {
            fallbackWingGroup.setRotate(-18);
            fallbackWingGroup.setScaleY(1);
            fallbackWingGroup.setScaleX(1);
            fallbackWingGroup.setTranslateY(4);
            fallbackBrowGroup.setTranslateY(0);
            leftPupil.setTranslateY(0);
            rightPupil.setTranslateY(0);
        }

        root.setRotate(0);
        setPosition(x, y);
    }

    // =====================================================
    // BIRD APPEARANCE HELPERS
    // =====================================================

    private Group createFallbackBirdArt() {
        Group fallbackRoot = new Group();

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

        fallbackWingGroup.getChildren().setAll(wingBack, wingFront, wingTip);
        fallbackWingGroup.setTranslateX(-7);
        fallbackWingGroup.setTranslateY(4);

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
        fallbackBrowGroup.getChildren().setAll(leftBrow, rightBrow);

        Ellipse shine = new Ellipse(-16, -18, 14, 8);
        shine.setFill(Color.rgb(255, 220, 205, 0.42));
        shine.setRotate(-28);

        fallbackRoot.getChildren().addAll(
                bodyGlow,
                tailBack,
                tailFront,
                fallbackWingGroup,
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
                fallbackBrowGroup
        );

        return fallbackRoot;
    }

    private Image loadImageAsset(String fileName) {
        URL resource = getClass().getResource("/images/icons/" + fileName);
        if (resource != null) {
            return new Image(resource.toExternalForm(), true);
        }

        String[] possiblePaths = {
                "src/main/resources/images/icons/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), true);
            }
        }

        return null;
    }

    // =====================================================
    // BIRD POSITION
    // =====================================================

    private void setPosition(double x, double y) {
        root.setLayoutX(x);
        root.setLayoutY(y);
    }

    public Group getView() {
        return root;
    }

    // =====================================================
    // BIRD COLLISION
    // =====================================================

    public Bounds getBounds() {
        return new BoundingBox(
                root.getLayoutX() - HITBOX_WIDTH / 2.0,
                root.getLayoutY() - HITBOX_HEIGHT / 2.0,
                HITBOX_WIDTH,
                HITBOX_HEIGHT
        );
    }
}
