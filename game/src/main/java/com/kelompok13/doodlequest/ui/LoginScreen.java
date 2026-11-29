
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

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.EXTRA_BOLD,
                65
        ));

        gc.setFill(Color.rgb(255, 255, 255, 0.35));

        gc.fillText(
                "DOODLE QUEST",
                CENTER_X + 3,
                115 + floatingY + 3
        );

        gc.setFill(Color.web("#173b59"));

        gc.fillText(
                "DOODLE QUEST",
                CENTER_X,
                115 + floatingY
        );

        gc.setFont(Font.font("Poppins", 25));
        gc.setFill(Color.WHITE);

        gc.fillText(
                registerMode
                        ? "BEGIN YOUR ADVENTURE!"
                        : "WELCOME BACK, ADVENTURER!",
                CENTER_X,
                170 + floatingY
        );


        double panelX = 330;
        double panelY = 205;
        double panelW = 620;
        double panelH = 405;

        gc.setFill(Color.rgb(12, 39, 62, 0.35));

        gc.fillRoundRect(
                panelX + 8,
                panelY + 10,
                panelW,
                panelH,
                38,
                38
        );


        gc.setFill(Color.web("#173e59"));

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                38,
                38
        );

        gc.setStroke(Color.rgb(255, 255, 255, 0.25));
        gc.setLineWidth(2);

        gc.strokeRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                38,
                38
        );

        gc.setFill(Color.web("#f5bd45"));

        gc.fillRoundRect(
                CENTER_X - 65,
                panelY,
                130,
                6,
                6,
                6
        );


        gc.setFill(Color.WHITE);

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                34
        ));

        gc.fillText(
                registerMode ? "CREATE ACCOUNT" : "LOGIN",
                CENTER_X,
                275
        );

        gc.setFont(Font.font("Poppins", 15));
        gc.setFill(Color.web("#c8e3f3"));

        gc.fillText(
                registerMode
                        ? "Join the Doodle Quest adventure"
                        : "Enter your account to continue",
                CENTER_X,
                305
        );


        drawField(
                gc,
                "USERNAME",
                username,
                410,
                330,
                selectedField == 0,
                false
        );



        drawField(
                gc,
                "PASSWORD",
                password,
                410,
                420,
                selectedField == 1,
                true
        );


        double buttonX = 420;
        double buttonY = 520;
        double buttonW = 440;
        double buttonH = 58;

        gc.setFill(Color.rgb(0, 0, 0, 0.25));

        gc.fillRoundRect(
                buttonX + 4,
                buttonY + 5,
                buttonW,
                buttonH,
                20,
                20
        );

        gc.setFill(
                busy
                        ? Color.web("#799d8b")
                        : Color.web("#4a9b6b")
        );

        gc.fillRoundRect(
                buttonX,
                buttonY,
                buttonW,
                buttonH,
                20,
                20
        );

        gc.setStroke(Color.rgb(255, 255, 255, 0.35));
        gc.setLineWidth(2);

        gc.strokeRoundRect(
                buttonX,
                buttonY,
                buttonW,
                buttonH,
                20,
                20
        );

        gc.setFill(Color.WHITE);

        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                23
        ));

        gc.fillText(
                busy
                        ? "PLEASE WAIT..."
                        : registerMode ? "REGISTER" : "LOGIN",
                CENTER_X,
                buttonY + 37
        );



        gc.setFont(Font.font("Poppins", 14));
        gc.setFill(Color.web("#f5e7b2"));

        gc.fillText(
                message == null ? "" : message,
                CENTER_X,
                600
        );



        gc.setFont(Font.font("Poppins", 15));
        gc.setFill(Color.WHITE);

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

        gc.setFill(Color.rgb(0, 0, 0, 0.15));

        gc.fillRoundRect(
                x + 3,
                y + 4,
                width,
                height,
                16,
                16
        );

        gc.setFill(Color.web("#f7fbff"));

        gc.fillRoundRect(
                x,
                y,
                width,
                height,
                16,
                16
        );

        gc.setStroke(
                selected
                        ? Color.web("#f5bd45")
                        : Color.web("#c5dce9")
        );

        gc.setLineWidth(selected ? 3.5 : 1.5);

        gc.strokeRoundRect(
                x,
                y,
                width,
                height,
                16,
                16
        );

        gc.setTextAlign(TextAlignment.LEFT);

        gc.setFill(Color.web("#315675"));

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

        String display = passwordField
                ? "*".repeat(value.length())
                : value;

        gc.setFont(Font.font("Poppins", 18));

        gc.setFill(Color.web("#173b59"));

        gc.fillText(
                display,
                x + 20,
                y + 48
        );

        if (selected) {

            gc.setFill(Color.web("#f5bd45"));

            gc.fillOval(
                    x + width - 27,
                    y + 27,
                    8,
                    8
            );
        }

        gc.setTextAlign(TextAlignment.CENTER);
    }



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
                    Color.rgb(255, 255, 255, 0.35 + pulse * 0.5)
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
