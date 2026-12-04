
package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.service.ApiAuthService;
import com.kelompok13.doodlequest.service.ApiScoreService;
import com.kelompok13.doodlequest.service.AuthSession;
import com.kelompok13.doodlequest.ui.ParallaxBackground;
import com.kelompok13.doodlequest.audio.AudioManager;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Locale;

public final class MenuState extends GameState {

    // BACKGROUND & SERVICES
    private final ParallaxBackground background =
            new ParallaxBackground();

    private final ApiAuthService authService =
            new ApiAuthService();

    private final ApiScoreService scoreService =
            new ApiScoreService();

    // COLOR PALETTE
    private static final Color DARK_BROWN =
            Color.web("#704B38");

    private static final Color PANEL_BROWN =
            Color.web("#AA8470");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color GOLD_DARK =
            Color.web("#D9A64C");

    private static final Color CREAM =
            Color.web("#FFF4D6");

    private static final Color TEXT_BROWN =
            Color.web("#5C4035");

    // FONTS
    private static final String TITLE_FONT = "Bungee";
    private static final String BUTTON_FONT = "Changa One";
    private static final String BODY_FONT = "Poppins";

    // VARIABLES
    private static final double CENTER_X =
            Constants.WIDTH / 2.0;

    private double animationTime = 0;

    private int selectedButton = 0;

    private int personalBest = 0;

    private String profileText =
            "LOGIN TO SAVE YOUR SCORE";

    private String message = "";

    private boolean loggingOut = false;

    public MenuState(StateManager manager) {
        super(manager);
    }

    // ON ENTER - LOAD PERSONAL BEST
    @Override
    public void onEnter() {
        AudioManager.playMenuMusic();

        message = "";

        if (!AuthSession.isLoggedIn()) {

            personalBest = 0;
            profileText = "LOGIN TO SAVE YOUR SCORE";

            return;
        }

        String username = AuthSession.getUsername();
        String token = AuthSession.getToken();

        String displayName =
                username.toUpperCase(Locale.ROOT);

        profileText =
                "WELCOME, " + displayName
                        + "  |  BEST SCORE: LOADING...";

        scoreService.getMyHighScore(token)
                .whenComplete((score, error) ->
                        Platform.runLater(() -> {

                            // Jangan tampilkan data akun lama
                            // jika pemain sudah logout.
                            if (!AuthSession.isLoggedIn()
                                    || !token.equals(
                                    AuthSession.getToken())) {
                                return;
                            }

                            if (error != null) {

                                profileText =
                                        "WELCOME, " + displayName
                                                + "  |  BEST SCORE: UNAVAILABLE";

                            } else {

                                personalBest = score;

                                profileText =
                                        "WELCOME, " + displayName
                                                + "  |  BEST SCORE: "
                                                + personalBest;
                            }
                        })
                );
    }

    // UPDATE
    @Override
    public void update(double dt) {
        animationTime += dt;
    }

    // DRAW MAIN MENU
    @Override
    public void draw(GraphicsContext gc) {

        gc.save();

        // Background
        background.draw(gc, 0);

        gc.setFill(Color.rgb(245, 250, 255, 0.18));

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );

        double floatingY =
                Math.sin(animationTime * 1.6) * 7;

        gc.setTextAlign(TextAlignment.CENTER);

        // DOODLE QUEST TITLE
        gc.setFont(Font.font(
                TITLE_FONT,
                FontWeight.BOLD,
                72
        ));

