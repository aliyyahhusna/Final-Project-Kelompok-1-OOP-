package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.service.ApiScoreService;
import com.kelompok13.doodlequest.service.LeaderboardEntry;
import com.kelompok13.doodlequest.ui.LeaderboardScreen;

import javafx.application.Platform;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.List;
import java.util.concurrent.CompletionException;

public final class LeaderboardState extends GameState {

    private final LeaderboardScreen view =
            new LeaderboardScreen();

    private final ApiScoreService scoreService =
            new ApiScoreService();

    private List<LeaderboardEntry> entries = List.of();

    private boolean loading = false;

    private String errorMessage = "";

    private double animationTime = 0;

    public LeaderboardState(StateManager manager) {
        super(manager);
    }

    @Override
    public void onEnter() {
        loadLeaderboard();
    }

    private void loadLeaderboard() {

        if (loading) {
            return;
        }

        loading = true;
        errorMessage = "";

        scoreService.getLeaderboard()
                .whenComplete((result, error) ->
                        Platform.runLater(() -> {

                            if (manager.getCurrent() != this) {
                                return;
                            }

                            loading = false;

                            if (error != null) {

                                Throwable cause = error;

                                while (cause instanceof CompletionException
                                        && cause.getCause() != null) {
                                    cause = cause.getCause();
                                }

                                errorMessage = cause.getMessage() == null
                                        ? "Unknown error"
                                        : cause.getMessage();

                            } else {

                                entries = result;
                                errorMessage = "";
                            }
                        })
                );
    }

    @Override
    public void update(double dt) {
        animationTime += dt;
    }

    @Override
    public void draw(GraphicsContext gc) {

        view.draw(
                gc,
                entries,
                loading,
                errorMessage,
                animationTime
        );
    }

    @Override
    public void onKeyPressed(KeyCode key) {

        if (key == KeyCode.ESCAPE
                || key == KeyCode.BACK_SPACE) {

            manager.change(new MenuState(manager));
            return;
        }

        if (key == KeyCode.R && !loading) {
            loadLeaderboard();
        }
    }
}
