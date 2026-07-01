import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.Node;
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
import javafx.scene.shape.Rectangle;

import java.io.File;
import java.net.URL;

public class Bird {

    private static final double SPRITE_WIDTH = 52;
    private static final double HITBOX_WIDTH = 34;
    private static final double HITBOX_HEIGHT = 28;

    private final Group root = new Group();
    private final Group fallbackShape = new Group();
    private double velocityY;

    public Bird(double x, double y) {
        Node visual = createVisual();
        root.getChildren().add(visual);
        setPosition(x, y);
    }

    private Node createVisual() {
        Image sprite = loadSprite();
        if (sprite != null) {
            ImageView imageView = new ImageView(sprite);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(SPRITE_WIDTH);
            imageView.setTranslateX(-SPRITE_WIDTH / 2.0);
            imageView.setTranslateY(-SPRITE_WIDTH / 2.0);

            DropShadow shadow = new DropShadow();
            shadow.setRadius(7);
            shadow.setOffsetY(3);
            shadow.setColor(Color.rgb(90, 0, 0, 0.35));
            imageView.setEffect(shadow);
            return imageView;
        }

        createFallbackBird();
        return fallbackShape;
    }

    private Image loadSprite() {
        URL resource = getClass().getResource("/images/bird.png");
        if (resource != null) {
            return new Image(resource.toExternalForm(), true);
        }

        String[] paths = {
                "src/main/resources/images/bird.png",
                "main/src/main/resources/images/bird.png"
        };

        for (String path : paths) {
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), true);
            }
        }

        return null;
    }

    private void createFallbackBird() {
        DropShadow softShadow = new DropShadow();
        softShadow.setRadius(8);
        softShadow.setOffsetY(3);
        softShadow.setColor(Color.rgb(90, 0, 0, 0.35));
        fallbackShape.setEffect(softShadow);

        Polygon tail = new Polygon(
                -20, -5,
                -35, -13,
                -29, -1,
                -36, 9,
                -20, 7
        );
        tail.setFill(Color.rgb(150, 12, 22));
        tail.setStroke(Color.rgb(95, 0, 10));
        tail.setStrokeWidth(2);

        Circle body = new Circle(0, 0, 24);
        body.setFill(new RadialGradient(
                0, 0,
                -0.3, -0.3,
                0.9,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 100, 75)),
                new Stop(0.55, Color.rgb(220, 30, 38)),
                new Stop(1, Color.rgb(150, 10, 24))
        ));
        body.setStroke(Color.rgb(105, 0, 15));
        body.setStrokeWidth(2.4);

        Polygon beakTop = new Polygon(12, -5, 36, 0, 12, 7);
        beakTop.setFill(new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 235, 79)),
                new Stop(1, Color.rgb(255, 139, 0))
        ));

        Polygon beakBottom = new Polygon(11, 5, 28, 14, 10, 15);
        beakBottom.setFill(Color.rgb(239, 118, 0));

        Circle leftEye = new Circle(4, -8, 7, Color.WHITE);
        Circle rightEye = new Circle(16, -8, 7, Color.WHITE);
        Circle leftPupil = new Circle(6, -6, 2.4, Color.BLACK);
        Circle rightPupil = new Circle(14, -6, 2.4, Color.BLACK);

        Rectangle leftBrow = new Rectangle(-1, -18, 18, 4);
        Rectangle rightBrow = new Rectangle(10, -18, 18, 4);
        leftBrow.setFill(Color.BLACK);
        rightBrow.setFill(Color.BLACK);
        leftBrow.setRotate(18);
        rightBrow.setRotate(-18);

        Polygon featherOne = new Polygon(-10, -20, -4, -37, 1, -21);
        Polygon featherTwo = new Polygon(0, -21, 8, -37, 10, -20);
        featherOne.setFill(Color.rgb(170, 10, 22));
        featherTwo.setFill(Color.rgb(190, 15, 24));

        fallbackShape.getChildren().addAll(
                tail, featherOne, featherTwo, body, beakTop, beakBottom,
                leftEye, rightEye, leftPupil, rightPupil, leftBrow, rightBrow
        );
    }

    public void update() {
        velocityY += GamePane.GRAVITY;
        root.setLayoutY(root.getLayoutY() + velocityY);
        root.setRotate(Math.max(-20, Math.min(38, velocityY * 3.1)));
    }

    public void jump() {
        velocityY = GamePane.JUMP_STRENGTH;
    }

    public void reset(double x, double y) {
        velocityY = 0;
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
