package com.kelompok13.doodlequest.ui;

import javafx.scene.text.Font;

import java.net.URL;

public final class FontManager {

    private static boolean initialized = false;

    private FontManager() {
    }

    public static void initialize() {

        if (initialized) {
            return;
        }

        load("/fonts/Bungee-Regular.ttf");
        load("/fonts/ChangaOne-Regular.ttf");
        //load("/fonts/ChangaOne-Italic.ttf");

        load("/fonts/Poppins-Regular.ttf");
        load("/fonts/Poppins-Bold.ttf");
        load("/fonts/Poppins-ExtraBold.ttf");

        initialized = true;
    }

    private static void load(String path) {

        URL url = FontManager.class.getResource(path);

        if (url == null) {
            System.err.println(
                    "Font tidak ditemukan: " + path
            );
            return;
        }

        Font font = Font.loadFont(
                url.toExternalForm(),
                16
        );

        if (font == null) {
            System.err.println(
                    "Gagal memuat font: " + path
            );
            return;
        }

        System.out.println(
                "Font loaded: " + font.getName()
                        + " | Family: " + font.getFamily()
        );
    }
}
