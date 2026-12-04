
package com.kelompok13.doodlequest.platform;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.player.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class MovingPlatform extends Platform {

    // Gambar moving platform berdasarkan level.
    private final Image platformImage;

    // Kecepatan dan jarak gerak platform.
    private static final double MOVE_SPEED = 90;
    private static final double MOVE_DISTANCE = 120;

    private final double startX;
    private int direction = 1;

    // Constructor lama untuk menjaga kompatibilitas.
    public MovingPlatform(double x, double y) {
        this(x, y, 1);
    }

    // Constructor dengan informasi level.
    public MovingPlatform(double x, double y, int level) {
        super(x, y, level);

        // Posisi awal digunakan sebagai batas gerakan.
        this.startX = x;

        // Memuat gambar moving platform sesuai level.
        this.platformImage = loadPlatformImage("moving");
    }

    // Menggerakkan platform ke kiri dan kanan.
    @Override
    public void update(double dt) {
        if (!active) {
            return;
        }

        x += MOVE_SPEED * direction * dt;

        // Kalau sudah mencapai batas kanan, platform berbalik arah.
        if (x >= startX + MOVE_DISTANCE) {
            x = startX + MOVE_DISTANCE;
            direction = -1;
        }

        // Kalau sudah mencapai batas kiri, platform bergerak ke kanan lagi.
        if (x <= startX - MOVE_DISTANCE) {
            x = startX - MOVE_DISTANCE;
            direction = 1;
        }

        // Menjaga agar platform tidak keluar dari area permainan.
        if (x < 0) {
            x = 0;
            direction = 1;
        }

        if (x + width > Constants.WIDTH) {
            x = Constants.WIDTH - width;
            direction = -1;
        }
    }

    // Menampilkan gambar platform pada posisi terbarunya.
    @Override
    public void draw(GraphicsContext gc) {
        if (!active) {
            return;
        }

        if (platformImage != null) {

            // Menjaga ketajaman gambar pixel art.
            boolean previousSmoothing =
                    gc.isImageSmoothing();

            gc.setImageSmoothing(false);

            // Menggambar sprite mengikuti posisi platform.
            gc.drawImage(
                    platformImage,
                    x,
                    y,
                    width,
                    height
            );

            gc.setImageSmoothing(previousSmoothing);

        } else {

            // Tampilan cadangan jika gambar gagal dimuat.
            gc.setFill(Color.SADDLEBROWN);

            gc.fillRoundRect(
                    x,
                    y,
                    width,
                    height,
                    10,
                    10
            );
        }
    }

    @Override
    public void onLanded(Player player) {
        // Player tetap memantul meskipun platform bergerak.
        player.bounce();
    }
}
