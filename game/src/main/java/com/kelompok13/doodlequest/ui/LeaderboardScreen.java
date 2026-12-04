package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.service.LeaderboardEntry;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.List;

public final class LeaderboardScreen {

    private static final Color DARK_BROWN = Color.web("#704B38");
    private static final Color PANEL_BROWN = Color.web("#AA8470");
    private static final Color GOLD = Color.web("#FFE08A");
    private static final Color CREAM = Color.web("#FFF4D6");
    private static final Color TEXT_BROWN = Color.web("#5C4035");

    private static final String TITLE_FONT = "Bungee";
    private static final String BUTTON_FONT = "Changa One";
    private static final String BODY_FONT = "Poppins";

    private final ParallaxBackground background =
            new ParallaxBackground();

    public void draw(
            GraphicsContext gc,
            List<LeaderboardEntry> entries,
            boolean loading,
            String error,
            double animationTime
    ) {

        gc.save();

        background.draw(gc, 0);

        gc.setFill(Color.rgb(245, 250, 255, 0.22));
        gc.fillRect(0, 0, Constants.WIDTH, Constants.HEIGHT);

        double centerX = Constants.WIDTH / 2.0;
        double floatingY = Math.sin(animationTime * 1.5) * 4;

        // TITLE
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font(TITLE_FONT, FontWeight.BOLD, 48));

        gc.setFill(DARK_BROWN);
        gc.fillText(
                "LEADERBOARD",
                centerX + 3,
                100 + floatingY + 3
        );

        gc.setFill(GOLD);
        gc.fillText(
                "LEADERBOARD",
                centerX,
                100 + floatingY
        );

        gc.setFont(Font.font(BODY_FONT, FontWeight.BOLD, 16));
        gc.setFill(CREAM);
        gc.fillText("TOP 10 HIGHEST SCORES", centerX, 137);

        // MAIN PANEL
        double panelX = centerX - 360;
        double panelY = 165;
        double panelW = 720;
        double panelH = 440;

        gc.setFill(PANEL_BROWN);
        gc.fillRoundRect(
                panelX, panelY, panelW, panelH, 30, 30
        );

        gc.setStroke(DARK_BROWN);
        gc.setLineWidth(4);
        gc.strokeRoundRect(
                panelX, panelY, panelW, panelH, 30, 30
        );

        // COLUMN HEADERS
        gc.setFont(Font.font(BODY_FONT, FontWeight.BOLD, 15));
        gc.setFill(CREAM);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.fillText("RANK", panelX + 35, panelY + 38);
        gc.fillText("PLAYER", panelX + 155, panelY + 38);

        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("SCORE", panelX + panelW - 35, panelY + 38);

        gc.setStroke(GOLD);
        gc.setLineWidth(2);
        gc.strokeLine(
                panelX + 25,
                panelY + 53,
                panelX + panelW - 25,
                panelY + 53
        );

        // LOADING
        if (loading) {
            drawMessage(gc, centerX, panelY + 225, "LOADING LEADERBOARD...");
        }

        // ERROR
        else if (error != null && !error.isBlank()) {
            drawMessage(gc, centerX, panelY + 205, "COULD NOT LOAD LEADERBOARD");

            gc.setFont(Font.font(BODY_FONT, 13));
            gc.setFill(CREAM);
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText(error, centerX, panelY + 235, 620);
        }

        // EMPTY DATA
        else if (entries == null || entries.isEmpty()) {
            drawMessage(gc, centerX, panelY + 225, "NO SCORES YET!");
        }

        // LEADERBOARD ENTRIES
        else {

            int count = Math.min(entries.size(), 10);

            for (int i = 0; i < count; i++) {

                LeaderboardEntry entry = entries.get(i);

                double rowY = panelY + 65 + (i * 34);

                Color rowColor = i % 2 == 0
                        ? Color.rgb(255, 244, 214, 0.22)
                        : Color.rgb(112, 75, 56, 0.12);

                gc.setFill(rowColor);
                gc.fillRoundRect(
                        panelX + 20,
                        rowY,
                        panelW - 40,
                        29,
                        10,
                        10
                );

                // RANK
                gc.setTextAlign(TextAlignment.LEFT);

                gc.setFont(Font.font(
                        BUTTON_FONT,
                        FontWeight.BOLD,
                        19
                ));

                gc.setFill(i == 0 ? GOLD : CREAM);

                String rank = String.format("#%02d", i + 1);

                gc.fillText(rank, panelX + 35, rowY + 22);

                // USERNAME
                gc.setFont(Font.font(
                        BODY_FONT,
                        FontWeight.BOLD,
                        14
                ));

                gc.setFill(CREAM);

                String username = entry.username() == null
                        ? "Unknown"
                        : entry.username();

                gc.fillText(
                        username,
                        panelX + 155,
                        rowY + 20,
                        350
                );

                // SCORE
                gc.setTextAlign(TextAlignment.RIGHT);

                gc.setFont(Font.font(
                        BUTTON_FONT,
                        FontWeight.BOLD,
                        19
                ));

                gc.setFill(i == 0 ? GOLD : CREAM);

                gc.fillText(
                        String.valueOf(entry.score()),
                        panelX + panelW - 35,
                        rowY + 22
                );
            }
        }

        // FOOTER
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font(
                BUTTON_FONT,
                FontWeight.BOLD,
                22
        ));

        gc.setFill(DARK_BROWN);
        gc.fillText(
                "ESC  -  BACK TO MENU",
                centerX + 2,
                660 + 2
        );

        gc.setFill(GOLD);
        gc.fillText(
                "ESC  -  BACK TO MENU",
                centerX,
                660
        );

        gc.setFont(Font.font(BODY_FONT, 12));
        gc.setFill(CREAM);
        gc.fillText(
                "PRESS R TO REFRESH",
                centerX,
                690
        );

        gc.restore();
    }

    private void drawMessage(
            GraphicsContext gc,
            double x,
            double y,
            String message
    ) {
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font(
                BUTTON_FONT,
                FontWeight.BOLD,
                26
        ));
        gc.setFill(GOLD);
        gc.fillText(message, x, y);
    }
}
