
package com.kelompok13.doodlequest.core;

import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.state.MenuState;
import com.kelompok13.doodlequest.state.StateManager;
import com.kelompok13.doodlequest.ui.FontManager;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Main extends Application {

    private GameLoop loop;

    @Override
    public void start(Stage stage) {
        FontManager.initialize();

        // Initialize audio
        AudioManager.initialize();

        Canvas canvas = new Canvas(
                Constants.WINDOW_WIDTH,
                Constants.WINDOW_HEIGHT
        );

        StackPane root = new StackPane(canvas);

        canvas.widthProperty().bind(
                root.widthProperty()
        );

        canvas.heightProperty().bind(
                root.heightProperty()
        );

        Scene scene = new Scene(
                root,
                Constants.WINDOW_WIDTH,
                Constants.WINDOW_HEIGHT
        );

        StateManager states = new StateManager();

        // Start at Main Menu
        states.change(new MenuState(states));

        scene.addEventHandler(
                KeyEvent.KEY_PRESSED,
                e -> states.onKeyPressed(e.getCode())
        );

        scene.addEventHandler(
                KeyEvent.KEY_TYPED,
                e -> states.onKeyTyped(e.getCharacter())
        );

        scene.addEventHandler(
                KeyEvent.KEY_RELEASED,
                e -> states.onKeyReleased(e.getCode())
        );

        stage.setTitle(
                "Doodle Quest: Beyond the Sky - Desktop Landscape"
        );

        stage.setMinWidth(900);
        stage.setMinHeight(540);

        stage.setScene(scene);
        stage.show();

        loop = new GameLoop(canvas, states);
        loop.start();
    }

    @Override
    public void stop() {

        if (loop != null) {
            loop.stop();
        }

        AudioManager.dispose();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
