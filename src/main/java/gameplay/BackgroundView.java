package gameplay;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.io.File;
import java.net.URL;

public class BackgroundView {

    // =====================================================
    // UI CREATION
    // =====================================================

    private final int width;
    private final int height;
    private final double groundHeight;
    private final Canvas canvas;
    private final GraphicsContext graphics;
    private final Image backgroundImage;

    // Builds the background canvas and loads the preferred image.
    public BackgroundView(int width, int height, double groundHeight) {
        this.width = width;
        this.height = height;
        this.groundHeight = groundHeight;
        canvas = new Canvas(width, height);
        graphics = canvas.getGraphicsContext2D();

        Image premiumBackground = loadImageAsset("background-modern-v2.png");
        backgroundImage = premiumBackground != null ? premiumBackground : loadImageAsset("background-modern.png");
    }

    // Returns the canvas node used by the game pane.
    public Canvas getCanvas() {
        return canvas;
    }

    // Draws the background image or fallback background art.
    public void draw(double animationTime, double groundScroll) {
        if (backgroundImage != null) {
            graphics.drawImage(backgroundImage, 0, 0, width, height);
            graphics.setFill(new LinearGradient(
                    0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(20, 60, 130, 0.14)),
                    new Stop(0.55, Color.rgb(0, 0, 0, 0)),
                    new Stop(1, Color.rgb(18, 76, 54, 0.08))
            ));
            graphics.fillRect(0, 0, width, height);
        } else {
            drawSky();
            drawFarLight();
            drawClouds(animationTime);
            drawCitySilhouette();
            drawFloatingIslands(animationTime);
            drawFarMountains();
            drawNearMountains();
            drawForestBand();
            drawGround(groundScroll);
        }
    }

    // Loads a background image from resources or the development folder.
    private Image loadImageAsset(String fileName) {
        URL resource = getClass().getResource("/images/backgrounds/" + fileName);
        if (resource != null) {
            return new Image(resource.toExternalForm(), true);
        }

        String[] possiblePaths = {
                "src/main/resources/images/backgrounds/" + fileName
        };

        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                return new Image(file.toURI().toString(), true);
            }
        }

        return null;
    }

    // Draws the fallback sky gradient.
    private void drawSky() {
        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(63, 113, 224)),
                new Stop(0.28, Color.rgb(111, 186, 255)),
                new Stop(0.58, Color.rgb(148, 240, 238)),
                new Stop(1, Color.rgb(255, 212, 163))
        ));
        graphics.fillRect(0, 0, width, height);
    }

    // Draws the fallback sun glow and light shapes.
    private void drawFarLight() {
        graphics.setFill(new RadialGradient(
                0, 0,
                0.82, 0.18,
                0.26,
                true,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 246, 171, 0.98)),
                new Stop(0.4, Color.rgb(255, 222, 143, 0.65)),
                new Stop(1, Color.rgb(255, 222, 143, 0))
        ));
        graphics.fillOval(700, 12, 210, 210);

        graphics.setFill(Color.rgb(255, 255, 255, 0.08));
        graphics.fillOval(-120, -40, 340, 180);
        graphics.fillOval(320, 10, 420, 140);
    }

    // Draws the fallback floating islands.
    private void drawFloatingIslands(double animationTime) {
        drawIsland(120 + Math.sin(animationTime * 0.22) * 10, 160, 0.78);
        drawIsland(702 + Math.sin(animationTime * 0.17) * 12, 148, 0.92);
    }

    // Draws one fallback floating island.
    private void drawIsland(double x, double y, double scale) {
        graphics.setFill(Color.rgb(95, 196, 122));
        graphics.fillOval(x, y, 138 * scale, 32 * scale);
        graphics.setFill(Color.rgb(72, 132, 101));
        graphics.fillRoundRect(x + 18 * scale, y + 12 * scale, 92 * scale, 30 * scale, 18, 18);
        graphics.setFill(Color.rgb(103, 82, 66));
        graphics.fillPolygon(
                new double[]{x + 18 * scale, x + 42 * scale, x + 64 * scale, x + 90 * scale, x + 110 * scale},
                new double[]{y + 24 * scale, y + 52 * scale, y + 36 * scale, y + 60 * scale, y + 22 * scale},
                5
        );
        graphics.setFill(Color.rgb(46, 146, 88));
        graphics.fillOval(x + 24 * scale, y - 10 * scale, 24 * scale, 20 * scale);
        graphics.fillOval(x + 46 * scale, y - 18 * scale, 30 * scale, 26 * scale);
        graphics.fillOval(x + 72 * scale, y - 8 * scale, 26 * scale, 18 * scale);
        graphics.setFill(Color.rgb(136, 245, 167, 0.35));
        graphics.fillOval(x + 18 * scale, y + 6 * scale, 86 * scale, 8 * scale);
    }

    // Draws the fallback clouds.
    private void drawClouds(double animationTime) {
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
        drawCloud(42 + Math.sin(animationTime * 0.24) * 20, 102, 1.1);
        drawCloud(272 + Math.sin(animationTime * 0.21) * 16, 174, 0.98);
        drawCloud(585 + Math.sin(animationTime * 0.17) * 24, 86, 1.24);
        drawCloud(828 + Math.sin(animationTime * 0.19) * 18, 152, 0.82);
    }

    // Draws one fallback cloud.
    private void drawCloud(double x, double y, double scale) {
        graphics.fillOval(x, y, 90 * scale, 42 * scale);
        graphics.fillOval(x + 35 * scale, y - 18 * scale, 78 * scale, 56 * scale);
        graphics.fillOval(x + 82 * scale, y, 86 * scale, 40 * scale);
        graphics.setFill(Color.rgb(215, 240, 255, 0.33));
        graphics.fillOval(x + 20 * scale, y + 24 * scale, 120 * scale, 12 * scale);
        graphics.setFill(Color.rgb(255, 255, 255, 0.95));
    }

    // Draws the fallback distant city shapes.
    private void drawCitySilhouette() {
        double baseY = height - groundHeight - 42;
        graphics.setFill(Color.rgb(83, 171, 214, 0.18));
        for (int i = 0; i < 8; i++) {
            double x = 40 + i * 118;
            double buildingHeight = 50 + (i % 4) * 24;
            graphics.fillRoundRect(x, baseY - buildingHeight, 52, buildingHeight, 8, 8);
            graphics.fillRoundRect(x + 18, baseY - buildingHeight - 18, 18, 18, 6, 6);
        }
    }

    // Draws the fallback far mountains.
    private void drawFarMountains() {
        double groundTop = height - groundHeight;
        graphics.setFill(Color.rgb(121, 136, 214, 0.55));
        graphics.fillPolygon(
                new double[]{-80, 90, 255, 400, 580, 760, 930, 1090},
                new double[]{groundTop - 8, groundTop - 170, groundTop - 70, groundTop - 220, groundTop - 88, groundTop - 204, groundTop - 96, groundTop - 10},
                8
        );
        graphics.setFill(Color.rgb(255, 255, 255, 0.14));
        graphics.fillPolygon(
                new double[]{68, 140, 194, 246},
                new double[]{groundTop - 148, groundTop - 188, groundTop - 136, groundTop - 98},
                4
        );
    }

    // Draws the fallback near mountains.
    private void drawNearMountains() {
        double groundTop = height - groundHeight;
        graphics.setFill(Color.rgb(84, 166, 180));
        graphics.fillPolygon(
                new double[]{-80, 110, 290, 446, 612, 826, 1040},
                new double[]{groundTop + 10, groundTop - 122, groundTop - 26, groundTop - 162, groundTop - 52, groundTop - 174, groundTop + 14},
                7
        );

        graphics.setFill(Color.rgb(123, 213, 195, 0.24));
        graphics.fillPolygon(
                new double[]{90, 160, 252, 320},
                new double[]{groundTop - 102, groundTop - 122, groundTop - 76, groundTop - 44},
                4
        );
    }

    // Draws the fallback forest band.
    private void drawForestBand() {
        double groundTop = height - groundHeight;

        graphics.setFill(Color.rgb(84, 196, 118));
        graphics.fillOval(-120, groundTop - 120, 410, 198);
        graphics.setFill(Color.rgb(58, 168, 117));
        graphics.fillOval(160, groundTop - 154, 520, 252);
        graphics.setFill(Color.rgb(106, 216, 142));
        graphics.fillOval(612, groundTop - 112, 420, 192);

        for (int i = 0; i < 9; i++) {
            double treeX = 55 + i * 105;
            graphics.setFill(Color.rgb(108, 76, 44));
            graphics.fillRoundRect(treeX, groundTop - 72, 16, 72, 8, 8);
            graphics.setFill(Color.rgb(35, 135, 86));
            graphics.fillOval(treeX - 28, groundTop - 126, 70, 64);
            graphics.setFill(Color.rgb(65, 184, 110));
            graphics.fillOval(treeX - 10, groundTop - 142, 58, 56);
            graphics.setFill(Color.rgb(140, 244, 186, 0.28));
            graphics.fillOval(treeX - 8, groundTop - 122, 34, 12);
        }
    }

    // Draws the fallback scrolling ground.
    private void drawGround(double groundScroll) {
        double groundTop = height - groundHeight;

        graphics.setFill(Color.rgb(57, 188, 98));
        graphics.fillRect(0, groundTop, width, 28);

        graphics.setFill(Color.rgb(156, 242, 120));
        for (double x = -groundScroll; x < width; x += 30) {
            graphics.fillOval(x, groundTop + 4, 30, 14);
        }

        graphics.setFill(new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(235, 195, 118)),
                new Stop(1, Color.rgb(170, 123, 74))
        ));
        graphics.fillRect(0, groundTop + 28, width, groundHeight - 28);

        graphics.setFill(Color.rgb(152, 105, 57, 0.72));
        for (double x = -groundScroll; x < width + 60; x += 46) {
            graphics.fillRoundRect(x, groundTop + 56, 24, 6, 6, 6);
            graphics.fillOval(x + 30, groundTop + 76, 8, 4);
        }

        for (int i = 0; i < 14; i++) {
            double flowerX = (i * 78 + groundScroll * 0.6) % (width + 40) - 20;
            double flowerY = groundTop - 2 - (i % 3) * 2;
            graphics.setFill(i % 3 == 0 ? Color.rgb(255, 132, 198) : i % 3 == 1 ? Color.rgb(255, 219, 84) : Color.rgb(169, 146, 255));
            graphics.fillOval(flowerX, flowerY, 6, 6);
            graphics.fillOval(flowerX + 6, flowerY + 1, 5, 5);
            graphics.setFill(Color.rgb(72, 150, 63));
            graphics.fillRect(flowerX + 4, flowerY + 5, 1.5, 7);
        }
    }

    // =====================================================
    // USER INPUT AND EVENT HANDLERS
    // =====================================================

    // This view has no direct input handlers.

    // =====================================================
    // GAME LOGIC
    // =====================================================

    // This class contains rendering code only.
}
