package bird;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.shape.Ellipse;

public class Bird {

    // =====================================================
    // UI AND DESIGN
    // =====================================================

    private static final double HITBOX_WIDTH = 50;
    private static final double HITBOX_HEIGHT = 44;

    private final BirdViewFactory.BirdVisual visual;
    private final Group root;
    private final Group coreGroup;
    private final Ellipse wingAura;
    private final Ellipse glowAura;
    private final Ellipse bottomShadow;

    // =====================================================
    // USER INPUT AND CONTROLS
    // =====================================================

    // Jump input is handled by GamePane and applied here.

    // =====================================================
    // LOGIC AND BEHAVIOR
    // =====================================================

    private double velocityY;
    private double flapTime;

    // Creates the bird view at the starting position.
    public Bird(double x, double y) {
        visual = BirdViewFactory.createBirdVisual();
        root = visual.root;
        coreGroup = visual.coreGroup;
        wingAura = visual.wingAura;
        glowAura = visual.glowAura;
        bottomShadow = visual.bottomShadow;
        setPosition(x, y);
    }

    // Updates the bird's falling movement and animation.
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

        if (visual.usingSprite) {
            coreGroup.setScaleX(0.985 + liftPulse * 0.05);
            coreGroup.setScaleY(1.02 - liftPulse * 0.06 + Math.max(0, velocityY) * 0.004);
            coreGroup.setTranslateY(-2 + flap * 2.2);
        } else {
            visual.fallbackWingGroup.setRotate(-26 + flap * 28);
            visual.fallbackWingGroup.setScaleY(0.9 + (flap + 1) * 0.17);
            visual.fallbackWingGroup.setScaleX(0.96 + (flap + 1) * 0.05);
            visual.fallbackWingGroup.setTranslateY(4 + flap * 5);

            visual.fallbackBrowGroup.setTranslateY(Math.max(-2, Math.min(3, velocityY * 0.28)));
            visual.leftPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));
            visual.rightPupil.setTranslateY(Math.max(-1.2, Math.min(2.5, velocityY * 0.22)));
        }

        root.setRotate(Math.max(-30, Math.min(44, velocityY * 3.45)));
    }

    // Makes the bird jump upward.
    public void jump(double jumpStrength) {
        velocityY = jumpStrength;
        flapTime += 0.85;
    }

    // Resets the bird movement, animation, and position.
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

        if (!visual.usingSprite) {
            visual.fallbackWingGroup.setRotate(-18);
            visual.fallbackWingGroup.setScaleY(1);
            visual.fallbackWingGroup.setScaleX(1);
            visual.fallbackWingGroup.setTranslateY(4);
            visual.fallbackBrowGroup.setTranslateY(0);
            visual.leftPupil.setTranslateY(0);
            visual.rightPupil.setTranslateY(0);
        }

        root.setRotate(0);
        setPosition(x, y);
    }

    // Places the bird view at the requested coordinates.
    private void setPosition(double x, double y) {
        root.setLayoutX(x);
        root.setLayoutY(y);
    }

    // Returns the JavaFX view for the bird.
    public Group getView() {
        return root;
    }

    // Returns the smaller collision box used by the game.
    public Bounds getBounds() {
        return new BoundingBox(
                root.getLayoutX() - HITBOX_WIDTH / 2.0,
                root.getLayoutY() - HITBOX_HEIGHT / 2.0,
                HITBOX_WIDTH,
                HITBOX_HEIGHT
        );
    }
}
