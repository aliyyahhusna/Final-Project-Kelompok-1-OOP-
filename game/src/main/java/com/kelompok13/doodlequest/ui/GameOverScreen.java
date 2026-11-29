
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

    private static final double CENTER_X = Constants.WIDTH / 2.0;

    private static final String TITLE_FONT = "Bungee";
    private static final String BODY_FONT = "Changa One";

    private final ParallaxBackground background =
            new ParallaxBackground();

    private final Image home;
    private final Image homeHover;
    private final Image replay;
    private final Image replayHover;
    private final Image starActive;
    private final Image starInactive;
    private final Image scorePanel;

    public GameOverScreen() {

        home = loadImage("home.png");
        homeHover = loadImage("home_hover.png");

        replay = loadImage("replay.png");
        replayHover = loadImage("replay_hover.png");

        starActive = loadImage("star_active.png");
        starInactive = loadImage("star_inactive.png");

        scorePanel = loadImage("score_panel.png");
    }

    private Image loadImage(String filename) {

        String path = "/images/ui/gameover/" + filename;

        try (InputStream stream =
                     getClass().getResourceAsStream(path)) {

            if (stream == null) {
                System.err.println("Asset tidak ditemukan: " + path);
                return null;
            }

            return new Image(stream);

        } catch (Exception e) {

            System.err.println("Gagal memuat asset: " + filename);
            return null;
        }
    }

    public void draw(
            GraphicsContext gc,
            int score,
            int selectedButton,
            double animationTime
    ) {

        // =====================================
        // BACKGROUND
        // =====================================

        background.draw(gc, 0);

        gc.setFill(Color.rgb(10, 31, 55, 0.38));

        gc.fillRect(
                0, 0,
                Constants.WIDTH,
                Constants.HEIGHT
        );


        double panelX = 250;
        double panelY = 95;
        double panelW = 780;
        double panelH = 550;

        gc.setFill(Color.rgb(0, 0, 0, 0.25));

        gc.fillRoundRect(
                panelX + 7,
                panelY + 9,
                panelW,
                panelH,
                38, 38
        );

        gc.setFill(Color.rgb(18, 54, 78, 0.94));

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                38, 38
        );

        gc.setStroke(Color.web("#C5D9E4"));
        gc.setLineWidth(3);

        gc.strokeRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                38, 38
        );



        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.BOLD,
                57
        ));

        double titleY =
                190 + Math.sin(animationTime * 1.5) * 2;

        // Brown shadow
        gc.setFill(Color.web("#805334"));

        gc.fillText(
                "GAME OVER",
                CENTER_X + 3,
                titleY + 3
        );

        // Cream gold title
        gc.setFill(Color.web("#FFE28C"));

        gc.fillText(
                "GAME OVER",
                CENTER_X,
                titleY
        );


        drawStars(gc, score, animationTime);



        drawScorePanel(gc, score);


        drawButton(
                gc,
                home,
                homeHover,
                500,
                505,
                selectedButton == 0,
                "HOME"
        );


        drawButton(
                gc,
                replay,
                replayHover,
                655,
                505,
                selectedButton == 1,
                "REPLAY"
        );


        gc.setFill(Color.WHITE);

        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.NORMAL,
                18
        ));

        gc.fillText(
                "←  →  SELECT     |     ENTER  CONFIRM",
                CENTER_X,
                685
        );

        gc.setTextAlign(TextAlignment.LEFT);
    }


    // STAR DISPLAY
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

            if (star == null) continue;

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
        double y = 360;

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

            gc.setFill(Color.web("#987665"));

            gc.fillRoundRect(
                    x, y,
                    width, height,
                    22, 22
            );
        }


        double starOffsetX = 105;
        double starOffsetY = 18;

        if (starActive != null) {

            drawImageFit(
                    gc,
                    starActive,
                    x + starOffsetX,
                    y + starOffsetY,
                    70,
                    65
            );
        }

        // SCORE TEXT
        double scoreX = x + 280;

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);

        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                22
        ));

        gc.fillText(
                "FINAL SCORE",
                scoreX,
                y + 43
        );

        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                36
        ));

        gc.fillText(
                String.valueOf(score),
                scoreX,
                y + 86
        );
    }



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
        }

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(Color.WHITE);

        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                22
        ));

        gc.fillText(
                label,
                x + boxW / 2,
                625
        );
    }

    private void drawImageFit(
            GraphicsContext gc,
            Image image,
            double x,
            double y,
            double boxW,
            double boxH
    ) {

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

        if (score >= 300) return 3;
        if (score >= 100) return 2;
        if (score > 0) return 1;

        return 0;
    }
}
