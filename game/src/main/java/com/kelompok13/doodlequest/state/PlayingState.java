
package com.kelompok13.doodlequest.state;

import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.core.Camera2D;
import com.kelompok13.doodlequest.core.GameManager;

import com.kelompok13.doodlequest.enemy.Boss;
import com.kelompok13.doodlequest.enemy.Enemy;
import com.kelompok13.doodlequest.enemy.EnemyFactory;
import com.kelompok13.doodlequest.enemy.EnemyType;
import com.kelompok13.doodlequest.enemy.Projectile;
import com.kelompok13.doodlequest.enemy.ProjectilePool;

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

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public final class PlayingState extends GameState {

    // GAME SYSTEM
    private final GameManager game =
            GameManager.getInstance();

    private final Hud hud = new Hud();

    private final Camera2D camera = new Camera2D();

    private final LevelTransitionScreen transitionScreen =
            new LevelTransitionScreen();


    // BACKGROUND SYSTEM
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


    // ENEMY SYSTEM
    private final List<Enemy> enemies =
            new ArrayList<>();

    private double nextEnemyY;

    private int spawnedEnemyCount;


    // BOSS SYSTEM
    private Boss boss;

    private final ProjectilePool projectilePool =
            new ProjectilePool(10);

    private double bossShootTimer = 0;

    private boolean bossZone = false;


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

        enemies.clear();

        boss = null;

        bossZone = false;

        bossShootTimer = 0;

        // Mengembalikan semua projectile ke pool.
        for (Projectile projectile :
                projectilePool.getActiveProjectiles()) {

            projectilePool.release(projectile);
        }

        nextEnemyY = 100;

        spawnedEnemyCount = 0;


        // LEVEL CONFIG
        levelConfig =
                LevelConfig.getConfig(game.getLevel());


        // STARTING PLATFORM
        Platform startingPlatform =
                PlatformFactory.create(
                        PlatformType.NORMAL,
                        580,
                        580,
                        levelConfig.getLevelNumber()
                );

        platforms.add(startingPlatform);


        // INITIAL PLATFORMS
        List<Platform> initialPlatforms =
                generator.generate(
                        levelConfig,
                        480,
                        12
                );

        platforms.addAll(initialPlatforms);


        // ENEMY LEVEL 1
        if (game.getLevel() == 1) {

            enemies.add(
                    EnemyFactory.createEnemy(
                            EnemyType.STATIONARY,
                            280,
                            420
                    )
            );

            enemies.add(
                    EnemyFactory.createEnemy(
                            EnemyType.MOVING,
                            850,
                            390
                    )
            );
        }


        // ENEMY LEVEL 2
        if (game.getLevel() == 2) {

            for (int i = 2;
                 i < initialPlatforms.size();
                 i += 3) {

                Platform platform =
                        initialPlatforms.get(i);

                double enemyX =
                        platform.getX()
                                + (platform.getWidth() - 64) / 2;

                double enemyY =
                        platform.getY() - 64 - 10;

                enemies.add(
                        EnemyFactory.createEnemy(
                                EnemyType.MOVING,
                                enemyX,
                                enemyY
                        )
                );
            }
        }


        // LAST PLATFORM POSITION
        lastPlatformY =
                480 - (11 * levelConfig.getVerticalSpacing());


        // RESET PLAYER POSITION
        player.spawnAt(580, 580);

        player.bounce();


        // RESET LEVEL PROGRESS
        levelStartY = player.getY();

        highestWorldY = levelStartY;

        heightThisLevel = 0;

        scoredSteps = 0;
    }


    // ENTER STATE
    @Override
    public void onEnter() {

        AudioManager.stopMenuMusic();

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

        // LEVEL TRANSITION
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


        // ENEMY UPDATE
        for (Enemy enemy : enemies) {

            enemy.update(dt);
        }


        // PROJECTILE UPDATE
        projectilePool.update(dt);


        // BOSS UPDATE
        if (game.getLevel() == 3
                && boss != null
                && boss.isActive()) {

            boss.update(dt);

            bossShootTimer -= dt;

            if (bossShootTimer <= 0) {

                shootBossProjectile();

                bossShootTimer = 1.5;
            }
        }


        // REMOVE PROJECTILES OUTSIDE SCREEN
        for (Projectile projectile :
                projectilePool.getActiveProjectiles()) {

            boolean outsideHorizontal =
                    projectile.getX() < -20
                            || projectile.getX()
                            > Constants.WIDTH + 20;

            boolean outsideVertical =
                    projectile.getY()
                            < camera.getY() - 100
                            || projectile.getY()
                            > camera.getY()
                            + Constants.HEIGHT + 100;

            if (outsideHorizontal || outsideVertical) {

                projectilePool.release(projectile);
            }
        }


        // PLATFORM COLLISION
        collision.checkPlatforms(
                player,
                platforms
        );


        // ENEMY COLLISION - ATURAN ZEFRAN
        int livesBeforeEnemy = game.getLives();

        collision.checkEnemies(
                player,
                enemies
        );

        // Stomp tidak menyebabkan kehilangan nyawa,
        // sehingga Player tetap melanjutkan gameplay.
        if (game.getLives() < livesBeforeEnemy) {

            if (game.getLives() <= 0) {

                changeToGameOver();

                return;
            }

            respawnPlayer();

            return;
        }


        // BOSS COLLISION - LEVEL 3
        if (game.getLevel() == 3
                && boss != null
                && boss.isActive()) {

            int livesBeforeBoss = game.getLives();

            boolean bossDefeated =
                    collision.checkBoss(
                            player,
                            boss
                    );

            // Stomp kepala Boss menuju Victory.
            if (bossDefeated) {

                AudioManager.stopLevel1Music();

                manager.change(
                        new VictoryState(manager)
                );

                return;
            }

            // Body collision Boss.
            if (game.getLives() < livesBeforeBoss) {

                if (game.getLives() <= 0) {

                    changeToGameOver();

                    return;
                }

                respawnPlayer();

                return;
            }
        }


        // PROJECTILE COLLISION - LEVEL 3
        if (game.getLevel() == 3
                && boss != null
                && boss.isActive()) {

            int livesBeforeProjectile =
                    game.getLives();

            collision.checkProjectiles(
                    player,
                    projectilePool
            );

            if (game.getLives() < livesBeforeProjectile) {

                if (game.getLives() <= 0) {

                    changeToGameOver();

                    return;
                }

                respawnPlayer();

                return;
            }
        }


        // CAMERA
        camera.follow(player.getY());


        // ENEMY CLEANUP LEVEL 1
        if (game.getLevel() == 1) {

            int defeatedCount = 0;

            for (Enemy enemy : enemies) {

                if (!enemy.isActive()) {
                    defeatedCount++;
                }
            }

            enemies.removeIf(enemy ->
                    !enemy.isActive()
                            || enemy.getY()
                            > camera.getY()
                            + Constants.HEIGHT + 200
            );

            // Mengganti Enemy yang dikalahkan.
            for (int i = 0; i < defeatedCount; i++) {

                spawnNextEnemy();
            }

            // Memunculkan Enemy baru ketika kamera naik.
            while (nextEnemyY > camera.getY() - 350) {

                spawnNextEnemy();
            }
        }


        // ENEMY CLEANUP LEVEL 2
        if (game.getLevel() == 2) {

            enemies.removeIf(enemy ->
                    !enemy.isActive()
                            || enemy.getY()
                            > camera.getY()
                            + Constants.HEIGHT + 200
            );
        }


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
                        || platform.getY()
                        > camera.getY()
                        + Constants.HEIGHT + 300
        );


        // CHECK PLAYER FALL
        boolean fell = collision.checkFall(
                player,
                camera.getY() + Constants.HEIGHT
        );

        if (fell) {

            if (game.getLives() <= 0) {

                changeToGameOver();

                return;
            }

            respawnPlayer();

            return;
        }


        // CHECK GAME OVER
        if (game.getLives() <= 0) {

            changeToGameOver();

            return;
        }


        // LEVEL PROGRESSION
        if (game.getLevel() == 1
                && heightThisLevel
                >= levelConfig.getTargetHeight()) {

            startTransition(2);

        } else if (game.getLevel() == 2
                && heightThisLevel
                >= levelConfig.getTargetHeight()) {

            startTransition(3);

        } else if (game.getLevel() == 3
                && heightThisLevel
                >= levelConfig.getTargetHeight()) {

            // Boss hanya muncul satu kali.
            if (!bossZone) {

                bossZone = true;

                double bossX =
                        (Constants.WIDTH - 225) / 2.0;

                double bossY =
                        player.getY() - 500;

                boss = new Boss(
                        bossX,
                        bossY
                );

                bossShootTimer = 1.5;
            }
        }
    }


    // BOSS PROJECTILE ATTACK
    private void shootBossProjectile() {

        if (boss == null || !boss.isActive()) {

            return;
        }

        double startX =
                boss.getX() + boss.getWidth() / 2;

        double startY =
                boss.getY() + boss.getHeight();

        double targetX =
                player.getX() + player.getWidth() / 2;

        double targetY =
                player.getY() + player.getHeight() / 2;

        double dx = targetX - startX;

        double dy = targetY - startY;

        double distance =
                Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) {

            return;
        }

        double speed = 220;

        double velocityX =
                dx / distance * speed;

        double velocityY =
                dy / distance * speed;

        projectilePool.obtain(
                startX,
                startY,
                velocityX,
                velocityY
        );
    }


    // SPAWN ENEMY LEVEL 1
    private void spawnNextEnemy() {

        if (game.getLevel() != 1) {

            return;
        }

        // Stationary dan Moving muncul bergantian.
        EnemyType type =
                spawnedEnemyCount % 2 == 0
                        ? EnemyType.STATIONARY
                        : EnemyType.MOVING;

        double x =
                spawnedEnemyCount % 2 == 0
                        ? 280
                        : 850;

        enemies.add(
                EnemyFactory.createEnemy(
                        type,
                        x,
                        nextEnemyY
                )
        );

        // Jarak vertikal antar Enemy.
        nextEnemyY -= 320;

        spawnedEnemyCount++;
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


            // MOVING ENEMY LEVEL 2
            if (game.getLevel() == 2) {

                for (int i = 2;
                     i < newPlatforms.size();
                     i += 3) {

                    Platform platform =
                            newPlatforms.get(i);

                    double enemyX =
                            platform.getX()
                                    + (platform.getWidth() - 64) / 2;

                    double enemyY =
                            platform.getY() - 64 - 10;

                    enemies.add(
                            EnemyFactory.createEnemy(
                                    EnemyType.MOVING,
                                    enemyX,
                                    enemyY
                            )
                    );
                }
            }


            lastPlatformY -=
                    8 * levelConfig.getVerticalSpacing();
        }
    }


    // RESPAWN PLAYER
    private void respawnPlayer() {

        double safeY =
                camera.getY()
                        + Constants.HEIGHT - 100;

        // Menggunakan PlatformFactory terbaru dari main.
        platforms.add(
                PlatformFactory.create(
                        PlatformType.NORMAL,
                        580,
                        safeY,
                        levelConfig.getLevelNumber()
                )
        );

        player.spawnAt(
                580,
                safeY
        );

        player.makeInvulnerable(
                Player.INVULNERABLE_SECONDS
        );

        player.bounce();
    }


    // GAME OVER
    private void changeToGameOver() {

        AudioManager.stopLevel1Music();

        manager.change(
                new GameOverState(manager)
        );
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

        AudioManager.playLevelTransition();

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

        // Tombol pengujian nyawa yang ada di main.
        if (k == KeyCode.H) {

            game.loseLife();
        }

        // Tombol debug Victory B tidak digunakan.
        // Victory diperoleh melalui stomp kepala Boss.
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

        int level =
                transitioning
                        ? nextLevel
                        : game.getLevel();


        // BACKGROUND COLOR
        Color bg =
                level == 1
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


        // DRAW PLATFORMS
        for (Platform platform : platforms) {

            if (!platform.isActive()) {

                continue;
            }

            // Gunakan sprite platform terbaru.
            platform.draw(gc);
        }


        // DRAW ENEMIES
        for (Enemy enemy : enemies) {

            if (enemy.isActive()) {

                enemy.draw(gc);
            }
        }


        // DRAW BOSS
        if (boss != null && boss.isActive()) {

            boss.draw(gc);
        }


        // DRAW PROJECTILES
        for (Projectile projectile :
                projectilePool.getActiveProjectiles()) {

            projectile.draw(gc);
        }


        // DRAW PLAYER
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
