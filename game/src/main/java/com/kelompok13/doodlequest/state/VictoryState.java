package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.ui.VictoryScreen;
import com.kelompok13.doodlequest.ui.ParallaxBackground;
import com.kelompok13.doodlequest.service.ApiScoreService;
import com.kelompok13.doodlequest.service.AuthSession;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public final class VictoryState extends GameState {

    private final VictoryScreen view = new VictoryScreen();

    // Background Level 3
    private final ParallaxBackground background =
            new ParallaxBackground("level3");

    // Posisi kamera dan ketinggian saat Boss dikalahkan
    private final double cameraY;
    private final double heightThisLevel;

    private final int finalScore;

    private double animationTime = 0;

    // 0 = HOME
    // 1 = PLAY AGAIN
    private int selectedButton = 1;

    private final ApiScoreService scoreService =
            new ApiScoreService();

    private boolean scoreSubmitted = false;

    public VictoryState(
            StateManager manager,
            double cameraY,
            double heightThisLevel
    ) {
        super(manager);

        this.cameraY = cameraY;
        this.heightThisLevel = heightThisLevel;

        finalScore = GameManager.getInstance().getScore();
    }

    @Override
    public void onEnter() {

        AudioManager.stopMenuMusic();
        AudioManager.stopLevel1Music();
        AudioManager.stopLevel2Music();
        AudioManager.stopLevel3Music();

        AudioManager.playVictory();

        submitFinalScore();
    }

    @Override
    public void update(double dt) {
        animationTime += dt;
    }

    @Override
    public void draw(GraphicsContext gc) {

        gc.save();

        // DRAW LEVEL 3 BACKGROUND
        background.draw(
                gc,
                cameraY,
                heightThisLevel
        );

        // DRAW VICTORY SCREEN
        view.draw(
                gc,
                finalScore,
                selectedButton,
                animationTime
        );

        gc.restore();
    }

    @Override
    public void onKeyPressed(KeyCode key) {

        if (key == KeyCode.LEFT || key == KeyCode.A) {

            if (selectedButton != 0) {
                selectedButton = 0;
                AudioManager.playButtonHover();
            }

            return;
        }

        if (key == KeyCode.RIGHT || key == KeyCode.D) {

            if (selectedButton != 1) {
                selectedButton = 1;
                AudioManager.playButtonHover();
            }

            return;
        }

        if (key == KeyCode.ENTER) {

            AudioManager.playButtonClick();
            executeSelection();

            return;
        }

        if (key == KeyCode.R) {

            AudioManager.playButtonClick();
            restartGame();

            return;
        }

        if (key == KeyCode.M || key == KeyCode.ESCAPE) {

            AudioManager.playButtonClick();
            goToMenu();
        }
    }

    private void executeSelection() {

        if (selectedButton == 0) {
            goToMenu();
        } else {
            restartGame();
        }
    }

    private void submitFinalScore() {

        if (scoreSubmitted) {
            return;
        }

        scoreSubmitted = true;

        if (!AuthSession.isLoggedIn()) {
            System.out.println(
                    "Score tidak disimpan: pemain belum login."
            );
            return;
        }

        // Kirim skor ke backend
        scoreService.saveScore(
                finalScore,
                AuthSession.getToken()
        ).thenAccept(message -> {

            System.out.println(message);

        }).exceptionally(error -> {

            System.err.println(
                    "Gagal menyimpan score: "
                            + error.getMessage()
            );

            return null;
        });
    }

    private void restartGame() {

        AudioManager.stopMenuMusic();

        manager.change(
                new PlayingState(manager, true)
        );
    }

    private void goToMenu() {

        AudioManager.stopMenuMusic();

        manager.change(
                new MenuState(manager)
        );
    }
}
