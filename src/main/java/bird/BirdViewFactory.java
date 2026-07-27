package bird;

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

public final class BirdViewFactory {

    // =====================================================
    // UI CREATION
    // =====================================================

    private static final double SPRITE_WIDTH = 92;

    // Prevents creating utility class instances.
    private BirdViewFactory() {
    }

    // Builds the complete bird visual structure.
    public static BirdVisual createBirdVisual() {
        BirdVisual visual = new BirdVisual();
        applyRootShadow(visual.root);
        styleAuras(visual);

        Image spriteImage = loadImageAsset("bird-modern.png");
        if (spriteImage != null) {
            visual.usingSprite = true;
            visual.coreGroup.getChildren().add(createSpriteView(spriteImage));
        } else {
            visual.usingSprite = false;
            visual.coreGroup.getChildren().add(createFallbackBirdArt(visual));
        }

        visual.root.getChildren().addAll(visual.glowAura, visual.bottomShadow, visual.wingAura, visual.coreGroup);
        return visual;
    }

    // Applies the shadow around the bird root.
    private static void applyRootShadow(Group root) {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(20);
        shadow.setOffsetX(4);
        shadow.setOffsetY(9);
        shadow.setColor(Color.rgb(48, 8, 16, 0.32));
        root.setEffect(shadow);
    }

    // Applies the glow and wing aura styling.
    private static void styleAuras(BirdVisual visual) {
        visual.glowAura.setFill(new RadialGradient(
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

        visual.wingAura.setFill(new RadialGradient(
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
        visual.wingAura.setRotate(-18);

        visual.bottomShadow.setFill(Color.rgb(18, 32, 64, 0.18));
    }

    // Creates the sprite image view when the bird image is available.
    private static ImageView createSpriteView(Image spriteImage) {
        ImageView spriteView = new ImageView(spriteImage);
        spriteView.setPreserveRatio(true);
        spriteView.setFitWidth(SPRITE_WIDTH);
        spriteView.setLayoutX(-SPRITE_WIDTH / 2.0);
        spriteView.setLayoutY(-SPRITE_WIDTH / 2.0 - 3);
        return spriteView;
    }

    // Builds the fallback bird art when the image resource is missing.
    private static Group createFallbackBirdArt(BirdVisual visual) {
        Group fallbackRoot = new Group();

        Circle bodyGlow = new Circle(0, 2, 45);
        bodyGlow.setFill(Color.rgb(255, 170, 110, 0.12));

        Polygon tailBack = new Polygon(-34, -6, -68, -28, -53, -3, -68, 23, -31, 12);
        tailBack.setFill(Color.rgb(148, 8, 24));

        Polygon tailFront = new Polygon(-29, -2, -57, -20, -47, -1, -59, 15, -26, 10);
        tailFront.setFill(Color.rgb(224, 45, 65));

        Circle body = new Circle(0, 0, 41);
        body.setFill(new RadialGradient(
                0, 0, -0.25, -0.35, 1, true, CycleMethod.NO_CYCLE,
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
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 133, 103)),
                new Stop(0.5, Color.rgb(218, 36, 52)),
                new Stop(1, Color.rgb(122, 4, 14))
        ));
        wingBack.setStroke(Color.rgb(92, 4, 12));
        wingBack.setStrokeWidth(2);

        Ellipse wingFront = new Ellipse(-16, 8, 10, 17);
        wingFront.setFill(Color.rgb(255, 167, 130, 0.3));

        Polygon wingTip = new Polygon(-24, 9, -38, 19, -22, 28);
        wingTip.setFill(Color.rgb(177, 20, 34));

        visual.fallbackWingGroup.getChildren().setAll(wingBack, wingFront, wingTip);
        visual.fallbackWingGroup.setTranslateX(-7);
        visual.fallbackWingGroup.setTranslateY(4);

        Polygon featherOne = new Polygon(-14, -32, -8, -60, 0, -31);
        Polygon featherTwo = new Polygon(-1, -36, 11, -64, 14, -30);
        featherOne.setFill(Color.rgb(169, 12, 28));
        featherTwo.setFill(Color.rgb(213, 25, 35));
        featherOne.setStroke(Color.rgb(95, 0, 10));
        featherTwo.setStroke(Color.rgb(95, 0, 10));

        Polygon beakTop = new Polygon(20, -5, 60, 0, 20, 10);
        beakTop.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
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

        visual.leftPupil = new Circle(10, -9, 5.1, Color.BLACK);
        visual.rightPupil = new Circle(23, -9, 5.1, Color.BLACK);

        Polygon leftBrow = new Polygon(-8, -31, 24, -21, 21, -12, -10, -20);
        Polygon rightBrow = new Polygon(15, -21, 46, -31, 48, -21, 17, -12);
        leftBrow.setFill(Color.rgb(46, 19, 9));
        rightBrow.setFill(Color.rgb(46, 19, 9));
        visual.fallbackBrowGroup.getChildren().setAll(leftBrow, rightBrow);

        Ellipse shine = new Ellipse(-16, -18, 14, 8);
        shine.setFill(Color.rgb(255, 220, 205, 0.42));
        shine.setRotate(-28);

        fallbackRoot.getChildren().addAll(
                bodyGlow, tailBack, tailFront, visual.fallbackWingGroup, body, cheek, belly, shine,
                featherOne, featherTwo, beakTop, beakBottom, leftEye, rightEye,
                visual.leftPupil, visual.rightPupil, visual.fallbackBrowGroup
        );

        return fallbackRoot;
    }

    // Loads the bird image from resources or the development folder.
    private static Image loadImageAsset(String fileName) {
        URL resource = BirdViewFactory.class.getResource("/images/icons/" + fileName);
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
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // Bird input is handled by GamePane.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains bird visual creation only.

    public static class BirdVisual {

        // =====================================================
        // UI CREATION
        // =====================================================

        public final Group root = new Group();
        public final Group coreGroup = new Group();
        public final Ellipse wingAura = new Ellipse(-15, 14, 26, 16);
        public final Ellipse glowAura = new Ellipse(0, 8, 54, 48);
        public final Ellipse bottomShadow = new Ellipse(0, 45, 22, 7);
        public final Group fallbackWingGroup = new Group();
        public final Group fallbackBrowGroup = new Group();
        public Circle leftPupil;
        public Circle rightPupil;
        public boolean usingSprite;

        // Stores JavaFX nodes used by Bird movement animation.
        private BirdVisual() {
        }
    }
}
