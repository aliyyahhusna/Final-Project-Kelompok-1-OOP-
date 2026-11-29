
package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public final class LevelTransitionScreen {

    private static final double CENTER_X =
            Constants.WIDTH / 2.0;

    private static final double CENTER_Y =
            Constants.HEIGHT / 2.0;

    private static final Color DARK_BROWN =
            Color.web("#704B38");

    private static final Color PANEL_BROWN =
            Color.web("#8D624B");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color CREAM =
            Color.web("#FFF4D6");

    public void draw(
            GraphicsContext gc,
            int level,
            double elapsed
    ) {

        gc.save();


        // ANIMATION
        double fade = Math.min(1, elapsed / 0.45);

        double scale = 0.88 + 0.12 * fade;

        gc.setGlobalAlpha(fade);


        // DARK OVERLAY
        gc.setFill(Color.rgb(10, 20, 35, 0.78));

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );


        // PANEL POSITION
        double panelW = 600;
        double panelH = 360;

        double panelX = CENTER_X - panelW / 2;
        double panelY = CENTER_Y - panelH / 2;

        // Scale panel from center
        gc.translate(CENTER_X, CENTER_Y);
        gc.scale(scale, scale);
        gc.translate(-CENTER_X, -CENTER_Y);


        // MAIN PANEL
        gc.setFill(DARK_BROWN);

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );

        // Inner wooden panel
        gc.setFill(PANEL_BROWN);

        gc.fillRoundRect(
                panelX + 7,
                panelY + 7,
                panelW - 14,
                panelH - 14,
                29,
                29
        );

        // Gold border
        gc.setStroke(GOLD);
        gc.setLineWidth(3);

        gc.strokeRoundRect(
                panelX + 4,
                panelY + 4,
                panelW - 8,
                panelH - 8,
                30,
                30
        );


        // TOP DECORATION
        gc.setFill(GOLD);

        gc.fillRoundRect(
                CENTER_X - 65,
                panelY + 22,
                130,
                5,
                5,
                5
        );

        drawStars(gc, elapsed);


        // LEVEL TITLE
        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFont(Font.font(
                "Bungee",
                FontWeight.BOLD,
                58
        ));

        gc.setFill(DARK_BROWN);

        gc.fillText(
                "LEVEL " + level,
                CENTER_X + 2,
                panelY + 130 + 3
        );

        gc.setFill(GOLD);

        gc.fillText(
                "LEVEL " + level,
                CENTER_X,
                panelY + 130
        );


        // LEVEL NAME
        String levelName =
                level == 2
                        ? "FROZEN PEAKS"
                        : "BEYOND THE SKY";

        gc.setFont(Font.font(
                "Bungee",
                FontWeight.BOLD,
                30
        ));

        gc.setFill(CREAM);

        gc.fillText(
                levelName,
                CENTER_X,
                panelY + 195
        );


        // DIVIDER
        gc.setStroke(Color.rgb(255, 224, 138, 0.65));
        gc.setLineWidth(2);

        gc.strokeLine(
                CENTER_X - 180,
                panelY + 220,
                CENTER_X + 180,
                panelY + 220
        );


        // GET READY
        double pulse =
                0.85 + 0.15 * Math.sin(elapsed * 4);

        gc.setGlobalAlpha(fade * pulse);

        gc.setFill(GOLD);

        gc.setFont(Font.font(
                "Bungee",
                FontWeight.BOLD,
                27
        ));

        gc.fillText(
                "GET READY!",
                CENTER_X,
                panelY + 275
        );

        gc.setGlobalAlpha(fade);


        // SUBTITLE
        gc.setFill(CREAM);

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                15
        ));

        gc.fillText(
                "A NEW CHALLENGE AWAITS",
                CENTER_X,
                panelY + 310
        );

        gc.restore();
    }


    // DECORATIVE STARS
    private void drawStars(
            GraphicsContext gc,
            double elapsed
    ) {

        double[][] stars = {
                {390, 230},
                {890, 230},
                {420, 480},
                {860, 480},
                {520, 195},
                {760, 195}
        };

        for (int i = 0; i < stars.length; i++) {

            double pulse =
                    0.5 + 0.5 *
                            Math.sin(elapsed * 3 + i);

            double size = 4 + pulse * 5;

            gc.setFill(
                    Color.rgb(
                            255,
                            224,
                            138,
                            0.4 + pulse * 0.6
                    )
            );

            gc.fillOval(
                    stars[i][0] - size / 2,
                    stars[i][1] - size / 2,
                    size,
                    size
            );
        }
    }
}
