package com.kelompok13.doodlequest.audio;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;

public final class AudioManager {

    // MUSIC
    private static MediaPlayer menuPlayer;
    private static MediaPlayer level1Player;
    private static MediaPlayer level2Player;
    private static MediaPlayer level3Player;

    // SOUND EFFECTS
    private static AudioClip gameOverSound;
    private static AudioClip victorySound;
    private static AudioClip jumpSound;
    private static AudioClip levelTransitionSound;
    private static AudioClip fallSound;
    private static AudioClip bossShootSound;

    // BUTTON SOUNDS
    private static AudioClip startGameSound;
    private static AudioClip buttonClickSound;
    private static AudioClip buttonHoverSound;

    private AudioManager() {
    }

    // INITIALIZE ALL AUDIO
    public static void initialize() {

        URL menuURL = getResource("/audio/music/menu.wav");
        URL level1URL = getResource("/audio/music/level1.mp3");
        URL level2URL = getResource("/audio/music/level2.mp3");
        URL level3URL = getResource("/audio/music/level3.mp3");

        URL gameOverURL = getResource("/audio/sfx/gameover.mp3");
        URL victoryURL = getResource("/audio/sfx/victory.mp3");
        URL jumpURL = getResource("/audio/sfx/jump.mp3");
        URL transitionURL = getResource("/audio/sfx/level-transition.mp3");
        URL fallURL = getResource("/audio/sfx/fall.mp3");
        URL bossShootURL = getResource(
                "/audio/sfx/boss-shoot.mp3"
        );

        URL startGameURL = getResource("/audio/sfx/start-game.mp3");
        URL buttonClickURL = getResource("/audio/sfx/button-click.mp3");
        URL buttonHoverURL = getResource("/audio/sfx/button-hover.mp3");

        // CHECK ALL RESOURCES
        if (menuURL == null ||
                level1URL == null ||
                level2URL == null ||
                level3URL == null ||
                gameOverURL == null ||
                victoryURL == null ||
                jumpURL == null ||
                transitionURL == null ||
                fallURL == null ||
                startGameURL == null ||
                buttonClickURL == null ||
                buttonHoverURL == null) {

            throw new IllegalStateException(
                    "Audio resource not found! Check src/main/resources/audio/"
            );
        }

        // MAIN MENU MUSIC
        menuPlayer = new MediaPlayer(
                new Media(menuURL.toExternalForm())
        );

        menuPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        menuPlayer.setVolume(0.35);

        // LEVEL 1 MUSIC
        level1Player = new MediaPlayer(
                new Media(level1URL.toExternalForm())
        );

        level1Player.setCycleCount(MediaPlayer.INDEFINITE);
        level1Player.setVolume(0.30);

        // LEVEL 2 MUSIC
        level2Player = new MediaPlayer(
                new Media(level2URL.toExternalForm())
        );

        level2Player.setCycleCount(MediaPlayer.INDEFINITE);
        level2Player.setVolume(0.30);

        // LEVEL 3 MUSIC
        level3Player = new MediaPlayer(
                new Media(level3URL.toExternalForm())
        );

        level3Player.setCycleCount(MediaPlayer.INDEFINITE);
        level3Player.setVolume(0.30);

        // GAME OVER SOUND
        gameOverSound = new AudioClip(
                gameOverURL.toExternalForm()
        );

        gameOverSound.setVolume(0.75);

        // VICTORY SOUND
        victorySound = new AudioClip(
                victoryURL.toExternalForm()
        );

        victorySound.setVolume(0.80);

        // JUMP SOUND
        jumpSound = new AudioClip(
                jumpURL.toExternalForm()
        );

        jumpSound.setVolume(0.40);

        // LEVEL TRANSITION SOUND
        levelTransitionSound = new AudioClip(
                transitionURL.toExternalForm()
        );

        levelTransitionSound.setVolume(0.75);

        // FALL SOUND
        fallSound = new AudioClip(
                fallURL.toExternalForm()
        );

        fallSound.setVolume(0.75);

        // BOSS PROJECTILE
        if (bossShootURL == null) {
            throw new IllegalStateException(
                    "Boss shoot sound not found!"
            );
        }

        bossShootSound = new AudioClip(
                bossShootURL.toExternalForm()
        );

        bossShootSound.setVolume(0.65);

        // START GAME SOUND
        startGameSound = new AudioClip(
                startGameURL.toExternalForm()
        );

        startGameSound.setVolume(0.85);

        // NORMAL BUTTON CLICK SOUND
        buttonClickSound = new AudioClip(
                buttonClickURL.toExternalForm()
        );

        buttonClickSound.setVolume(0.65);

        // BUTTON HOVER SOUND
        buttonHoverSound = new AudioClip(
                buttonHoverURL.toExternalForm()
        );

        buttonHoverSound.setVolume(0.45);
    }

