
package com.kelompok13.doodlequest.platform;

import com.kelompok13.doodlequest.common.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Mengatur pembuatan platform pada setiap level
public class LevelGenerator {

    private final Random random = new Random();

    private static final double START_PLATFORM_X = 580;

    // agar kedua platform tidak terlalu berdekatan.
    private static final double MIN_BRANCH_DISTANCE = 320;

    // agar susunan platform tidak terlalu simetris.
    private static final double BRANCH_Y_OFFSET = 25;

    private double lastPlatformX = START_PLATFORM_X;

    private Double lastBranchX = null;

    // Menentukan pergeseran horizontal minimum berdasarkan level.
    private double getMinGap(LevelConfig config) {
        return switch (config.getLevelNumber()) {
            case 2 -> 180;
            case 3 -> 200;
            default -> 150;
        };
    }

    // Menentukan pergeseran horizontal maksimum berdasarkan level
    private double getMaxGap(LevelConfig config) {
        return switch (config.getLevelNumber()) {
            case 2 -> 250;
            case 3 -> 270;
            default -> 220;
        };
    }

    // Menentukan probabilitas munculnya platform alternatif.
    private double getBranchChance(LevelConfig config) {
        return switch (config.getLevelNumber()) {
            case 2 -> 0.70;
            case 3 -> 0.55;
            default -> 0.85;
        };
    }

    // Menghasilkan posisi horizontal platform baru
    private double generateReachableX(
            double previousX,
            LevelConfig config
    ) {


        double maxX = Math.max(
                0,
                Constants.WIDTH - Constants.PLATFORM_WIDTH
        );

        // Mengambil batas pergeseran sesuai level.
        double minGap = getMinGap(config);
        double maxGap = getMaxGap(config);


        double distance = minGap
                + random.nextDouble() * (maxGap - minGap);

        double direction = random.nextBoolean() ? 1 : -1;

        double nextX = previousX + distance * direction;

        if (nextX < 0 || nextX > maxX) {
            nextX = previousX - distance * direction;
        }

        return Math.max(0, Math.min(maxX, nextX));
    }

    // Membuat satu baris platform yang terdiri dari
    // platform utama dan platform alternatif
    private void generatePlatformRow(
            List<Platform> platforms,
            LevelConfig config,
            double y
    ) {

        double previousX = lastPlatformX;

        double mainX = generateReachableX(
                previousX,
                config
        );

        // Platform alternatif belum memiliki posisi.
        Double branchX = null;

        // Menentukan apakah platform alternatif akan dibuat berdasarkan level
        if (random.nextDouble() < getBranchChance(config)) {

            // Menentukan batas horizontal area platform.
            double maxX = Constants.WIDTH
                    - Constants.PLATFORM_WIDTH;

            // Mencoba mencari posisi platform alternatif
            for (int attempt = 0; attempt < 30; attempt++) {

                double originX = previousX;

                if (lastBranchX != null
                        && random.nextBoolean()) {
                    originX = lastBranchX;
                }

                double candidateX = generateReachableX(
                        originX,
                        config
                );

                if (candidateX >= 0
                        && candidateX <= maxX
                        && Math.abs(candidateX - mainX)
                        >= MIN_BRANCH_DISTANCE) {

                    branchX = candidateX;

                    break;
                }
            }
        }

        // Membuat platform alternatif hanya jika nemu posisi sesuai
        if (branchX != null) {

            List<PlatformType> availableTypes =
                    new ArrayList<>(
                            config.getAllowedPlatforms()
                    );

            // Memilih jenis platform alternatif secara acak
            PlatformType branchType = availableTypes.get(
                    random.nextInt(availableTypes.size())
            );

            // Membuat platform alternatif sesuai jenis dan level.
            platforms.add(
                    PlatformFactory.create(
                            branchType,
                            branchX,
                            y + BRANCH_Y_OFFSET,
                            config.getLevelNumber()
                    )
            );
        }

        // Membuat platform utama sesuai tema level.
        platforms.add(
                PlatformFactory.create(
                        PlatformType.NORMAL,
                        mainX,
                        y,
                        config.getLevelNumber()
                )
        );

        lastPlatformX = mainX;
        lastBranchX = branchX;
    }

    // Membuat platform awal sesuai pengaturan level.
    public List<Platform> generate(
            LevelConfig config,
            double startY,
            int platformCount
    ) {

        List<Platform> platforms = new ArrayList<>();

        if (platformCount <= 0) {
            return platforms;
        }

        lastPlatformX = START_PLATFORM_X;
        lastBranchX = null;

        for (int i = 0; i < platformCount; i++) {

            // Nilai Y semakin kecil berarti platform semakin tinggi.
            // Jarak vertikal mengikuti konfigurasi masing-masing level.
            double y = startY -
                    (i * config.getVerticalSpacing());

            generatePlatformRow(
                    platforms,
                    config,
                    y
            );
        }

        return platforms;
    }

    // Membuat platform tambahan di atas platform terakhir.
    // untuk continuous platform spawning.
    public List<Platform> generateNext(
            LevelConfig config,
            double lastPlatformY,
            int platformCount
    ) {

        List<Platform> platforms = new ArrayList<>();

        if (platformCount <= 0) {
            return platforms;
        }

        for (int i = 0; i < platformCount; i++) {

            // Mulai dari satu jarak di atas platform sebelumnya.
            double y = lastPlatformY -
                    ((i + 1) * config.getVerticalSpacing());

            // Melanjutkan jalur berdasarkan posisi platform terakhir
            generatePlatformRow(
                    platforms,
                    config,
                    y
            );
        }

        return platforms;
    }

    // Menghapus platform yang sudah tidak aktif.
    public void removeInactivePlatforms(List<Platform> platforms) {

        // Menghapus objek platform dengan status inactive
        platforms.removeIf(platform -> !platform.isActive());
    }
}
