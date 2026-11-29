
package com.kelompok13.doodlequest.audio;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public final class AudioManager {

    private static MediaPlayer menuPlayer;
    private static AudioClip gameOverSound;

    private AudioManager() {
    }

    public static void initialize() {

        URL menuURL = AudioManager.class.getResource(
                "/audio/music/menu.wav"
        );

        URL gameOverURL = AudioManager.class.getResource(
                "/audio/sfx/gameover.mp3"
        );

        if (menuURL == null || gameOverURL == null) {
            throw new IllegalStateException(
                    "Audio resource not found. Check audio folder!"
            );
        }

        Media menuMedia = new Media(
                menuURL.toExternalForm()
        );

        menuPlayer = new MediaPlayer(menuMedia);

        menuPlayer.setCycleCount(
                MediaPlayer.INDEFINITE
        );

        menuPlayer.setVolume(0.35);

        gameOverSound = new AudioClip(
                gameOverURL.toExternalForm()
        );

        gameOverSound.setVolume(0.75);
    }

    // MAIN MENU MUSIC
    public static void playMenuMusic() {

        if (menuPlayer == null) return;

        if (menuPlayer.getStatus()
                != MediaPlayer.Status.PLAYING) {

            menuPlayer.play();
        }
    }

    public static void stopMenuMusic() {

        if (menuPlayer != null) {
            menuPlayer.stop();
        }
    }

    // GAME OVER SOUND
    public static void playGameOver() {

        if (gameOverSound != null) {
            gameOverSound.stop();
            gameOverSound.play();
        }
    }

    // CLEANUP
    public static void dispose() {

        if (menuPlayer != null) {
            menuPlayer.stop();
            menuPlayer.dispose();
            menuPlayer = null;
        }

        if (gameOverSound != null) {
            gameOverSound.stop();
            gameOverSound = null;
        }
    }
}
