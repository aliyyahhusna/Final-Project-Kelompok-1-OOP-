
package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;

public final class GameOverScreen {

    private static final double CENTER_X =
            Constants.WIDTH / 2.0;

    // FONT
    private static final String TITLE_FONT = "Bungee";
    private static final String BODY_FONT = "Changa One";

    // COLOR PALETTE
    private static final Color DARK_BROWN =
            Color.web("#4A3028");

    private static final Color BROWN =
            Color.web("#654331");

    private static final Color BROWN_LIGHT =
            Color.web("#B28D78");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color GOLD_DARK =
            Color.web("#D9A64C");

    private static final Color CREAM =
            Color.web("#FFF0C5");

    // BACKGROUND
    private final ParallaxBackground background =
            new ParallaxBackground();

    // IMAGE ASSETS
    private final Image home;
    private final Image homeHover;

    private final Image replay;
    private final Image replayHover;

    private final Image starActive;
    private final Image starInactive;

    private final Image scorePanel;

    // CONSTRUCTOR
    public GameOverScreen() {

        home = loadImage("home.png");
        homeHover = loadImage("home_hover.png");

        replay = loadImage("replay.png");
        replayHover = loadImage("replay_hover.png");

        starActive = loadImage("star_active.png");
        starInactive = loadImage("star_inactive.png");

        scorePanel = loadImage("score_panel.png");
    }

    // LOAD IMAGE
    private Image loadImage(String filename) {

        String path =
                "/images/ui/gameover/" + filename;

        try (InputStream stream =
                     getClass().getResourceAsStream(path)) {

            if (stream == null) {

                System.err.println(
                        "Asset tidak ditemukan: " + path
                );

                return null;
            }

            return new Image(stream);

        } catch (Exception e) {

            System.err.println(
                    "Gagal memuat asset: " + filename
            );

            return null;
        }
    }

