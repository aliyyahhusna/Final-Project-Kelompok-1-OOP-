package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.audio.AudioManager;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public final class PausedState extends GameState {

    private final PlayingState previous;

    // COLOR PALETTE
    private static final Color DARK_BROWN =
            Color.web("#4A3028");

    private static final Color BROWN =
            Color.web("#654331");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color GOLD_DARK =
            Color.web("#D9A64C");

    private static final Color CREAM =
            Color.web("#FFF0C5");

    // FONT
    private static final String TITLE_FONT = "Bungee";
    private static final String BODY_FONT = "Changa One";

    // STATE
    private int selectedButton = 0;
    // 0 = RESUME
    // 1 = RESTART
    // 2 = MAIN MENU

    public PausedState(
            StateManager manager,
            PlayingState playing
    ) {
        super(manager);
        this.previous = playing;
    }

    // UPDATE
    @Override
    public void update(double dt) {
        // Game berhenti sementara
    }


    // DRAW
    @Override
    public void draw(GraphicsContext gc) {

        gc.save();

        // GAMEPLAY BACKGROUND
        previous.draw(gc);

        // Dark overlay
        gc.setFill(
                Color.rgb(10, 20, 30, 0.68)
        );

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        // MAIN PANEL
        double panelW = 560;
        double panelH = 490;

        double panelX =
                (Constants.WIDTH - panelW) / 2;

        double panelY =
                (Constants.HEIGHT - panelH) / 2;

        // Shadow
        gc.setFill(
                Color.rgb(0, 0, 0, 0.35)
        );

        gc.fillRoundRect(
                panelX + 7,
                panelY + 9,
                panelW,
                panelH,
                34,
                34
        );

        // Main wooden panel
        gc.setFill(BROWN);

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );

        // Outer border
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
                Constants.WIDTH / 2.0 - 65,
                panelY,
                130,
                7,
                7,
                7
        );


        double contentOffset = -25;

        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                25
        ));

        gc.setFill(GOLD);

        gc.fillText(
                "✦",
                panelX + 105,
                panelY + 91 + contentOffset
        );

        gc.fillText(
                "✦",
                panelX + panelW - 105,
                panelY + 91 + contentOffset
        );

        // TITLE
        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.BOLD,
                53
        ));

        // Brown shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "PAUSED",
                Constants.WIDTH / 2.0 + 3,
                panelY + 111 + contentOffset + 3
        );

        // Gold title
        gc.setFill(GOLD);

        gc.fillText(
                "PAUSED",
                Constants.WIDTH / 2.0,
                panelY + 111 + contentOffset
        );

        // SUBTITLE
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.NORMAL,
                20
        ));

        gc.setFill(CREAM);

        gc.fillText(
                "TAKE A LITTLE BREAK, ADVENTURER!",
                Constants.WIDTH / 2.0,
                panelY + 151 + contentOffset
        );

        // DIVIDER
        gc.setStroke(
                Color.rgb(255, 224, 138, 0.55)
        );

        gc.setLineWidth(2);

        gc.strokeLine(
                panelX + 65,
                panelY + 177 + contentOffset,
                panelX + panelW - 65,
                panelY + 177 + contentOffset
        );

        // RESUME BUTTON
        drawButton(
                gc,
                panelX + 100,
                panelY + 205 + contentOffset,
                360,
                65,
                "RESUME",
                selectedButton == 0
        );

        // RESTART BUTTON
        drawButton(
                gc,
                panelX + 100,
                panelY + 290 + contentOffset,
                360,
                65,
                "RESTART",
                selectedButton == 1
        );

        // MAIN MENU BUTTON
        drawButton(
                gc,
                panelX + 100,
                panelY + 375 + contentOffset,
                360,
                65,
                "MAIN MENU",
                selectedButton == 2
        );

        // KEYBOARD INSTRUCTIONS
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.NORMAL,
                17
        ));

        gc.setFill(CREAM);

        gc.fillText(
                "↑  ↓  SELECT     |     ENTER  CONFIRM",
                Constants.WIDTH / 2.0,
                panelY + 478 + contentOffset
        );

        gc.restore();
    }

    // DRAW BUTTON
    private void drawButton(
            GraphicsContext gc,
            double x,
            double y,
            double width,
            double height,
            String label,
            boolean selected
    ) {

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.25));

        gc.fillRoundRect(
                x + 4,
                y + 5,
                width,
                height,
                18,
                18
        );

        // Button background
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

        // Border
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

        // Button text
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                27
        ));

        gc.setTextAlign(TextAlignment.CENTER);

        gc.setFill(
                selected ? DARK_BROWN : GOLD
        );

        gc.fillText(
                label,
                x + width / 2,
                y + 42
        );
    }

    // KEYBOARD INPUT

    @Override
    public void onKeyPressed(KeyCode key) {

        // Direct resume
        if (key == KeyCode.P || key == KeyCode.ESCAPE) {
            AudioManager.playButtonClick();
            resumeGame();
            return;
        }

        // Direct restart
        if (key == KeyCode.R) {
            AudioManager.playButtonClick();
            restartGame();
            return;
        }

        // Direct main menu
        if (key == KeyCode.M) {
            AudioManager.playButtonClick();
            goToMenu();
            return;
        }

        // Navigate UP
        if (key == KeyCode.UP || key == KeyCode.W) {

            selectedButton--;

            if (selectedButton < 0) {
                selectedButton = 2;
            }

            AudioManager.playButtonHover();
            return;
        }

        // Navigate DOWN
        if (key == KeyCode.DOWN || key == KeyCode.S) {

            selectedButton++;

            if (selectedButton > 2) {
                selectedButton = 0;
            }

            AudioManager.playButtonHover();
            return;
        }

        // Confirm selection
        if (key == KeyCode.ENTER) {

            AudioManager.playButtonClick();

            switch (selectedButton) {

                case 0:
                    resumeGame();
                    break;

                case 1:
                    restartGame();
                    break;

                case 2:
                    goToMenu();
                    break;
            }
        }
    }


    // RESUME
    private void resumeGame() {

        manager.change(previous);
    }

    // RESTART
    private void restartGame() {

        manager.change(
                new PlayingState(manager, true)
        );
    }

    // MAIN MENU
    private void goToMenu() {

        manager.change(
                new MenuState(manager)
        );
    }
}
