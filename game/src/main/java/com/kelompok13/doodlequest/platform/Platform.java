
package com.kelompok13.doodlequest.platform;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.common.GameObject;
import com.kelompok13.doodlequest.player.Player;
import javafx.scene.image.Image;

import java.io.InputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

// Class dasar yang menjadi induk semua jenis platform.
public abstract class Platform extends GameObject {

    // Menyimpan level tempat platform dibuat.
    protected final int level;

    // Cache agar gambar yang sama tidak dimuat berulang kali.
    private static final Map<String, Image> IMAGE_CACHE =
            new HashMap<>();

    // Constructor lama untuk menjaga kompatibilitas kode.
    protected Platform(double x, double y) {
        this(x, y, 1);
    }

    // Constructor dengan informasi level.
    protected Platform(double x, double y, int level) {
        super(
                x,
                y,
                Constants.PLATFORM_WIDTH,
                Constants.PLATFORM_HEIGHT
        );

        // Memastikan level berada dalam rentang 1 sampai 3.
        this.level = Math.max(1, Math.min(3, level));
    }

    // Memuat gambar berdasarkan jenis platform dan level.
    protected Image loadPlatformImage(String type) {

        String path = "/images/platforms/level"
                + level + "/" + type + ".png";

        // Menggunakan gambar yang sudah tersimpan di cache.
        if (IMAGE_CACHE.containsKey(path)) {
            return IMAGE_CACHE.get(path);
        }

        // Mengambil gambar dari folder resources.
        try (InputStream imageStream =
                     Platform.class.getResourceAsStream(path)) {

            if (imageStream == null) {
                System.err.println(
                        "Platform image not found: " + path
                );

                IMAGE_CACHE.put(path, null);
                return null;
            }

            Image image = new Image(imageStream);

            if (image.isError()) {
                System.err.println(
                        "Failed to load platform image: " + path
                );

                IMAGE_CACHE.put(path, null);
                return null;
            }

            // Menyimpan gambar agar dapat digunakan kembali.
            IMAGE_CACHE.put(path, image);

            return image;

        } catch (IOException e) {
            System.err.println(
                    "Failed to load platform: " + path
            );

            IMAGE_CACHE.put(path, null);
            return null;
        }
    }

    // Efek yang dijalankan ketika player berhasil mendarat.
    public abstract void onLanded(Player player);
}