    // MAIN DRAW
    public void draw(
            GraphicsContext gc,
            int score,
            int selectedButton,
            double animationTime,
            String saveStatus
    ) {

        gc.save();

        // BACKGROUND
        background.draw(gc, 0);

        gc.setFill(Color.rgb(10, 31, 55, 0.30));

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        gc.setTextAlign(TextAlignment.CENTER);

        // MAIN PANEL
        double panelW = 620;
        double panelH = 550;

        double panelX = CENTER_X - panelW / 2;
        double panelY = 85;

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.35));

        gc.fillRoundRect(
                panelX + 7,
                panelY + 9,
                panelW,
                panelH,
                34,
                34
        );

        // Main brown panel
        gc.setFill(BROWN);

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );

        // Dark brown outer border
        gc.setStroke(DARK_BROWN);
        gc.setLineWidth(5);

        gc.strokeRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );

        // Inner highlight
        gc.setStroke(
                Color.rgb(255, 228, 172, 0.38)
        );

        gc.setLineWidth(2);

        gc.strokeRoundRect(
                panelX + 7,
                panelY + 7,
                panelW - 14,
                panelH - 14,
                27,
                27
        );

        // Gold accent
        gc.setFill(GOLD_DARK);

        gc.fillRoundRect(
                CENTER_X - 65,
                panelY,
                130,
                7,
                7,
                7
        );

        // GAME OVER TITLE
        double titleY =
                180 + Math.sin(animationTime * 1.5) * 3;

        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.BOLD,
                55
        ));

        // Brown shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "GAME OVER",
                CENTER_X + 3,
                titleY + 3
        );

        // Gold title
        gc.setFill(GOLD);

        gc.fillText(
                "GAME OVER",
                CENTER_X,
                titleY
        );

        // STARS
        drawStars(
                gc,
                score,
                animationTime
        );

        // FINAL SCORE
        drawScorePanel(gc, score);

        // HOME BUTTON
        drawButton(
                gc,
                home,
                homeHover,
                CENTER_X - 140,
                485,
                selectedButton == 0,
                "HOME"
        );

        // REPLAY BUTTON
        drawButton(
                gc,
                replay,
                replayHover,
                CENTER_X + 15,
                485,
                selectedButton == 1,
                "REPLAY"
        );

        // KEYBOARD INSTRUCTIONS
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                18
        ));

        // Shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "←  →  SELECT     |     ENTER  CONFIRM",
                CENTER_X + 2,
                687
        );

        // Cream text
        gc.setFill(CREAM);

        gc.fillText(
                "←  →  SELECT     |     ENTER  CONFIRM",
                CENTER_X,
                685
        );

        gc.restore();
    }

    // DRAW STARS
    private void drawStars(
            GraphicsContext gc,
            int score,
            double animationTime
    ) {

        int starCount = getStarCount(score);

        double[] centers = {
                CENTER_X - 130,
                CENTER_X,
                CENTER_X + 130
        };

        double[] sizes = {
                88,
                104,
                88
        };

        for (int i = 0; i < 3; i++) {

            Image star = i < starCount
                    ? starActive
                    : starInactive;

            if (star == null) {
                continue;
            }

            double size = sizes[i];

            double x = centers[i] - size / 2;

            double y = 225 + (104 - size) / 2;

            double alpha = Math.max(
                    0,
                    Math.min(
                            1,
                            (animationTime - i * 0.25) / 0.4
                    )
            );

            gc.save();

            gc.setGlobalAlpha(alpha);

            drawImageFit(
                    gc,
                    star,
                    x,
                    y,
                    size,
                    size
            );

            gc.restore();
        }
    }

    // SCORE PANEL
    private void drawScorePanel(
            GraphicsContext gc,
            int score
    ) {

        double x = CENTER_X - 225;
        double y = 350;

        double width = 450;
        double height = 115;

        if (scorePanel != null) {

            drawImageFit(
                    gc,
                    scorePanel,
                    x,
                    y,
                    width,
                    height
            );

        } else {

            gc.setFill(BROWN_LIGHT);

            gc.fillRoundRect(
                    x,
                    y,
                    width,
                    height,
                    22,
                    22
            );

            gc.setStroke(DARK_BROWN);
            gc.setLineWidth(3);

            gc.strokeRoundRect(
                    x,
                    y,
                    width,
                    height,
                    22,
                    22
            );
        }

        // Star icon
        if (starActive != null) {

            drawImageFit(
                    gc,
                    starActive,
                    x + 105,
                    y + 18,
                    70,
                    65
            );
        }

        double scoreX = x + 280;

        // FINAL SCORE
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                23
        ));

        gc.setFill(DARK_BROWN);

        gc.fillText(
                "FINAL SCORE",
                scoreX + 2,
                y + 45
        );

        gc.setFill(GOLD);

        gc.fillText(
                "FINAL SCORE",
                scoreX,
                y + 43
        );

        // SCORE NUMBER
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                38
        ));

        gc.setFill(DARK_BROWN);

        gc.fillText(
                String.valueOf(score),
                scoreX + 2,
                y + 89
        );

        gc.setFill(GOLD);

        gc.fillText(
                String.valueOf(score),
                scoreX,
                y + 87
        );
    }

    // BUTTON
    private void drawButton(
            GraphicsContext gc,
            Image normal,
            Image hover,
            double x,
            double y,
            boolean selected,
            String label
    ) {

        double boxW = 125;
        double boxH = 88;

        Image image = selected && hover != null
                ? hover
                : normal;

        if (image != null) {

            drawImageFit(
                    gc,
                    image,
                    x,
                    y,
                    boxW,
                    boxH
            );

        } else {

            gc.setFill(DARK_BROWN);

            gc.fillRoundRect(
                    x,
                    y,
                    boxW,
                    boxH,
                    18,
                    18
            );

            gc.setFill(GOLD);

            gc.fillRoundRect(
                    x + 6,
                    y + 6,
                    boxW - 12,
                    boxH - 12,
                    14,
                    14
            );
        }

        // Button label
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                23
        ));

        // Brown shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                label,
                x + boxW / 2 + 2,
                607
        );

        // Gold text
        gc.setFill(GOLD);

        gc.fillText(
                label,
                x + boxW / 2,
                605
        );
    }

    // IMAGE FIT
    private void drawImageFit(
            GraphicsContext gc,
            Image image,
            double x,
            double y,
            double boxW,
            double boxH
    ) {

        if (image == null) {
            return;
        }

        double imageW = image.getWidth();
        double imageH = image.getHeight();

        if (imageW <= 0 || imageH <= 0) {
            return;
        }

        double scale = Math.min(
                boxW / imageW,
                boxH / imageH
        );

        double drawW = imageW * scale;
        double drawH = imageH * scale;

        double drawX = x + (boxW - drawW) / 2;
        double drawY = y + (boxH - drawH) / 2;

        gc.drawImage(
                image,
                drawX,
                drawY,
                drawW,
                drawH
        );
    }

    // STAR RATING
    private int getStarCount(int score) {

        if (score >= 300) {
            return 3;
        }

        if (score >= 100) {
            return 2;
        }

        if (score > 0) {
            return 1;
        }

        return 0;
    }
}
