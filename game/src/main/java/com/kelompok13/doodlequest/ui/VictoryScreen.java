package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public final class VictoryScreen {

    private static final double CENTER_X =
            Constants.WIDTH / 2.0;

    // COLOR PALETTE
    private static final Color DARK_BROWN =
            Color.web("#4A3028");

    private static final Color BORDER_BROWN =
            Color.web("#654331");

    private static final Color PANEL_BROWN =
            Color.web("#AA8470");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color GOLD_DARK =
            Color.web("#D9A64C");

    private static final Color CREAM =
            Color.web("#FFF0C5");

    private static final Color DARK_TEXT =
            Color.web("#704B38");

    // FONT - SAME AS PAUSE SCREEN
    private static final String TITLE_FONT = "Bungee";
    private static final String BODY_FONT = "Changa One";

    public void draw(
            GraphicsContext gc,
            int finalScore,
            int selectedButton,
            double animationTime
    ) {

        gc.save();

        // BACKGROUND
        gc.setFill(Color.web("#263C58"));
        gc.fillRect(
                0, 0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        // SOFT BACKGROUND OVERLAY
        gc.setFill(Color.rgb(20, 25, 45, 0.25));
        gc.fillRect(
                0, 0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        // DECORATIONS
        drawStars(gc, animationTime);

        double floatingY =
                Math.sin(animationTime * 1.5) * 5;

        gc.setTextAlign(TextAlignment.CENTER);

        // TITLE
        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.EXTRA_BOLD,
                72
        ));

        gc.setFill(Color.rgb(0, 0, 0, 0.25));

        gc.fillText(
                "VICTORY!",
                CENTER_X + 3,
                165 + floatingY + 3
        );

        gc.setFill(GOLD);

        gc.fillText(
                "VICTORY!",
                CENTER_X,
                165 + floatingY
        );

        // TITLE DECORATION
        gc.setStroke(GOLD);
        gc.setLineWidth(3);

        gc.strokeLine(
                CENTER_X - 145,
                190 + floatingY,
                CENTER_X + 145,
                190 + floatingY
        );

        // MAIN PANEL
        double panelX = CENTER_X - 235;
        double panelY = 225;
        double panelW = 470;
        double panelH = 345;

        drawPanel(
                gc,
                panelX,
                panelY,
                panelW,
                panelH
        );

        // DEFEATED TITLE
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                24
        ));

        gc.setFill(CREAM);

        gc.fillText(
                "SKY GUARDIAN DEFEATED!",
                CENTER_X,
                panelY + 65
        );

        // DESCRIPTION
        gc.setFont(Font.font("Poppins", 15));
        gc.setFill(GOLD);

        gc.fillText(
                "You conquered the sky!",
                CENTER_X,
                panelY + 100
        );

        // SCORE PANEL
        double scoreX = CENTER_X - 155;
        double scoreY = panelY + 125;
        double scoreW = 310;
        double scoreH = 85;

        gc.setFill(DARK_TEXT);

        gc.fillRoundRect(
                scoreX,
                scoreY,
                scoreW,
                scoreH,
                18,
                18
        );

        gc.setFill(Color.web("#F0C76C"));

        gc.fillRoundRect(
                scoreX + 4,
                scoreY + 4,
                scoreW - 8,
                scoreH - 8,
                14,
                14
        );

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                13
        ));

        gc.setFill(DARK_TEXT);

        gc.fillText(
                "FINAL SCORE",
                CENTER_X,
                scoreY + 29
        );

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.EXTRA_BOLD,
                30
        ));

        gc.fillText(
                String.valueOf(finalScore),
                CENTER_X,
                scoreY + 65
        );

        // BUTTONS
        // HOME BUTTON
        drawButton(
                gc,
                "HOME",
                CENTER_X - 100,
                panelY + 265,
                selectedButton == 0
        );

        // PLAY AGAIN BUTTON
        drawButton(
                gc,
                "PLAY AGAIN",
                CENTER_X + 100,
                panelY + 265,
                selectedButton == 1
        );

        // CONTROL INSTRUCTION
        gc.setFont(Font.font("Poppins", 14));
        gc.setFill(CREAM);

        gc.fillText(
                "←  →  SELECT     |     ENTER CONFIRM",
                CENTER_X,
                625
        );

        gc.setTextAlign(TextAlignment.LEFT);

        gc.restore();
    }

    // DRAW PANEL
    private void drawPanel(
            GraphicsContext gc,
            double x,
            double y,
            double w,
            double h
    ) {

        // OUTER BORDER
        gc.setFill(DARK_BROWN);

        gc.fillRoundRect(
                x,
                y,
                w,
                h,
                30,
                30
        );

        // MAIN WOOD PANEL
        gc.setFill(PANEL_BROWN);

        gc.fillRoundRect(
                x + 6,
                y + 6,
                w - 12,
                h - 12,
                25,
                25
        );

        // INNER HIGHLIGHT
        gc.setFill(
                Color.rgb(255, 255, 255, 0.12)
        );

        gc.fillRoundRect(
                x + 15,
                y + 12,
                w - 30,
                7,
                5,
                5
        );

        // GOLD BORDER
        gc.setStroke(GOLD);
        gc.setLineWidth(2);

        gc.strokeRoundRect(
                x + 12,
                y + 12,
                w - 24,
                h - 24,
                20,
                20
        );
    }

    // DRAW BUTTON - SAME STYLE AS PAUSE SCREEN
    private void drawButton(
            GraphicsContext gc,
            String text,
            double centerX,
            double centerY,
            boolean selected
    ) {

        double width = 175;
        double height = 57;

        double x = centerX - width / 2;
        double y = centerY - height / 2;

        // SHADOW
        gc.setFill(Color.rgb(0, 0, 0, 0.25));

        gc.fillRoundRect(
                x + 4,
                y + 5,
                width,
                height,
                18,
                18
        );

        // BUTTON BACKGROUND
        // Selected = Gold
        // Default = Dark Brown
        gc.setFill(
                selected ? GOLD : DARK_BROWN
        );

        gc.fillRoundRect(
                x,
                y,
                width,
                height,
                18,
                18
        );

        // BORDER
        gc.setStroke(
                selected ? CREAM : GOLD_DARK
        );

        gc.setLineWidth(
                selected ? 3 : 1.5
        );

        gc.strokeRoundRect(
                x,
                y,
                width,
                height,
                18,
                18
        );

        // BUTTON TEXT
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                23
        ));

        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFill(
                selected ? DARK_BROWN : GOLD
        );

        gc.fillText(
                text,
                centerX,
                centerY + 7
        );
    }

    // DECORATIVE STARS
    private void drawStars(
            GraphicsContext gc,
            double animationTime
    ) {

        double[][] stars = {
                {120, 120},
                {230, 240},
                {1080, 130},
                {1160, 300},
                {170, 510},
                {1090, 550},
                {350, 180},
                {950, 210},
                {280, 620},
                {1000, 640}
        };

        for (int i = 0; i < stars.length; i++) {

            double pulse =
                    0.5 + 0.5 * Math.sin(
                            animationTime * 2.5 + i
                    );

            double size = 3 + pulse * 5;

            gc.setFill(
                    Color.rgb(
                            255,
                            224,
                            138,
                            0.3 + pulse * 0.7
                    )
            );

            gc.fillOval(
                    stars[i][0],
                    stars[i][1],
                    size,
                    size
            );
        }
    }
}
