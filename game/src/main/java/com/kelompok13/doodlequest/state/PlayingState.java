package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.core.Camera2D;
import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.platform.LevelConfig;
import com.kelompok13.doodlequest.platform.LevelGenerator;
import com.kelompok13.doodlequest.platform.Platform;
import com.kelompok13.doodlequest.platform.PlatformFactory;
import com.kelompok13.doodlequest.platform.PlatformType;
import com.kelompok13.doodlequest.player.CollisionSystem;
import com.kelompok13.doodlequest.player.Player;
import com.kelompok13.doodlequest.ui.Hud;
import com.kelompok13.doodlequest.ui.LevelTransitionScreen;
import com.kelompok13.doodlequest.ui.ParallaxBackground;
import com.kelompok13.doodlequest.audio.AudioManager;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public final class PlayingState extends GameState {

    private final GameManager game =
            GameManager.getInstance();

    private final Hud hud = new Hud();

    private final Camera2D camera = new Camera2D();

    private final LevelTransitionScreen transitionScreen =
            new LevelTransitionScreen();

    private final ParallaxBackground level1Background =
            new ParallaxBackground("level1_vertical");

    private final ParallaxBackground level2Background =
            new ParallaxBackground("level2");


    // PLATFORM SYSTEM
    private final LevelGenerator generator =
            new LevelGenerator();

    private final List<Platform> platforms =
            new ArrayList<>();


    // PLAYER SYSTEM
    private final Player player =
            new Player(580, 500);

    private final CollisionSystem collision =
            new CollisionSystem();


    // LEVEL DATA
    private LevelConfig levelConfig;

    private double lastPlatformY;

    private double heightThisLevel = 0;

    private double levelStartY = 500;

    private double highestWorldY = 500;

    private double previousLevelHeight = 0;

    private int scoredSteps = 0;


    // LEVEL TRANSITION
    private boolean transitioning = false;

    private boolean bossZone = false;

    private double transitionSeconds = 0;

    private double transitionElapsed = 0;

    private int nextLevel = 1;


    // CONSTRUCTOR
    public PlayingState(
            StateManager manager,
            boolean restart
    ) {

        super(manager);

        if (restart) {
            game.reset();
        }

        setupLevel();
    }


    // SETUP LEVEL
    private void setupLevel() {

        camera.reset();

        platforms.clear();

        levelConfig =
                LevelConfig.getConfig(game.getLevel());

        // Starting platform sesuai level yang sedang dimainkan.
        Platform startingPlatform =
                PlatformFactory.create(
                        PlatformType.NORMAL,
                        580,
                        580,
                        levelConfig.getLevelNumber()
                );

        platforms.add(startingPlatform);

        // Generate initial platforms
        List<Platform> initialPlatforms =
                generator.generate(
                        levelConfig,
                        480,
                        12
                );

        platforms.addAll(initialPlatforms);

        lastPlatformY =
                480 - (11 * levelConfig.getVerticalSpacing());

        // Reset player position
        player.spawnAt(580, 580);

        player.bounce();

        // Reset level progress
        levelStartY = player.getY();

        highestWorldY = levelStartY;

        heightThisLevel = 0;

        scoredSteps = 0;

        bossZone = false;
    }


    // ENTER STATE
    @Override
    public void onEnter() {

        AudioManager.stopMenuMusic();

        // PLAY LEVEL 1 MUSIC
        // Musik hanya dimainkan ketika memasuki Level 1.
        if (game.getLevel() == 1) {
            AudioManager.playLevel1Music();
        } else {
            AudioManager.stopLevel1Music();
        }

        game.addObserver(hud);

        hud.onGameUpdated(
                game.getLevel(),
                game.getLives(),
                game.getScore(),
                game.getMaxHeight()
        );
    }


    // EXIT STATE
    @Override
    public void onExit() {
        game.removeObserver(hud);
    }


    // UPDATE
    @Override
    public void update(double dt) {

        // LEVEL TRANSITION UPDATE
        if (transitioning) {

            transitionSeconds -= dt;

            transitionElapsed += dt;

            if (transitionSeconds <= 0) {

                transitioning = false;

                previousLevelHeight += heightThisLevel;

                game.setLevel(nextLevel);

                setupLevel();
            }

            return;
        }


        // PLAYER UPDATE
        player.update(dt);


        // PLATFORM UPDATE
        for (Platform platform : platforms) {

            platform.update(dt);
        }


        // COLLISION
        collision.checkPlatforms(
                player,
                platforms
        );


        // CAMERA
        camera.follow(player.getY());


        // HEIGHT CALCULATION
        highestWorldY = Math.min(
                highestWorldY,
                player.getY()
        );

        heightThisLevel = Math.max(
                0,
                levelStartY - highestWorldY
        );

        game.setMaxHeight(
                previousLevelHeight + heightThisLevel
        );


        // SCORE CALCULATION
        int currentSteps =
                (int) (heightThisLevel / 100);

        if (currentSteps > scoredSteps) {

            game.addScore(
                    (currentSteps - scoredSteps) * 10
            );

            scoredSteps = currentSteps;
        }


        // GENERATE PLATFORMS
        extendPlatforms();


        // REMOVE INACTIVE PLATFORMS
        platforms.removeIf(platform ->
                !platform.isActive()
                        || platform.getY() >
                        camera.getY()
                                + Constants.HEIGHT
                                + 300
        );


        // CHECK PLAYER FALL
        boolean fell = collision.checkFall(
                player,
                camera.getY() + Constants.HEIGHT
        );

        if (fell) {

            if (game.getLives() <= 0) {

                AudioManager.stopLevel1Music();

                manager.change(
                        new GameOverState(manager)
                );

                return;
            }

            respawnPlayer();

            return;
        }


        // CHECK GAME OVER
        if (game.getLives() <= 0) {

            AudioManager.stopLevel1Music();

            manager.change(
                    new GameOverState(manager)
            );

            return;
        }


        // LEVEL PROGRESSION
        if (game.getLevel() == 1
                && heightThisLevel >=
                levelConfig.getTargetHeight()) {

            startTransition(2);

        } else if (game.getLevel() == 2
                && heightThisLevel >=
                levelConfig.getTargetHeight()) {

            startTransition(3);

        } else if (game.getLevel() == 3
                && heightThisLevel >=
                levelConfig.getTargetHeight()) {

            bossZone = true;
        }
    }


    // EXTEND PLATFORMS
    private void extendPlatforms() {

        double upperLimit =
                camera.getY() - 300;

        while (lastPlatformY > upperLimit) {

            List<Platform> newPlatforms =
                    generator.generateNext(
                            levelConfig,
                            lastPlatformY,
                            8
                    );

            platforms.addAll(newPlatforms);

            lastPlatformY -=
                    8 * levelConfig.getVerticalSpacing();
        }
    }


    // RESPAWN PLAYER
    private void respawnPlayer() {

        double safeY =
                camera.getY() + Constants.HEIGHT - 100;

        // Membuat platform respawn sesuai level saat ini.
        platforms.add(
                PlatformFactory.create(
                        PlatformType.NORMAL,
                        580,
                        safeY,
                        levelConfig.getLevelNumber()
                )
        );

        player.spawnAt(580, safeY);

        player.makeInvulnerable(
                Player.INVULNERABLE_SECONDS
        );

        player.bounce();
    }


    // START LEVEL TRANSITION
    private void startTransition(int targetLevel) {

        if (transitioning) {
            return;
        }

        nextLevel = targetLevel;

        transitioning = true;

        transitionSeconds =
                Constants.LEVEL_INTRO_SECONDS;

        transitionElapsed = 0;

        player.stopMoving();

        // PLAY LEVEL TRANSITION SOUND
        AudioManager.playLevelTransition();

        // STOP LEVEL 1 MUSIC WHEN LEAVING LEVEL 1
        if (targetLevel != 1) {
            AudioManager.stopLevel1Music();
        }
    }


    // KEY PRESSED
    @Override
    public void onKeyPressed(KeyCode k) {

        if (k == KeyCode.P
                || k == KeyCode.ESCAPE) {

            manager.change(
                    new PausedState(manager, this)
            );

            return;
        }

        if (transitioning) {
            return;
        }

        if (k == KeyCode.A
                || k == KeyCode.LEFT) {

            player.setMovingLeft(true);
        }

        if (k == KeyCode.D
                || k == KeyCode.RIGHT) {

            player.setMovingRight(true);
        }

        // Test lives
        if (k == KeyCode.H) {

            game.loseLife();
        }

        // Test victory
        if (k == KeyCode.B && bossZone) {

            AudioManager.stopLevel1Music();

            manager.change(
                    new VictoryState(manager)
            );
        }
    }


    // KEY RELEASED
    @Override
    public void onKeyReleased(KeyCode k) {

        if (k == KeyCode.A
                || k == KeyCode.LEFT) {

            player.setMovingLeft(false);
        }

        if (k == KeyCode.D
                || k == KeyCode.RIGHT) {

            player.setMovingRight(false);
        }
    }


    // DRAW
    @Override
    public void draw(GraphicsContext gc) {

        int level = transitioning
                ? nextLevel
                : game.getLevel();


        // BACKGROUND COLOR
        Color bg = level == 1
                ? Color.web("#a0d9f2")
                : level == 2
                ? Color.web("#c7eaf9")
                : Color.web("#9fb0dd");

        gc.setFill(bg);

        gc.fillRect(
                0,
                0,
                Constants.WIDTH,
                Constants.HEIGHT
        );


        // BACKGROUND
        if (level == 1) {

            level1Background.draw(
                    gc,
                    camera.getY()
            );

        } else if (level == 2) {

            level2Background.draw(
                    gc,
                    camera.getY()
            );

        } else if (level == 3) {

            gc.setFill(
                    Color.web("#9fb0dd")
            );

            gc.fillRect(
                    0,
                    0,
                    Constants.WIDTH,
                    Constants.HEIGHT
            );
        }


        // WORLD OBJECTS
        gc.save();

        gc.translate(
                0,
                -camera.getY()
        );

        // Menggambar setiap platform menggunakan sprite masing-masing.
        for (Platform platform : platforms) {

            // Platform yang sudah hancur tidak perlu digambar.
            if (!platform.isActive()) {
                continue;
            }

            // Setiap jenis platform memiliki implementasi draw sendiri.
            platform.draw(gc);
        }

        // Draw player
        player.draw(gc);

        gc.restore();


        // HUD
        hud.draw(gc);

        // LEVEL TRANSITION SCREEN
        if (transitioning) {

            transitionScreen.draw(
                    gc,
                    nextLevel,
                    transitionElapsed
            );
        }
    }
}
