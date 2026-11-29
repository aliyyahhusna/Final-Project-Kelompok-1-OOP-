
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

    private int selectedButton = 1;

    private String saveStatus = "";

    private boolean saving = false;

    public GameOverState(StateManager manager) {
        super(manager);

        finalScore = GameManager.getInstance().getScore();
    }

    @Override
    public void onEnter() {

        AudioManager.stopMenuMusic();
        AudioManager.playGameOver();

        saveScore();
    }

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

    @Override
    public void update(double dt) {
        animationTime += dt;
    }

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

    @Override
    public void onKeyPressed(KeyCode k) {

        if (k == KeyCode.LEFT || k == KeyCode.A) {
            selectedButton = 0;
        }

        if (k == KeyCode.RIGHT || k == KeyCode.D) {
            selectedButton = 1;
        }

        if (k == KeyCode.ENTER) {
            executeSelection();
        }

        if (k == KeyCode.R) {
            restartGame();
        }

        if (k == KeyCode.M || k == KeyCode.ESCAPE) {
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

    private void restartGame() {
        manager.change(new PlayingState(manager, true));
    }

    private void goToMenu() {
        manager.change(new MenuState(manager));
    }
}
