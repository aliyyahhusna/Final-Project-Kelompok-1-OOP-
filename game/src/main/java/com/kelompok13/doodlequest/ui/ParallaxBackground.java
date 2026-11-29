
package com.kelompok13.doodlequest.ui;

import com.kelompok13.doodlequest.common.Constants;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.Objects;

public class ParallaxBackground {

    private final Image[] layers;
    private final boolean level2Mode;

    private static final double[] LEVEL1_SPEEDS = {
            0.02,
            0.04,
            0.08,
            0.11,
            0.14,
            0.17,
            0.22,
            0.26,
            0.32,
            0.38
    };


    private static final double[] LEVEL2_SPEEDS = {
            0.0,
            0.08,
            0.13,
            0.0,
            0.17,
            0.18,
            0.20,
            0.24
    };

    private static final double[] LEVEL2_MAX_SHIFT = {
            0,
            70,
            110,
            0,
            130,
            145,
            160,
            180
    };

    private static final double WATERLINE_Y = 520;


    public ParallaxBackground() {
        this("level1_vertical");
    }

    public ParallaxBackground(String levelFolder) {

        level2Mode = levelFolder.equals("level2");

        String folder =
                "/images/backgrounds/" + levelFolder + "/";

        String[] files;

        if (level2Mode) {

            files = new String[]{
                    "00_sky.png",
                    "01_clouds.png",
                    "02_mountains.png",
                    "03_water_base.png",
                    "04_water_back.png",
                    "05_iceberg_reflex.png",
                    "06_iceberg.png",
                    "07_water_front.png"
            };

        }

        else if (levelFolder.equals("level1_vertical")) {

            files = new String[]{
                    "00_sky.png",
                    "01_moon.png",
                    "02_cloud5.png",
                    "03_cloud4.png",
                    "04_cloud3.png",
                    "05_cloud2.png",
                    "06_mountain.png",
                    "07_forest_mid.png",
                    "08_forest_low.png",
                    "09_forest_front.png"
            };

        }

        else {

            throw new IllegalArgumentException(
                    "Background tidak dikenal: " + levelFolder
            );
        }

        layers = new Image[files.length];

        for (int i = 0; i < files.length; i++) {

            layers[i] = new Image(
                    Objects.requireNonNull(
                            getClass().getResourceAsStream(
                                    folder + files[i]
                            ),
                            "Gambar tidak ditemukan: "
                                    + folder + files[i]
                    )
            );

            if (layers[i].isError()) {
                throw new IllegalStateException(
                        "Gagal memuat gambar: " + files[i]
                );
            }
        }
    }


    private void drawLevel1(
            GraphicsContext gc,
            double cameraY
    ) {

        double scale =
                Constants.WIDTH / layers[0].getWidth();

        double imageHeight =
                layers[0].getHeight() * scale;

        double baseY =
                Constants.HEIGHT - imageHeight;

        for (int i = 0; i < layers.length; i++) {

            Image image = layers[i];

            double y =
                    baseY + (-cameraY * LEVEL1_SPEEDS[i]);

            double width =
                    image.getWidth() * scale;

            double height =
                    image.getHeight() * scale;

            gc.drawImage(
                    image,
                    0,
                    y,
                    width,
                    height
            );
        }
    }


    private double getLayerShift(
            double cameraY,
            int index
    ) {

        double shift =
                -cameraY * LEVEL2_SPEEDS[index];

        double max =
                LEVEL2_MAX_SHIFT[index];

        return Math.max(
                -max,
                Math.min(max, shift)
        );
    }



