package com.kelompok13.doodlequest.enemy;
import javafx.geometry.Rectangle2D;

import com.kelompok13.doodlequest.common.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;

public abstract class Enemy extends GameObject {

    private final EnemyType type;
    private final double animationOffset;

    protected Enemy(double x, double y, EnemyType type) {
        super(x, y, 64, 64);
        this.type = type;
        this.animationOffset = (x + y) * 0.017;
    }

    public EnemyType getType() {
        return type;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void defeat() {
        active = false;
    }

    // TIGHT_ENEMY_HITBOX_V1
    // Hitbox enemy dibuat lebih mepet ke badan monster.
    @Override
    public Rectangle2D getBounds() {
        return new Rectangle2D(
                x + 10,
                y + 12,
                width - 20,
                height - 18
        );
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (!active) {
            return;
        }

        double time = System.nanoTime() / 1_000_000_000.0
                + animationOffset;

        gc.save();

        // Semua animasi hanya mengubah gambar.
        // Posisi dan hitbox collision tetap 64x64.
        gc.translate(x, y);

        if (type == EnemyType.STATIONARY) {
            drawStationary(gc, time);
        } else {
            drawMoving(gc, time);
        }

        gc.restore();
    }

    // MONSTER MERAH: DURI, TANDUK, MATA GALAK
    private void drawStationary(GraphicsContext gc, double time) {

        double pulse = Math.sin(time * 3.5) * 0.035;
        double wobble = Math.sin(time * 2.4) * 2;

        gc.translate(32, 32 + wobble);
        gc.scale(1 + pulse, 1 - pulse);
        gc.translate(-32, -32);

        Color outline = Color.web("#421326");
        Color body = Color.web("#d82049");
        Color shadow = Color.web("#951337");
        Color horn = Color.web("#ffe5ab");

        // Duri kiri dan kanan
        polygon(gc, outline,
                new double[]{3, 18, 16},
                new double[]{27, 21, 39});

        polygon(gc, shadow,
                new double[]{7, 18, 16},
                new double[]{28, 25, 36});

        polygon(gc, outline,
                new double[]{61, 46, 48},
                new double[]{27, 21, 39});

        polygon(gc, shadow,
                new double[]{57, 46, 48},
                new double[]{28, 25, 36});

        // Tanduk kiri
        polygon(gc, outline,
                new double[]{13, 16, 29},
                new double[]{20, 1, 17});

        polygon(gc, horn,
                new double[]{17, 18, 26},
                new double[]{17, 6, 19});

        // Tanduk kanan
        polygon(gc, outline,
                new double[]{35, 48, 51},
                new double[]{17, 1, 21});

        polygon(gc, horn,
                new double[]{38, 47, 47},
                new double[]{19, 6, 19});

        // Badan dengan outline tebal
        gc.setFill(outline);
        gc.fillRoundRect(5, 16, 54, 45, 21, 21);

        gc.setFill(body);
        gc.fillRoundRect(8, 18, 48, 39, 18, 18);

        // Bagian bawah lebih gelap
        gc.setFill(shadow);
        gc.fillRoundRect(10, 45, 44, 12, 12, 12);

        // Kilau badan
        gc.setFill(Color.web("#ff7283"));
        gc.fillOval(14, 21, 15, 7);

        // Mata putih
        gc.setFill(Color.web("#fff4df"));
        gc.fillOval(16, 29, 13, 13);
        gc.fillOval(36, 29, 13, 13);

        // Pupil menatap ke depan
        gc.setFill(outline);
        gc.fillOval(23, 34, 5, 6);
        gc.fillOval(37, 34, 5, 6);

        // Alis marah
        gc.setStroke(outline);
        gc.setLineWidth(4);
        gc.strokeLine(14, 27, 29, 33);
        gc.strokeLine(50, 27, 35, 33);

        // Mulut galak
        gc.setFill(outline);
        gc.fillRoundRect(24, 45, 17, 9, 5, 5);

        // Dua taring putih
        polygon(gc, horn,
                new double[]{26, 31, 29},
                new double[]{46, 46, 52});

        polygon(gc, horn,
                new double[]{35, 40, 37},
                new double[]{46, 46, 52});

        // Pipi
        gc.setFill(Color.web("#f44a68"));
        gc.fillOval(11, 42, 9, 5);
        gc.fillOval(45, 42, 9, 5);
    }

    // MONSTER ORANYE: SAYAP, TANDUK, TARING
    private void drawMoving(GraphicsContext gc, double time) {

        double bob = Math.sin(time * 5) * 4;
        double flap = Math.sin(time * 14) * 6;
        double tilt = Math.sin(time * 4) * 3;

        gc.translate(32, 32 + bob);
        gc.rotate(tilt);
        gc.translate(-32, -32);

        Color outline = Color.web("#563126");
        Color body = Color.web("#ff8a20");
        Color shadow = Color.web("#d65324");
        Color cream = Color.web("#fff0cc");

        // Sayap kiri mengepak
        gc.setFill(outline);
        gc.fillOval(0, 22 + flap, 23, 24);

        gc.setFill(cream);
        gc.fillOval(3, 24 + flap, 18, 19);

        // Sayap kanan mengepak
        gc.setFill(outline);
        gc.fillOval(41, 22 - flap, 23, 24);

        gc.setFill(cream);
        gc.fillOval(44, 24 - flap, 17, 19);

        // Tanduk kecil
        polygon(gc, outline,
                new double[]{17, 22, 29},
                new double[]{21, 5, 22});

        polygon(gc, cream,
                new double[]{20, 22, 26},
                new double[]{19, 9, 21});

        polygon(gc, outline,
                new double[]{36, 43, 48},
                new double[]{22, 5, 21});

        polygon(gc, cream,
                new double[]{39, 43, 45},
                new double[]{21, 9, 19});

        // Badan utama
        gc.setFill(outline);
        gc.fillOval(10, 15, 45, 45);

        gc.setFill(body);
        gc.fillOval(13, 18, 39, 39);

        // Bayangan bawah
        gc.setFill(shadow);
        gc.fillArc(16, 34, 33, 21,
                180, 180, ArcType.ROUND);

        // Highlight
        gc.setFill(Color.web("#ffd16a"));
        gc.fillOval(18, 22, 13, 8);

        // Mata
        gc.setFill(cream);
        gc.fillOval(20, 29, 11, 13);
        gc.fillOval(36, 29, 11, 13);

        gc.setFill(outline);
        gc.fillOval(26, 33, 4, 6);
        gc.fillOval(37, 33, 4, 6);

        // Alis jahil
        gc.setStroke(outline);
        gc.setLineWidth(3);
        gc.strokeLine(19, 29, 31, 26);
        gc.strokeLine(36, 26, 48, 29);

        // Mulut dengan taring
        gc.setFill(outline);
        gc.fillRoundRect(27, 45, 13, 9, 6, 6);

        polygon(gc, cream,
                new double[]{28, 32, 30},
                new double[]{45, 45, 51});

        polygon(gc, cream,
                new double[]{35, 39, 37},
                new double[]{45, 45, 51});

        // Pipi imut
        gc.setFill(Color.web("#ffb94c"));
        gc.fillOval(16, 42, 8, 5);
        gc.fillOval(43, 42, 7, 5);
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
