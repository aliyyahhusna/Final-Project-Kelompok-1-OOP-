
package com.kelompok13.doodlequest.platform;

import com.kelompok13.doodlequest.player.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class BreakablePlatform extends Platform {

    // Gambar breakable platform berdasarkan level.
    private final Image platformImage;

    // Constructor lama untuk menjaga kompatibilitas.
    public BreakablePlatform(double x, double y) {
        this(x, y, 2);
    }

    // Constructor dengan informasi level.
    public BreakablePlatform(double x, double y, int level) {
        super(x, y, level);

        // Level 1 tidak memiliki aset breakable platform.
        this.platformImage = this.level >= 2
                ? loadPlatformImage("breakable")
                : null;
    }

    // Platform tidak bergerak selama masih aktif.
    @Override
    public void update(double dt) {
        // Tidak ada pergerakan pada platform ini.
    }

    // Menampilkan platform selama belum hancur.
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

            // Menggambar sprite sesuai posisi dan ukuran platform.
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
            gc.setFill(Color.SLATEGRAY);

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

        if (!active) {
            return;
        }

        // Player memantul sebelum platform dihancurkan.
        player.bounce();

        // Platform menjadi tidak aktif setelah diinjak.
        active = false;
    }
}