    // RESOURCE LOADER
    private static URL getResource(String path) {
        return AudioManager.class.getResource(path);
    }

    // MAIN MENU MUSIC
    public static void playMenuMusic() {

        stopLevel1Music();

        if (menuPlayer != null &&
                menuPlayer.getStatus() != MediaPlayer.Status.PLAYING) {

            menuPlayer.play();
        }
    }

    public static void stopMenuMusic() {

        if (menuPlayer != null) {
            menuPlayer.stop();
        }
    }

    // LEVEL 1 MUSIC
    public static void playLevel1Music() {

        stopMenuMusic();
        stopLevel2Music();
        stopLevel3Music();

        if (level1Player != null &&
                level1Player.getStatus() != MediaPlayer.Status.PLAYING) {

            level1Player.play();
        }
    }

    public static void stopLevel1Music() {

        if (level1Player != null) {
            level1Player.stop();
        }
    }

    // LEVEL 2 MUSIC
    public static void playLevel2Music() {

        stopMenuMusic();
        stopLevel1Music();
        stopLevel3Music();

        if (level2Player != null &&
                level2Player.getStatus() != MediaPlayer.Status.PLAYING) {

            level2Player.play();
        }
    }

    public static void stopLevel2Music() {

        if (level2Player != null) {
            level2Player.stop();
        }
    }

    // LEVEL 3 MUSIC
    public static void playLevel3Music() {

        stopMenuMusic();
        stopLevel1Music();
        stopLevel2Music();

        if (level3Player != null &&
                level3Player.getStatus() != MediaPlayer.Status.PLAYING) {

            level3Player.play();
        }
    }

    public static void stopLevel3Music() {

        if (level3Player != null) {
            level3Player.stop();
        }
    }

    // GAME OVER SOUND
    public static void playGameOver() {

        if (gameOverSound != null) {
            gameOverSound.stop();
            gameOverSound.play();
        }
    }

    // VICTORY SOUND
    public static void playVictory() {

        if (victorySound != null) {
            victorySound.stop();
            victorySound.play();
        }
    }

    // JUMP SOUND
    public static void playJump() {

        if (jumpSound != null) {
            jumpSound.play();
        }
    }

    // LEVEL TRANSITION SOUND
    public static void playLevelTransition() {

        if (levelTransitionSound != null) {
            levelTransitionSound.stop();
            levelTransitionSound.play();
        }
    }

    // PLAYER FALL SOUND
    public static void playFall() {

        if (fallSound != null) {
            fallSound.stop();
            fallSound.play();
        }
    }

    // BOSS PROJECTILE SOUND
    public static void playBossShoot() {
        if (bossShootSound != null) {
            bossShootSound.play();
        }
    }

    // START GAME SOUND
    public static void playStartGame() {

        if (startGameSound != null) {
            startGameSound.stop();
            startGameSound.play();
        }
    }

    // NORMAL BUTTON CLICK
    public static void playButtonClick() {

        if (buttonClickSound != null) {
            buttonClickSound.play();
        }
    }

    // BUTTON HOVER / NAVIGATION
    public static void playButtonHover() {

        if (buttonHoverSound != null) {
            buttonHoverSound.play();
        }
    }

    // CLEANUP
    public static void dispose() {

        if (menuPlayer != null) {
            menuPlayer.stop();
            menuPlayer.dispose();
            menuPlayer = null;
        }

        if (level1Player != null) {
            level1Player.stop();
            level1Player.dispose();
            level1Player = null;
        }

        if (level2Player != null) {
            level2Player.stop();
            level2Player.dispose();
            level2Player = null;
        }

        if (level3Player != null) {
            level3Player.stop();
            level3Player.dispose();
            level3Player = null;
        }

        if (gameOverSound != null) {
            gameOverSound.stop();
            gameOverSound = null;
        }

        if (victorySound != null) {
            victorySound.stop();
            victorySound = null;
        }

        if (jumpSound != null) {
            jumpSound.stop();
            jumpSound = null;
        }

        if (levelTransitionSound != null) {
            levelTransitionSound.stop();
            levelTransitionSound = null;
        }

        if (fallSound != null) {
            fallSound.stop();
            fallSound = null;
        }

        if (bossShootSound != null) {
            bossShootSound.stop();
            bossShootSound = null;
        }

        if (startGameSound != null) {
            startGameSound.stop();
            startGameSound = null;
        }

        if (buttonClickSound != null) {
            buttonClickSound.stop();
            buttonClickSound = null;
        }

        if (buttonHoverSound != null) {
            buttonHoverSound.stop();
            buttonHoverSound = null;
        }
    }
}
