package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.io.InputStream;

public final class VictoryScreen {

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

    // ASSETS
    private final Image starActive;
    private final Image starInactive;
    private final Image scorePanel;

    // CONFETTI COLORS
    private static final Color[] CONFETTI_COLORS = {
            Color.web("#FFE08A"),
            Color.web("#FFF0C5"),
            Color.web("#D9A64C"),
            Color.web("#8D624B"),
            Color.web("#B28D78")
    };

    // CONFETTI POSITIONS
    private static final double[][] CONFETTI = {
            {80, 40, 0.8},
            {190, 180, 1.1},
            {300, 90, 0.9},
            {420, 280, 1.2},
            {530, 130, 0.7},
            {650, 50, 1.0},
            {760, 210, 1.3},
            {870, 100, 0.8},
            {990, 260, 1.1},
            {1100, 70, 0.9},
            {1200, 190, 1.2},
            {150, 400, 0.9},
            {350, 520, 1.1},
            {570, 450, 0.8},
            {780, 560, 1.2},
            {950, 430, 0.9},
            {1150, 500, 1.0},
            {250, 330, 1.3},
            {480, 600, 0.7},
            {700, 350, 1.1},
            {900, 600, 0.9},
            {1050, 340, 1.2}
    };

    // SPARKLE POSITIONS
    private static final double[][] SPARKLES = {
            {100, 120, 5},
            {250, 250, 4},
            {400, 100, 6},
            {550, 180, 4},
            {720, 90, 5},
            {900, 180, 4},
            {1100, 110, 6},
            {1200, 300, 4},
            {90, 500, 5},
            {300, 620, 4},
            {500, 560, 5},
            {750, 620, 4},
            {950, 520, 6},
            {1150, 600, 5},
            {180, 350, 4},
            {1080, 400, 5}
    };

    // CONSTRUCTOR
    public VictoryScreen() {

        starActive = loadImage("star_active.png");
        starInactive = loadImage("star_inactive.png");
        scorePanel = loadImage("score_panel.png");
    }

