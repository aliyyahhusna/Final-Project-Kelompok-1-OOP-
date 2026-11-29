
package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.ui.GameOverScreen;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public final class GameOverState extends GameState {

    private final GameOverScreen view = new GameOverScreen();

    private double animationTime = 0;

    private int selectedButton = 1;

    public GameOverState(StateManager manager) {
        super(manager);
    }

    @Override
    public void update(double dt) {
        animationTime += dt;
    }

    @Override
    public void draw(GraphicsContext gc) {
        view.draw(
                gc,
                GameManager.getInstance().getScore(),
                selectedButton,
                animationTime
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
