package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.service.ApiScoreService;
import com.kelompok13.doodlequest.service.AuthSession;
import com.kelompok13.doodlequest.ui.GameOverScreen;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.concurrent.CompletionException;

public final class GameOverState extends GameState {

    private final GameOverScreen view =
            new GameOverScreen();

    private final ApiScoreService scoreService =
            new ApiScoreService();

    private final int finalScore;

    private double animationTime = 0;

    // 0 = HOME
    // 1 = PLAY AGAIN
    private int selectedButton = 1;

    private String saveStatus = "";

    private boolean saving = false;

    public GameOverState(StateManager manager) {
        super(manager);

        finalScore = GameManager.getInstance().getScore();
    }

    // ENTER STATE
    @Override
    public void onEnter() {

        AudioManager.stopMenuMusic();
        AudioManager.stopLevel1Music();
        AudioManager.stopLevel2Music();
        AudioManager.stopLevel3Music();

        AudioManager.playGameOver();

        saveScore();
    }

    // SAVE SCORE
    private void saveScore() {

        if (!AuthSession.isLoggedIn()) {
            saveStatus = "Login to save your score!";
            return;
        }

        if (saving) return;

        saving = true;
        saveStatus = "Saving score...";

        String token = AuthSession.getToken();

        scoreService.saveScore(finalScore, token)
                .whenComplete((result, error) ->
                        Platform.runLater(() -> {

                            saving = false;

                            if (error != null) {
                                saveStatus = getErrorMessage(error);
                            } else {
                                saveStatus = result;
                            }
                        })
                );
    }

    private String getErrorMessage(Throwable error) {

        Throwable cause = error;

        while (cause instanceof CompletionException
                && cause.getCause() != null) {

            cause = cause.getCause();
        }

        return "Score save failed: " + cause.getMessage();
    }

    // UPDATE
    @Override
    public void update(double dt) {
        animationTime += dt;
    }

    // DRAW
    @Override
    public void draw(GraphicsContext gc) {

        view.draw(
                gc,
                finalScore,
                selectedButton,
                animationTime,
                saveStatus
        );
    }

    // KEYBOARD INPUT
    @Override
    public void onKeyPressed(KeyCode k) {

        // LEFT / A
        if (k == KeyCode.LEFT || k == KeyCode.A) {

            if (selectedButton != 0) {

                selectedButton = 0;

                AudioManager.playButtonHover();
            }

            return;
        }

        // RIGHT / D
        if (k == KeyCode.RIGHT || k == KeyCode.D) {

            if (selectedButton != 1) {

                selectedButton = 1;

                AudioManager.playButtonHover();
            }

            return;
        }

        // ENTER
        if (k == KeyCode.ENTER) {

            AudioManager.playButtonClick();

            executeSelection();
            return;
        }

        // RESTART SHORTCUT
        if (k == KeyCode.R) {

            AudioManager.playButtonClick();

            restartGame();
            return;
        }

        // MAIN MENU SHORTCUT
        if (k == KeyCode.M || k == KeyCode.ESCAPE) {

            AudioManager.playButtonClick();

            goToMenu();
        }
    }

    // EXECUTE SELECTION
    private void executeSelection() {

        if (selectedButton == 0) {
            goToMenu();
        } else {
            restartGame();
        }
    }

    // RESTART
    private void restartGame() {

        AudioManager.stopMenuMusic();

        manager.change(
                new PlayingState(manager, true)
        );
    }

    // MAIN MENU
    private void goToMenu() {

        AudioManager.stopLevel1Music();

        manager.change(
                new MenuState(manager)
        );
    }
}
