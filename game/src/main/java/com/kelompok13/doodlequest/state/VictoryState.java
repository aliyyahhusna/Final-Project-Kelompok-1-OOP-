package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.ui.VictoryScreen;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public final class VictoryState extends GameState {

    private final VictoryScreen view = new VictoryScreen();

    private final int finalScore;

    private double animationTime = 0;

    // 0 = HOME
    // 1 = PLAY AGAIN
    private int selectedButton = 1;

    public VictoryState(StateManager manager) {
        super(manager);

        finalScore = GameManager.getInstance().getScore();
    }

    @Override
    public void onEnter() {
        AudioManager.playVictory();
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
                animationTime
        );
    }

    @Override
    public void onKeyPressed(KeyCode key) {

        // NAVIGATION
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

        // CONFIRM
        if (key == KeyCode.ENTER) {

            AudioManager.playButtonClick();
            executeSelection();
            return;
        }

        // SHORTCUTS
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
