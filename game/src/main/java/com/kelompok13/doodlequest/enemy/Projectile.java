
package com.kelompok13.doodlequest.enemy;

import com.kelompok13.doodlequest.common.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Projectile extends GameObject {

    private double velocityX;
    private double velocityY;

    private static final double SIZE = 12;

    public Projectile() {
        super(0, 0, SIZE, SIZE);
        active = false;
    }

    public void activate(
            double x,
            double y,
            double velocityX,
            double velocityY) {

        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.active = true;
    }

    public void deactivate() {
        active = false;
        velocityX = 0;
        velocityY = 0;
    }

    @Override
    public void update(double dt) {
        if (!active || dt <= 0) {
            return;
        }

        x += velocityX * dt;
        y += velocityY * dt;
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (!active) {
            return;
        }

        // Memperbesar tampilan projectile agar mudah terlihat.
        double visualSize = 26;

        double drawX = x + (width - visualSize) / 2;
        double drawY = y + (height - visualSize) / 2;

        // Cahaya luar.
        gc.setFill(Color.rgb(255, 80, 80, 0.35));
        gc.fillOval(
                drawX - 6,
                drawY - 6,
                visualSize + 12,
                visualSize + 12
        );

        // Peluru utama.
        gc.setFill(Color.ORANGERED);
        gc.fillOval(drawX, drawY, visualSize, visualSize);

        // Bagian tengah peluru.
        gc.setFill(Color.YELLOW);
        gc.fillOval(
                drawX + 8,
                drawY + 8,
                visualSize - 16,
                visualSize - 16
        );
    }
}
