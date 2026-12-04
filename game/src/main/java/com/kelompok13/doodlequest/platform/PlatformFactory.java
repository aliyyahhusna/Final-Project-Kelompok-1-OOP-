
package com.kelompok13.doodlequest.platform;

// Factory untuk membuat platform sesuai jenis yang dibutuhkan.
public class PlatformFactory {

    // Method lama untuk menjaga kompatibilitas kode.
    public static Platform create(
            PlatformType type,
            double x,
            double y
    ) {

        return create(
                type,
                x,
                y,
                type == PlatformType.BREAKABLE ? 2 : 1
        );
    }

    // Membuat platform berdasarkan jenis dan level.
    public static Platform create(
            PlatformType type,
            double x,
            double y,
            int level
    ) {

        switch (type) {

            case NORMAL:
                // Membuat platform biasa sesuai level.
                return new NormalPlatform(x, y, level);

            case MOVING:
                // Membuat platform bergerak sesuai level.
                return new MovingPlatform(x, y, level);

            case BREAKABLE:
                // Membuat platform yang dapat hancur sesuai level.
                return new BreakablePlatform(x, y, level);

            default:
                throw new IllegalArgumentException(
                        "Jenis platform tidak tersedia: " + type
                );
        }
    }
}
