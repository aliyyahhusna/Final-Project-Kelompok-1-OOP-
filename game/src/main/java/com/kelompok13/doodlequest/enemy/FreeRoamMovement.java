package com.kelompok13.doodlequest.enemy;

import com.kelompok13.doodlequest.common.Constants;

/**
 * Enemy bergerak bebas di udara.
 * Tidak mengikuti posisi platform.
 */
public class FreeRoamMovement implements MovementStrategy {

    private final double centerX;
    private final double centerY;
    private final double rangeX;
    private final double rangeY;
    private final double speed;

    private double elapsed = 0;

    public FreeRoamMovement(
            double x,
            double y,
            double rangeX,
            double rangeY,
            double speed
    ) {
        this.centerX = x;
        this.centerY = y;
        this.rangeX = rangeX;
        this.rangeY = rangeY;
        this.speed = speed;
    }

    @Override
    public void move(Enemy enemy, double dt) {

        if (!enemy.isActive() || dt <= 0) {
            return;
        }

        elapsed += Math.min(dt, 0.05);

        // Gerak horizontal
        double newX = centerX
                + Math.sin(elapsed * speed) * rangeX;

        // Gerak vertikal dengan ritme berbeda
        double newY = centerY
                + Math.sin(elapsed * speed * 1.4) * rangeY;

        // Jangan keluar dari sisi kiri dan kanan dunia.
        newX = Math.max(
                0,
                Math.min(Constants.WIDTH - enemy.getWidth(), newX)
        );

        enemy.setPosition(newX, newY);
    }
}