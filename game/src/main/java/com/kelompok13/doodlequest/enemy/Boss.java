package com.kelompok13.doodlequest.enemy;

import com.kelompok13.doodlequest.common.GameObject;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Boss extends GameObject {

    private static final double BOSS_WIDTH = 225;
    private static final double BOSS_HEIGHT = 175;
    private static final double HEAD_WIDTH = 75;
    private static final double HEAD_HEIGHT = 40;

    private double animationTime = 0;

    // BOSS_PATROL_CHASE_V1
    private double patrolCenterX;
    private int patrolDirection = 1;
    private boolean chasing = false;

    public Boss(double x, double y) {
        super(x, y, BOSS_WIDTH, BOSS_HEIGHT);
        patrolCenterX = x;
    }

    public Rectangle2D getHeadBounds() {
        return new Rectangle2D(
                x + (width - HEAD_WIDTH) / 2,
                y + 10,
                HEAD_WIDTH,
                HEAD_HEIGHT
        );
    }

    // BOSS_THREE_HIT_V1
    private int health = 3;
    private boolean vulnerable = false;

    public int getHealth() {
        return health;
    }

    public void setVulnerable(boolean value) {
        vulnerable = value;
    }

    public void defeat() {
        // Sebelum final battle, stomp hanya memantulkan Player.
        if (!vulnerable || !active) {
            return;
        }

        health--;

        if (health <= 0) {
            health = 0;
            active = false;
        }
    }

    @Override
    public void update(double dt) {
        if (!active || dt <= 0) return;
        animationTime += dt;
    }

    // BOSS_ADAPTIVE_CHASE_V2
    // Boss menyesuaikan kecepatan dengan kenaikan Player.
    // Tetap berada di bawah Player ketika mengejar.
    private double previousPlayerY = Double.NaN;
    private double stuckTimer = 0;

    // DQ_ENEMY_BOSS_INNOVATION_V1
    private double progressAnchorY = Double.NaN;
    private double noProgressTime = 0;
    private boolean attackWarning = false;

    public boolean isChasing() {
        return chasing;
    }

    public double getPressure() {
        return Math.max(0, Math.min(1, (noProgressTime - 2.0) / 4.5));
    }

    public void setAttackWarning(boolean warning) {
        attackWarning = warning;
    }
    public void updateMovement(
            double dt,
            double playerX,
            double playerY,
            boolean playerPassed
    ) {
        if (!active || dt <= 0) return;
        dt = Math.min(dt, 0.05);

        if (playerPassed) {
            chasing = true;
        }

        if (!chasing) {
            // Patrol kiri-kanan sebelum kodok melewatinya.
            double patrolSpeed = 90;
            double range = 180;
            x += patrolDirection * patrolSpeed * dt;
            if (x >= patrolCenterX + range) {
                x = patrolCenterX + range;
                patrolDirection = -1;
            } else if (x <= patrolCenterX - range) {
                x = patrolCenterX - range;
                patrolDirection = 1;
            }
            progressAnchorY = Double.NaN;
            noProgressTime = 0;
        } else {
            // Progres dihitung dari kenaikan tinggi TERBAIK, bukan tiap frame.
            // Jadi kodok yang sedang turun setelah bounce tidak otomatis dianggap stuck.
            if (Double.isNaN(progressAnchorY)) {
                progressAnchorY = playerY;
            }
            if (playerY < progressAnchorY - 30) {
                progressAnchorY = playerY;
                noProgressTime = 0;
            } else {
                noProgressTime += dt;
            }

            // Saat kodok terus naik, Boss menjaga jarak 75 unit di bawah kaki.
            // Jika kodok berhenti progres, Boss perlahan menutup jarak.
            double pressure = getPressure();
            // DQ_BOSS_SAFE_GAP_V2: 205 unit aman, 55 unit saat pressure maksimum.
            double gap = 205 - 150 * pressure;
             // BOSS_STOMP_FIX_V1
            // Acuan ketinggian terbaik kodok,
            // bukan posisi kodok saat sedang turun.
            double targetY = progressAnchorY + 80 + gap;

            // Kejar cepat jika tertinggal jauh: sampai 780 unit/detik.
            // Ini catch-up terkendali, bukan teleport ke posisi kodok.
            double distance = Math.abs(targetY - y);
            double verticalSpeed = Math.min(640, 130 + distance * 1.7);
            double step = verticalSpeed * dt;
            // Boss boleh mengejar ke atas,
            // tetapi tidak ikut turun bersama kodok.
            if (targetY < y) {
                y -= Math.min(step, y - targetY);
            }

            // Jangan pernah naik melewati posisi badan kodok.
            y = Math.max(y, progressAnchorY + 12);

            double targetX = playerX + 40 - width / 2;
            double dx = targetX - x;
            double horizontalSpeed = Math.min(185, 70 + Math.abs(dx) * 0.32);
            double maxXStep = horizontalSpeed * dt;
            x += Math.max(-maxXStep, Math.min(maxXStep, dx));
        }

        x = Math.max(8, Math.min(1280 - width - 8, x));
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (!active) return;

        gc.save();
        gc.translate(x, y);

        // BOSS HP BAR
        gc.setFill(Color.rgb(30, 20, 48, 0.85));
        gc.fillRoundRect(22, -30, 181, 18, 9, 9);

        gc.setFill(vulnerable
                ? Color.web("#ff527c")
                : Color.web("#8c91a5"));

        gc.fillRoundRect(
                25, -27,
                175.0 * health / 3.0,
                12, 6, 6
        );

        double flap = Math.sin(animationTime * 6) * 10;
        double glow = 0.45 + 0.25 * Math.sin(animationTime * 4);

        Color outline = Color.web("#281539");
        Color purple = Color.web("#6944a8");
        Color darkPurple = Color.web("#43276c");
        Color lavender = Color.web("#ae85ed");
        Color cream = Color.web("#fff0cf");

        // SAYAP KIRI
        gc.save();
        gc.translate(0, flap);

        polygon(gc, outline,
                new double[]{80, 18, 4, 28},
                new double[]{85, 46, 36, 113});

        polygon(gc, purple,
                new double[]{76, 26, 14, 34},
                new double[]{84, 50, 46, 102});

        polygon(gc, lavender,
                new double[]{68, 27, 24},
                new double[]{74, 54, 53});

        gc.restore();

        // SAYAP KANAN
        gc.save();
        gc.translate(0, -flap);

        polygon(gc, outline,
                new double[]{145, 207, 221, 197},
                new double[]{85, 18, 36, 113});

        polygon(gc, purple,
                new double[]{149, 199, 211, 191},
                new double[]{84, 26, 46, 102});

        polygon(gc, lavender,
                new double[]{157, 198, 201},
                new double[]{74, 54, 53});

        gc.restore();

        // AURA UNGU
        gc.setFill(Color.rgb(185, 116, 255, glow * 0.35));
        gc.fillOval(47, 25, 131, 143);

        // BADAN BOSS
        gc.setFill(outline);
        gc.fillRoundRect(52, 42, 121, 123, 47, 47);

        gc.setFill(darkPurple);
        gc.fillRoundRect(57, 48, 111, 111, 44, 44);

        gc.setFill(purple);
        gc.fillOval(66, 52, 93, 95);

        // DADA
        gc.setFill(lavender);
        gc.fillOval(84, 92, 57, 49);

        gc.setFill(Color.web("#8b5cc4"));
        gc.fillOval(96, 105, 33, 29);

        // KEPALA
        gc.setFill(outline);
        gc.fillRoundRect(73, 8, 79, 57, 24, 24);

        gc.setFill(purple);
        gc.fillRoundRect(77, 11, 71, 50, 21, 21);

        // TANDUK KIRI
        polygon(gc, outline,
                new double[]{81, 77, 106},
                new double[]{22, -3, 18});

        polygon(gc, cream,
                new double[]{84, 82, 101},
                new double[]{19, 3, 19});

        // TANDUK KANAN
        polygon(gc, outline,
                new double[]{119, 148, 144},
                new double[]{18, -3, 22});

        polygon(gc, cream,
                new double[]{124, 143, 141},
                new double[]{19, 3, 19});

        // MATA GALAK
        gc.setFill(cream);
        gc.fillOval(86, 29, 19, 16);
        gc.fillOval(121, 29, 19, 16);

        gc.setFill(Color.web("#ef526d"));
        gc.fillOval(96, 34, 8, 9);
        gc.fillOval(121, 34, 8, 9);

        gc.setFill(outline);
        gc.fillOval(99, 36, 4, 6);
        gc.fillOval(122, 36, 4, 6);

        // ALIS MARAH
        gc.setStroke(outline);
        gc.setLineWidth(5);

        gc.strokeLine(84, 25, 106, 32);
        gc.strokeLine(141, 25, 119, 32);

        // MULUT
        gc.setFill(outline);
        gc.fillRoundRect(99, 47, 28, 12, 7, 7);

        // TARING
        polygon(gc, cream,
                new double[]{102, 108, 106},
                new double[]{48, 48, 55});

        polygon(gc, cream,
                new double[]{118, 124, 120},
                new double[]{48, 48, 55});

        // KRISTAL DADA
        polygon(gc, outline,
                new double[]{112, 129, 112, 95},
                new double[]{103, 120, 138, 120});

        polygon(gc, Color.web("#75f3ef"),
                new double[]{112, 124, 112, 100},
                new double[]{107, 120, 132, 120});

        gc.setFill(Color.rgb(112, 255, 245, glow));
        gc.fillOval(106, 113, 12, 12);

        // KAKI DAN CAKAR
        gc.setFill(outline);
        gc.fillRoundRect(63, 142, 43, 25, 12, 12);
        gc.fillRoundRect(119, 142, 43, 25, 12, 12);

        gc.setFill(purple);
        gc.fillRoundRect(67, 144, 35, 19, 10, 10);
        gc.fillRoundRect(123, 144, 35, 19, 10, 10);

        // Peringatan singkat sebelum projectile ditembakkan.
        if (attackWarning) {
            double pulse = 0.60 + 0.40 * Math.abs(Math.sin(animationTime * 16));
            gc.setStroke(Color.rgb(255, 85, 104, pulse));
            gc.setLineWidth(5);
            gc.strokeOval(75, 78, 75, 75);
            gc.setFill(Color.rgb(255, 70, 85, pulse * 0.55));
            gc.fillOval(101, 104, 23, 23);
        }
        gc.restore();
    }

    private void polygon(
            GraphicsContext gc,
            Color color,
            double[] xs,
            double[] ys
    ) {
        gc.setFill(color);
        gc.fillPolygon(xs, ys, xs.length);
    }
}