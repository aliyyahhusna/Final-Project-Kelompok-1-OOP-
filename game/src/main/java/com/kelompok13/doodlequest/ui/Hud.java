
package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.core.GameObserver;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.Objects;

public final class Hud implements GameObserver {

    private int level = 1;
    private int lives = 3;
    private int score = 0;
    private double height = 0;

    // =====================================
    // BROWN & GOLD COLOR PALETTE
    // =====================================

    private static final Color DARK_BROWN =
            Color.web("#704B38");

    private static final Color BORDER_BROWN =
            Color.web("#8D624B");

    private static final Color PANEL_BROWN =
            Color.web("#AA8470");

    private static final Color PANEL_LIGHT =
            Color.web("#BE9A82");

    private static final Color GOLD =
            Color.web("#FFE08A");

    private static final Color CREAM =
            Color.web("#FFF4D6");

    private static final Color WHITE =
            Color.WHITE;

    // =====================================
    // HEART ASSETS
    // =====================================

    private final Image heartFull;
    private final Image heartEmpty;

    public Hud() {

        heartFull = loadImage(
                "/images/ui/hud/heart_full.png"
        );

        heartEmpty = loadImage(
                "/images/ui/hud/heart_empty.png"
        );
    }

    private Image loadImage(String path) {

        return new Image(
                Objects.requireNonNull(
                        getClass().getResourceAsStream(path),
                        "HUD image tidak ditemukan: " + path
                )
        );
    }

    // =====================================
    // GAME OBSERVER
    // =====================================

    @Override
    public void onGameUpdated(
            int lev,
            int hp,
            int sc,
            double maxH
    ) {

        level = lev;
        lives = hp;
        score = sc;
        height = maxH;
    }

    // =====================================
    // DRAW HUD
    // =====================================

    public void draw(GraphicsContext gc) {

        gc.save();

        gc.setTextAlign(TextAlignment.LEFT);

        // MAIN PANEL
        drawOuterPanel(
                gc, 20, 18, 600, 82
        );

        // HEIGHT PANEL
        drawOuterPanel(
                gc, 1030, 18, 230, 68
        );

        // =================================
        // LEVEL
        // =================================

        drawInnerPanel(
                gc, 34, 29, 100, 60
        );

        gc.setFill(CREAM);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                12
        ));

        gc.fillText("LEVEL", 47, 49);

        gc.setFill(WHITE);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.EXTRA_BOLD,
                22
        ));

        gc.fillText(
                String.valueOf(level),
                47,
                77
        );

        // =================================
        // LIVES / HEARTS
        // =================================

        drawInnerPanel(
                gc, 143, 29, 210, 60
        );

        gc.setFill(CREAM);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                12
        ));

        gc.fillText("NYAWA", 155, 49);

        // Draw hearts
        for (int i = 0; i < 3; i++) {

            Image heart = (i < lives)
                    ? heartFull
                    : heartEmpty;

            gc.drawImage(
                    heart,
                    155 + (i * 34),
                    53,
                    30,
                    27
            );
        }

        // =================================
        // SCORE
        // =================================

        drawInnerPanel(
                gc, 362, 29, 244, 60
        );

        gc.setFill(CREAM);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                12
        ));

        gc.fillText("SKOR", 376, 49);

        gc.setFill(WHITE);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.EXTRA_BOLD,
                22
        ));

        gc.fillText(
                String.valueOf(score),
                376,
                77
        );

        // =================================
        // HEIGHT
        // =================================

        drawInnerPanel(
                gc, 1041, 27, 208, 50
        );

        gc.setFill(CREAM);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.BOLD,
                11
        ));

        gc.fillText("TINGGI", 1054, 45);

        gc.setFill(WHITE);
        gc.setFont(Font.font(
                "Poppins",
                FontWeight.EXTRA_BOLD,
                19
        ));

        gc.fillText(
                (int) height + " m",
                1054,
                68
        );

        gc.restore();
    }

    // =====================================
    // OUTER PANEL
    // =====================================

    private void drawOuterPanel(
            GraphicsContext gc,
            double x,
            double y,
            double w,
            double h
    ) {

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.22));

        gc.fillRoundRect(
                x + 4, y + 5,
                w, h,
                16, 16
        );

        // Dark brown border
        gc.setFill(DARK_BROWN);

        gc.fillRoundRect(
                x, y,
                w, h,
                16, 16
        );

        // Wooden brown panel
        gc.setFill(PANEL_BROWN);

        gc.fillRoundRect(
                x + 5, y + 5,
                w - 10, h - 10,
                12, 12
        );

        // Soft wooden highlight
        gc.setFill(Color.rgb(255, 255, 255, 0.13));

        gc.fillRoundRect(
                x + 10, y + 8,
                w - 20, 7,
                8, 8
        );
    }

    // =====================================
    // INNER PANEL
    // =====================================

    private void drawInnerPanel(
            GraphicsContext gc,
            double x,
            double y,
            double w,
            double h
    ) {

        // Dark brown border
        gc.setFill(DARK_BROWN);

        gc.fillRoundRect(
                x, y,
                w, h,
                11, 11
        );

        // Light wooden interior
        gc.setFill(PANEL_LIGHT);

        gc.fillRoundRect(
                x + 4, y + 4,
                w - 8, h - 8,
                8, 8
        );

        // Subtle highlight
        gc.setFill(Color.rgb(255, 255, 255, 0.16));

        gc.fillRoundRect(
                x + 8, y + 7,
                w - 16, 3,
                4, 4
        );
    }
}