        // Brown shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "DOODLE QUEST",
                CENTER_X + 4,
                190 + floatingY + 4
        );

        // Gold title
        gc.setFill(GOLD);

        gc.fillText(
                "DOODLE QUEST",
                CENTER_X,
                190 + floatingY
        );

        // SUBTITLE
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                28
        ));

        // Brown shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                "✦ BEYOND THE SKY ✦",
                CENTER_X + 2,
                245 + floatingY + 2
        );

        // Cream subtitle
        gc.setFill(CREAM);

        gc.fillText(
                "✦ BEYOND THE SKY ✦",
                CENTER_X,
                245 + floatingY
        );

        // MAIN PANEL
        double panelX = CENTER_X - 235;
        double panelY = 300;
        double panelW = 470;
        double panelH = 320;

        gc.setFill(PANEL_BROWN);

        gc.fillRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );

        // Dark brown border
        gc.setStroke(DARK_BROWN);
        gc.setLineWidth(4);

        gc.strokeRoundRect(
                panelX,
                panelY,
                panelW,
                panelH,
                34,
                34
        );


        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                14
        ));

        gc.setFill(CREAM);

        gc.fillText(
                profileText,
                CENTER_X,
                panelY + 36,
                panelW - 35
        );

        // Gold separator line
        gc.setStroke(GOLD);
        gc.setLineWidth(2);

        gc.strokeLine(
                panelX + 35,
                panelY + 55,
                panelX + panelW - 35,
                panelY + 55
        );

        // START GAME BUTTON
        drawButton(
                gc,
                "START GAME",
                405,
                selectedButton == 0,
                GOLD
        );

        // LOGIN / LOGOUT BUTTON
        String secondButtonText;

        if (loggingOut) {
            secondButtonText = "LOGGING OUT...";
        } else if (AuthSession.isLoggedIn()) {
            secondButtonText = "LOGOUT";
        } else {
            secondButtonText = "LOGIN";
        }

        drawButton(
                gc,
                secondButtonText,
                480,
                selectedButton == 1,
                GOLD
        );

        // LEADERBOARD BUTTON
        drawButton(
                gc,
                "LEADERBOARD",
                555,
                selectedButton == 2,
                GOLD
        );

        // STATUS MESSAGE
        gc.setFont(Font.font(
                BODY_FONT,
                FontWeight.BOLD,
                14
        ));

        gc.setTextAlign(TextAlignment.CENTER);

        // Shadow
        gc.setFill(DARK_BROWN);

        gc.fillText(
                message == null ? "" : message,
                CENTER_X + 1,
                655 + 1
        );

        gc.setFill(CREAM);

        gc.fillText(
                message == null ? "" : message,
                CENTER_X,
                655
        );

        gc.restore();
    }

    // DRAW BUTTON
    private void drawButton(
            GraphicsContext gc,
            String text,
            double y,
            boolean selected,
            Color color
    ) {

        double width = selected ? 370 : 350;
        double height = selected ? 72 : 66;

        double x = CENTER_X - width / 2;
        double topY = y - height / 2;

        // Gold button
        gc.setFill(color);

        gc.fillRoundRect(
                x,
                topY,
                width,
                height,
                22,
                22
        );

        // Brown outline
        gc.setStroke(DARK_BROWN);
        gc.setLineWidth(3);

        gc.strokeRoundRect(
                x,
                topY,
                width,
                height,
                22,
                22
        );

        // Selected button indicator
        if (selected) {

            gc.setStroke(CREAM);
            gc.setLineWidth(3);

            gc.strokeRoundRect(
                    x + 5,
                    topY + 5,
                    width - 10,
                    height - 10,
                    16,
                    16
            );
        }

        // Decorative highlight
        gc.setStroke(Color.rgb(255, 255, 255, 0.35));
        gc.setLineWidth(1.5);

        gc.strokeLine(
                x + 22,
                topY + 10,
                x + width - 22,
                topY + 10
        );

        // Button text
        gc.setFill(TEXT_BROWN);

        gc.setFont(Font.font(
                BUTTON_FONT,
                FontWeight.BOLD,
                selected ? 30 : 28
        ));

        gc.fillText(
                text,
                CENTER_X,
                y + 10,
                width - 30
        );
    }

    // KEYBOARD INPUT

    @Override
    public void onKeyPressed(KeyCode key) {

        if (loggingOut) {
            return;
        }

        // NAVIGATION UP
        if (key == KeyCode.UP || key == KeyCode.W) {

            int previousButton = selectedButton;

            selectedButton = (selectedButton + 2) % 3;

            if (previousButton != selectedButton) {
                AudioManager.playButtonHover();
            }

            return;
        }

        // NAVIGATION DOWN
        if (key == KeyCode.DOWN || key == KeyCode.S) {

            int previousButton = selectedButton;

            selectedButton = (selectedButton + 1) % 3;

            if (previousButton != selectedButton) {
                AudioManager.playButtonHover();
            }

            return;
        }

        // CONFIRM BUTTON
        if (key == KeyCode.ENTER) {

            if (selectedButton == 0) {

                // START GAME - SPECIAL SOUND
                AudioManager.playStartGame();

                manager.change(
                        new PlayingState(manager, true)
                );

            } else if (selectedButton == 1) {

                // LOGIN / LOGOUT - NORMAL CLICK SOUND
                AudioManager.playButtonClick();

                if (AuthSession.isLoggedIn()) {
                    logout();
                } else {
                    manager.change(
                            new LoginState(manager)
                    );
                }

            } else if (selectedButton == 2) {

                // LEADERBOARD - NORMAL CLICK SOUND
                AudioManager.playButtonClick();

                manager.change(
                        new LeaderboardState(manager)
                );
            }

            return;
        }

        // SHORTCUT LOGIN
        if (key == KeyCode.L
                && !AuthSession.isLoggedIn()) {

            AudioManager.playButtonClick();

            manager.change(
                    new LoginState(manager)
            );
        }
    }


    // LOGOUT
    private void logout() {

        if (loggingOut || !AuthSession.isLoggedIn()) {
            return;
        }

        loggingOut = true;
        message = "Logging out...";

        String token = AuthSession.getToken();

        authService.logout(token)
                .whenComplete((result, error) ->
                        Platform.runLater(() -> {

                            loggingOut = false;

                            AuthSession.clear();

                            personalBest = 0;

                            selectedButton = 0;

                            profileText =
                                    "LOGIN TO SAVE YOUR SCORE";

                            if (error == null) {

                                message =
                                        "Logged out successfully!";

                            } else {

                                message =
                                        "Logged out locally.";
                            }
                        })
                );
    }
}