    private void drawPanorama(
            GraphicsContext gc,
            Image image,
            double y
    ) {

        double screenW = Constants.WIDTH;
        double screenH = Constants.HEIGHT;

        double imageW = image.getWidth();
        double imageH = image.getHeight();

        double targetRatio = screenW / screenH;
        double imageRatio = imageW / imageH;

        double sourceX = 0;
        double sourceY = 0;
        double sourceW = imageW;
        double sourceH = imageH;

        if (imageRatio > targetRatio) {

            sourceW = imageH * targetRatio;
            sourceX = (imageW - sourceW) / 2;

        } else {

            sourceH = imageW / targetRatio;
            sourceY = (imageH - sourceH) / 2;
        }

        gc.drawImage(
                image,
                sourceX,
                sourceY,
                sourceW,
                sourceH,
                0,
                y,
                screenW,
                screenH
        );
    }


    private void drawIcebergPair(
            GraphicsContext gc,
            Image icebergSheet,
            Image reflexSheet,
            double sourceX,
            double sourceY,
            double sourceW,
            double sourceH,
            double reflexX,
            double reflexY,
            double reflexW,
            double reflexH,
            double destinationX,
            double destinationWidth,
            double waterline,
            double cameraShift
    ) {

        double destinationHeight =
                destinationWidth * sourceH / sourceW;

        double icebergY =
                waterline - destinationHeight + cameraShift;

        double reflexHeight =
                destinationWidth * reflexH / reflexW;

        double reflexYPosition =
                waterline + cameraShift;

        gc.drawImage(
                reflexSheet,
                reflexX,
                reflexY,
                reflexW,
                reflexH,
                destinationX,
                reflexYPosition,
                destinationWidth,
                reflexHeight
        );

        gc.drawImage(
                icebergSheet,
                sourceX,
                sourceY,
                sourceW,
                sourceH,
                destinationX,
                icebergY,
                destinationWidth,
                destinationHeight
        );
    }


    private void drawIcebergs(
            GraphicsContext gc,
            double cameraY
    ) {

        Image reflex = layers[5];
        Image iceberg = layers[6];

        double shift = getLayerShift(cameraY, 6);


        drawIcebergPair(
                gc,
                iceberg,
                reflex,
                120, 90, 660, 560,
                130, 590, 650, 540,
                35, 175,
                WATERLINE_Y,
                shift
        );

        drawIcebergPair(
                gc,
                iceberg,
                reflex,
                1600, 430, 490, 220,
                1605, 575, 490, 230,
                345, 115,
                WATERLINE_Y,
                shift
        );

        // Iceberg 3

        drawIcebergPair(
                gc,
                iceberg,
                reflex,
                2300, 85, 1450, 560,
                2300, 570, 1450, 590,
                700, 270,
                WATERLINE_Y,
                shift
        );


        drawIcebergPair(
                gc,
                iceberg,
                reflex,
                4940, 165, 630, 500,
                4940, 570, 640, 520,
                1080, 165,
                WATERLINE_Y,
                shift
        );
    }



    private void drawLevel2(
            GraphicsContext gc,
            double cameraY
    ) {

        // 1. WATER BASE

        drawPanorama(
                gc,
                layers[3],
                0
        );

        // 2. SKY

        drawPanorama(
                gc,
                layers[0],
                0
        );

        // 3. CLOUDS

        drawPanorama(
                gc,
                layers[1],
                getLayerShift(cameraY, 1)
        );

        // 4. MOUNTAINS

        drawPanorama(
                gc,
                layers[2],
                getLayerShift(cameraY, 2)
        );

        // 5. WATER REFLECTION BACK

        drawPanorama(
                gc,
                layers[4],
                getLayerShift(cameraY, 4)
        );

        // 6. ICEBERG + REFLECTION

        drawIcebergs(
                gc,
                cameraY
        );

        // 7. WATER REFLECTION FRONT

        drawPanorama(
                gc,
                layers[7],
                getLayerShift(cameraY, 7)
        );
    }


    public void draw(
            GraphicsContext gc,
            double cameraY
    ) {

        if (level2Mode) {

            drawLevel2(gc, cameraY);

        } else {

            drawLevel1(gc, cameraY);
        }
    }
}
