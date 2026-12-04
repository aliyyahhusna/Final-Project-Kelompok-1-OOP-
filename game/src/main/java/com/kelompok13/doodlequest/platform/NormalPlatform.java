
package com.kelompok13.doodlequest.platform;

import com.kelompok13.doodlequest.player.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class NormalPlatform extends Platform {

    // Gambar platform sesuai level.
    private final Image platformImage;

    // Constructor lama untuk menjaga kompatibilitas.
    public NormalPlatform(double x, double y) {
        this(x, y, 1);
    }

    // Constructor untuk menentukan platform sesuai level.
    public NormalPlatform(double x, double y, int level) {
        super(x, y, level);

        // Memuat gambar normal platform berdasarkan level.
        this.platformImage = loadPlatformImage("normal");
    }

    // Platform biasa tidak memiliki gerakan khusus.
    @Override
    public void update(double dt) {
        // Posisi platform tetap.
    }

    // Menampilkan platform pada posisi yang sudah ditentukan.
    @Override
    public void draw(GraphicsContext gc) {

        if (!active) {
            return;
        }

        if (platformImage != null) {

            // Menjaga tampilan pixel art agar tidak buram.
            boolean previousSmoothing =
                    gc.isImageSmoothing();

            gc.setImageSmoothing(false);

            // Menggambar sprite sesuai ukuran platform.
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
            gc.setFill(Color.FORESTGREEN);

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
        // Player memantul kembali setelah mendarat.
        player.bounce();
    }
}
