
package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public final class LoginScreen {

    private final ParallaxBackground background =
            new ParallaxBackground();

    private static final double CENTER_X =
            Constants.WIDTH / 2.0;


    // COLOR PALETTE
    private static final Color BROWN_DARK =
            Color.web("#65483D");

    private static final Color BROWN_MEDIUM =
            Color.web("#987567");

    private static final Color BROWN_LIGHT =
            Color.web("#B28D78");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color GOLD_DARK =
            Color.web("#D9A64C");

    private static final Color CREAM =
            Color.web("#FFF0C5");

    private static final Color CREAM_LIGHT =
            Color.web("#FFF6DC");

    private static final Color TEXT_BROWN =
            Color.web("#5C4035");


    // MAIN DRAW
    public void draw(
            GraphicsContext gc,
            String username,
            String password,
            int selectedField,
            boolean registerMode,
            boolean busy,
            String message,
            double animationTime
    ) {

        // Background
        background.draw(gc, 0);

        gc.setFill(Color.rgb(245, 250, 255, 0.18));
        gc.fillRect(
                0, 0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        drawStars(gc, animationTime);

        double floatingY =
                Math.sin(animationTime * 1.3) * 4;

        gc.setTextAlign(TextAlignment.CENTER);


        // GAME TITLE
        gc.setFont(Font.font(
                "Bungee",
                FontWeight.BOLD,
                72
        ));

        // Shadow
        gc.setFill(BROWN_DARK);
        gc.fillText(
                "DOODLE QUEST",
                CENTER_X + 4,
                115 + floatingY + 4
        );

        gc.setFill(GOLD);
        gc.fillText(
                "DOODLE QUEST",
                CENTER_X,
                115 + floatingY
        );


        // SUBTITLE
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                24
        ));

        String subtitle = registerMode
                ? "✦ BEGIN YOUR ADVENTURE! ✦"
                : "✦ WELCOME BACK, ADVENTURER! ✦";

        gc.setFill(BROWN_DARK);
        gc.fillText(
                subtitle,
                CENTER_X + 2,
                170 + floatingY + 2
        );

        gc.setFill(CREAM_LIGHT);
        gc.fillText(
                subtitle,
                CENTER_X,
                170 + floatingY
        );


        // MAIN PANEL
        double panelX = 330;
        double panelY = 205;
        double panelW = 620;
        double panelH = 405;

        gc.setFill(BROWN_MEDIUM);
        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                36,
                36
        );

        // Border
        gc.setStroke(BROWN_DARK);
        gc.setLineWidth(5);
        gc.strokeRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                36,
                36
        );

        // Inner highlight
        gc.setStroke(Color.rgb(255, 228, 172, 0.38));
        gc.setLineWidth(2);
        gc.strokeRoundRect(
                panelX + 7,
                panelY + 7,
                panelW - 14,
                panelH - 14,
                29,
                29
        );

        gc.setFill(GOLD_DARK);
        gc.fillRoundRect(
                CENTER_X - 65,
                panelY,
                130,
                6,
                6,
                6
        );


        // LOGIN / REGISTER HEADING
        gc.setFont(Font.font(
                "Changa One",
                FontWeight.BOLD,
                registerMode ? 33 : 39
        ));

        gc.setFill(BROWN_DARK);
        gc.fillText(
                registerMode ? "CREATE ACCOUNT" : "LOGIN",
                CENTER_X + 2,
                274
        );

        gc.setFill(GOLD);
        gc.fillText(
                registerMode ? "CREATE ACCOUNT" : "LOGIN",
                CENTER_X,
                272
        );



        // USERNAME FIELD
        drawField(
                gc,
                "USERNAME",
                username,
                410,
                330,
                selectedField == 0,
                false
        );


        // PASSWORD FIELD
        drawField(
                gc,
                "PASSWORD",
                password,
                410,
                420,
                selectedField == 1,
                true
        );


        // LOGIN / REGISTER BUTTON
        double buttonX = 410;
        double buttonY = 505;
        double buttonW = 460;
        double buttonH = 58;

        gc.setFill(Color.rgb(69, 43, 32, 0.35));
        gc.fillRoundRect(
                buttonX,
                buttonY + 5,
                buttonW,
                buttonH,
                18,
                18
        );

        gc.setFill(
                busy ? Color.web("#D0B676") : GOLD
        );
        gc.fillRoundRect(
                buttonX,
                buttonY,
                buttonW,
                buttonH,
                18,
                18
        );

        gc.setStroke(BROWN_DARK);
        gc.setLineWidth(3);
        gc.strokeRoundRect(
                buttonX,
                buttonY,
                buttonW,
                buttonH,
                18,
                18
        );

        gc.setFont(Font.font(
                "Changa One",
                FontWeight.BOLD,
                27
        ));

        gc.setFill(TEXT_BROWN);
        gc.fillText(
                busy
                        ? "PLEASE WAIT..."
                        : registerMode ? "REGISTER" : "LOGIN",
                CENTER_X,
                buttonY + 38
        );


        // STATUS MESSAGE
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                14
        ));

        gc.setFill(CREAM_LIGHT);
        gc.fillText(
                message == null ? "" : message,
                CENTER_X,305
        );


        // KEYBOARD INSTRUCTIONS
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.MEDIUM,
                15
        ));

        // Shadow
        gc.setFill(Color.rgb(35, 36, 41, 0.8));

        gc.fillText(
                "↑  ↓  NAVIGATE     |     ENTER  SUBMIT",
                CENTER_X + 1,
                661
        );

        gc.fillText(
                "F2  LOGIN / REGISTER     |     ESC  BACK",
                CENTER_X + 1,
                691
        );

        gc.setFill(CREAM_LIGHT);

        gc.fillText(
                "↑  ↓  NAVIGATE     |     ENTER  SUBMIT",
                CENTER_X,
                660
        );

        gc.fillText(
                "F2  LOGIN / REGISTER     |     ESC  BACK",
                CENTER_X,
                690
        );

        gc.setTextAlign(TextAlignment.LEFT);
    }


    // DRAW USERNAME / PASSWORD FIELD
    private void drawField(
            GraphicsContext gc,
            String label,
            String value,
            double x,
            double y,
            boolean selected,
            boolean passwordField
    ) {

        double width = 460;
        double height = 65;

        gc.setFill(CREAM);
        gc.fillRoundRect(
                x,
                y,
                width,
                height,
                16,
                16
        );

        // Border
        gc.setStroke(selected ? GOLD_DARK : BROWN_DARK);
        gc.setLineWidth(selected ? 4 : 2.5);

        gc.strokeRoundRect(
                x,
                y,
                width,
                height,
                16,
                16
        );

        // Label
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(TEXT_BROWN);

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                12
        ));

        gc.fillText(
                label,
                x + 20,
                y + 20
        );

        // Hide password
        String safeValue = value == null ? "" : value;

        String display = passwordField
                ? "*".repeat(safeValue.length())
                : safeValue;

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.MEDIUM,
                18
        ));

        gc.setFill(TEXT_BROWN);

        gc.fillText(
                display,
                x + 20,
                y + 48
        );

        // Indikator field aktif
        if (selected) {
            gc.setFill(GOLD_DARK);

            gc.fillOval(
                    x + width - 27,
                    y + 27,
                    9,
                    9
            );
        }

        gc.setTextAlign(TextAlignment.CENTER);
    }


    // ANIMATED STARS
    private void drawStars(
            GraphicsContext gc,
            double animationTime
    ) {

        double[][] stars = {
                {120, 160},
                {210, 300},
                {1080, 180},
                {1150, 370},
                {170, 570},
                {1100, 570},
                {980, 120},
                {300, 100}
        };

        for (int i = 0; i < stars.length; i++) {

            double pulse =
                    0.5 + 0.5 * Math.sin(
                            animationTime * 2 + i
                    );

            double size = 3 + pulse * 4;

            gc.setFill(
                    Color.rgb(
                            255, 245, 204,
                            0.35 + pulse * 0.5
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