    // LOAD ASSETS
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
            int finalScore,
            int selectedButton,
            double animationTime
    ) {

        gc.save();

        // DARK OVERLAY
        gc.setFill(Color.rgb(10, 31, 55, 0.30));

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        // BACKGROUND SPARKLES
        drawSparkles(gc, animationTime);

        // FALLING CONFETTI
        drawConfetti(gc, animationTime);

        gc.setTextAlign(TextAlignment.CENTER);

        // MAIN PANEL
        double panelW = 620;
        double panelH = 550;

        double panelX = CENTER_X - panelW / 2;
        double panelY = 85;

        drawPanel(
                gc,
                panelX,
                panelY,
                panelW,
                panelH
        );

        // VICTORY TITLE
        double titleY =
                165 + Math.sin(animationTime * 1.5) * 3;

        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.BOLD,
                55
        ));

        // SHADOW
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "VICTORY!",
                CENTER_X + 3,
                titleY + 3
        );

        // GOLD TITLE
        gc.setFill(GOLD);

        gc.fillText(
                "VICTORY!",
                CENTER_X,
                titleY
        );

        // TITLE UNDERLINE
        gc.setStroke(GOLD);
        gc.setLineWidth(3);

        gc.strokeLine(
                CENTER_X - 145,
                titleY + 25,
                CENTER_X + 145,
                titleY + 25
        );

        // SKY GUARDIAN DEFEATED
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                23
        ));

        gc.setFill(DARK_BROWN);

        gc.fillText(
                "SKY GUARDIAN DEFEATED!",
                CENTER_X + 2,
                235
        );

        gc.setFill(CREAM);

        gc.fillText(
                "SKY GUARDIAN DEFEATED!",
                CENTER_X,
                233
        );

        // DESCRIPTION
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.NORMAL,
                18
        ));

        gc.setFill(GOLD);

        gc.fillText(
                "You conquered the sky!",
                CENTER_X,
                262
        );

        // RATING STARS
        drawStars(
                gc,
                finalScore,
                animationTime
        );

        // FINAL SCORE PANEL
        drawScorePanel(
                gc,
                finalScore
        );

        // HOME BUTTON
        drawButton(
                gc,
                "HOME",
                CENTER_X - 115,
                545,
                selectedButton == 0,
                animationTime
        );

        // PLAY AGAIN BUTTON
        drawButton(
                gc,
                "PLAY AGAIN",
                CENTER_X + 115,
                545,
                selectedButton == 1,
                animationTime
        );

        // KEYBOARD INSTRUCTIONS
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                18
        ));

        gc.setFill(DARK_BROWN);

        gc.fillText(
                "←  →  SELECT     |     ENTER  CONFIRM",
                CENTER_X + 2,
                687
        );

        gc.setFill(CREAM);

        gc.fillText(
                "←  →  SELECT     |     ENTER  CONFIRM",
                CENTER_X,
                685
        );

        gc.restore();
    }

    // PANEL
    private void drawPanel(
            GraphicsContext gc,
            double x,
            double y,
            double w,
            double h
    ) {

        // SHADOW
        gc.setFill(Color.rgb(0, 0, 0, 0.35));

        gc.fillRoundRect(
                x + 7,
                y + 9,
                w,
                h,
                34,
                34
        );

        // MAIN PANEL
        gc.setFill(BROWN);

        gc.fillRoundRect(
                x,
                y,
                w,
                h,
                34,
                34
        );

        // OUTER BORDER
        gc.setStroke(DARK_BROWN);
        gc.setLineWidth(5);

        gc.strokeRoundRect(
                x,
                y,
                w,
                h,
                34,
                34
        );

        // INNER HIGHLIGHT
        gc.setStroke(
                Color.rgb(255, 228, 172, 0.38)
        );

        gc.setLineWidth(2);

        gc.strokeRoundRect(
                x + 7,
                y + 7,
                w - 14,
                h - 14,
                27,
                27
        );

        // GOLD ACCENT
        gc.setFill(GOLD_DARK);

        gc.fillRoundRect(
                CENTER_X - 65,
                y,
                130,
                7,
                7,
                7
        );
    }

    // CONFETTI ANIMATION
    private void drawConfetti(
            GraphicsContext gc,
            double animationTime
    ) {

        for (int i = 0; i < CONFETTI.length; i++) {

            double baseX = CONFETTI[i][0];
            double baseY = CONFETTI[i][1];
            double speed = CONFETTI[i][2];

            double fallY =
                    (baseY + animationTime * 65 * speed)
                            % (Constants.HEIGHT + 30);

            double driftX =
                    Math.sin(animationTime * 1.5 + i)
                            * 18;

            double x = baseX + driftX;

            double size =
                    5 + (i % 3) * 2;

            double rotation =
                    animationTime * 100 + i * 35;

            Color color =
                    CONFETTI_COLORS[
                            i % CONFETTI_COLORS.length
                            ];

            gc.save();

            gc.translate(x, fallY);
            gc.rotate(rotation);

            gc.setFill(color);

            gc.fillRoundRect(
                    -size / 2,
                    -size,
                    size,
                    size * 1.8,
                    2,
                    2
            );

            gc.restore();
        }
    }

    // SPARKLE EFFECT
    private void drawSparkles(
            GraphicsContext gc,
            double animationTime
    ) {

        for (int i = 0; i < SPARKLES.length; i++) {

            double x = SPARKLES[i][0];
            double y = SPARKLES[i][1];
            double baseSize = SPARKLES[i][2];

            double pulse =
                    0.5 + 0.5 * Math.sin(
                            animationTime * 3 + i * 1.7
                    );

            double size =
                    baseSize * (0.5 + pulse * 0.8);

            double alpha =
                    0.2 + pulse * 0.8;

            gc.save();

            gc.setGlobalAlpha(alpha);
            gc.setFill(GOLD);

            // FOUR-POINT SPARKLE
            double[] xPoints = {
                    x,
                    x + size * 0.3,
                    x,
                    x - size * 0.3
            };

            double[] yPoints = {
                    y - size,
                    y,
                    y + size,
                    y
            };

            gc.fillPolygon(
                    xPoints,
                    yPoints,
                    4
            );

            gc.restore();
        }
    }

    // RATING STARS
    private void drawStars(
            GraphicsContext gc,
            int score,
            double animationTime
    ) {

        int starCount = getStarCount(score);

        double[] centers = {
                CENTER_X - 85,
                CENTER_X,
                CENTER_X + 85
        };

        double[] sizes = {
                65,
                78,
                65
        };

        for (int i = 0; i < 3; i++) {

            Image star = i < starCount
                    ? starActive
                    : starInactive;

            if (star == null) {
                continue;
            }

            double progress = Math.max(
                    0,
                    Math.min(
                            1,
                            (animationTime - i * 0.25) / 0.4
                    )
            );

            double scale =
                    0.75 + 0.25 * progress;

            if (i < starCount && progress >= 1) {

                scale *= 1.0 + Math.sin(
                        animationTime * 3 + i
                ) * 0.035;
            }

            double size = sizes[i] * scale;

            double x = centers[i] - size / 2;
            double y = 285 + (78 - size) / 2;

            gc.save();

            gc.setGlobalAlpha(progress);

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
        double y = 380;

        double width = 450;
        double height = 105;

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

        // STAR ICON
        if (starActive != null) {

            drawImageFit(
                    gc,
                    starActive,
                    x + 117,
                    y + 17,
                    62,
                    58
            );
        }

        double scoreX = x + 260;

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
                y + 36
        );

        gc.setFill(GOLD);

        gc.fillText(
                "FINAL SCORE",
                scoreX,
                y + 34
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
                y + 82
        );

        gc.setFill(GOLD);

        gc.fillText(
                String.valueOf(score),
                scoreX,
                y + 80
        );
    }

    // BUTTON
    private void drawButton(
            GraphicsContext gc,
            String text,
            double centerX,
            double centerY,
            boolean selected,
            double animationTime
    ) {

        double width = 175;
        double height = 57;

        double x = centerX - width / 2;
        double y = centerY - height / 2;

        // SELECTED GLOW
        if (selected) {

            double pulse =
                    0.5 + 0.5 * Math.sin(
                            animationTime * 4
                    );

            gc.setFill(
                    Color.rgb(
                            255,
                            224,
                            138,
                            0.12 + pulse * 0.12
                    )
            );

            gc.fillRoundRect(
                    x - 5,
                    y - 5,
                    width + 10,
                    height + 10,
                    22,
                    22
            );
        }

        // SHADOW
        gc.setFill(Color.rgb(0, 0, 0, 0.20));

        gc.fillRoundRect(
                x + 4,
                y + 5,
                width,
                height,
                17,
                17
        );

        // BUTTON BACKGROUND
        gc.setFill(
                selected ? GOLD : DARK_BROWN
        );

        gc.fillRoundRect(
                x,
                y,
                width,
                height,
                17,
                17
        );

        // BORDER
        gc.setStroke(
                selected ? CREAM : GOLD_DARK
        );

        gc.setLineWidth(
                selected ? 3 : 2
        );

        gc.strokeRoundRect(
                x,
                y,
                width,
                height,
                17,
                17
        );

        // TEXT
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                23
        ));

        gc.setFill(
                selected ? DARK_BROWN : GOLD
        );

        gc.fillText(
                text,
                centerX,
                centerY + 8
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
