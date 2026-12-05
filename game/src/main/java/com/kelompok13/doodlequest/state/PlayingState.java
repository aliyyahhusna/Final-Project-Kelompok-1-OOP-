package com.kelompok13.doodlequest.state;
import javafx.geometry.Rectangle2D;

import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.common.Constants;
import com.kelompok13.doodlequest.core.Camera2D;
import com.kelompok13.doodlequest.core.GameManager;

import com.kelompok13.doodlequest.enemy.Boss;
import com.kelompok13.doodlequest.enemy.Enemy;
import com.kelompok13.doodlequest.enemy.EnemyFactory;
import com.kelompok13.doodlequest.enemy.EnemyType;
import com.kelompok13.doodlequest.enemy.StationaryEnemy;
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

    private final ParallaxBackground level3Background =
            new ParallaxBackground("level3");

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


    // DQ_ENEMY_BOSS_INNOVATION_V1
    private static final class StompPopup {
        double x, y, life = 0.70;
        StompPopup(double x, double y) { this.x = x; this.y = y; }
    }
    private final List<StompPopup> stompPopups = new ArrayList<>();
    // BOSS SYSTEM
    private Boss boss;

    private final ProjectilePool projectilePool =
            new ProjectilePool(10);

    private double bossShootTimer = 0;

    private boolean bossZone = false;
    private double bossJumpscareTimer = 0;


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
        stompPopups.clear();

        boss = null;

        bossZone = false;

        bossShootTimer = 0;
        bossJumpscareTimer = 0;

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


        // LEVEL 1: merah diam, oranye bergerak
        if (game.getLevel() == 1) {
            enemies.add(EnemyFactory.createEnemy(
                    EnemyType.STATIONARY, 320, 420
            ));

            enemies.add(EnemyFactory.createEnemy(
                    EnemyType.MOVING, 850, 390
            ));
        }

        // LEVEL 2 DAN 3: dua tipe enemy bergerak
        if (game.getLevel() == 2 || game.getLevel() == 3) {
            spawnPlatformEnemies(initialPlatforms);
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

        } else if (game.getLevel() == 2) {

            AudioManager.playLevel2Music();

        } else if (game.getLevel() == 3) {

            AudioManager.playLevel3Music();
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

                // PLAY MUSIC BASED ON LEVEL
                if (game.getLevel() == 2) {

                    AudioManager.playLevel2Music();

                } else if (game.getLevel() == 3) {

                    AudioManager.playLevel3Music();
                }
            }

            return;
        }


        if (bossJumpscareTimer > 0) {
            bossJumpscareTimer = Math.max(
                    0,
                    bossJumpscareTimer - dt
            );
        }


        // Perbarui efek stomp untuk 0.7 detik.
        for (StompPopup pop : stompPopups) {
            pop.life -= dt;
            pop.y -= 40 * dt;
        }
        stompPopups.removeIf(pop -> pop.life <= 0);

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

            // Boss baru bisa dikalahkan saat progres Level 3
            // mencapai target 2900 unit.
            double currentProgress = levelStartY
                    - Math.min(highestWorldY, player.getY());

            boss.setVulnerable(
                    currentProgress >= levelConfig.getTargetHeight()
            );

            boss.update(dt);

            // BOSS_PATROL_CHASE_V1
            // Beralih mengejar setelah kodok melewati kepala Boss.
            boolean playerPassedBoss =
                    player.getBottom() <
                    boss.getHeadBounds().getMinY();

            boss.updateMovement(
                    dt,
                    player.getX(),
                    player.getY(),
                    playerPassedBoss
            );

            bossShootTimer -= dt;
            // Kilatan sebagai telegraph sebelum serangan.
            boss.setAttackWarning(bossShootTimer > 0 && bossShootTimer <= 0.55);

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

        // Tambahkan +50 ketika enemy aktif berubah jadi defeated.
        // Tidak mengubah skor: CollisionSystem Zefran yang menghitungnya.
        for (Enemy enemy : enemies) {
            if (!enemy.isActive()) {
                // Pop-up dibuat hanya pada frame enemy kalah; enemy akan
                // dibersihkan oleh cleanup di bawah pada frame yang sama.
                stompPopups.add(new StompPopup(
                        enemy.getX() + enemy.getWidth() / 2,
                        enemy.getY() - 8
                ));
            }
        }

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
            if (bossDefeated && !boss.isActive()) {

                AudioManager.stopLevel1Music();
                AudioManager.stopLevel3Music();

                manager.change(
                        new VictoryState(
                                manager,
                                camera.getY(),
                                heightThisLevel
                        )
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


        // ENEMY CLEANUP LEVEL 2 DAN 3
        if (game.getLevel() == 2 || game.getLevel() == 3) {
            enemies.removeIf(enemy ->
                    !enemy.isActive()
                    || enemy.getY() >
                    camera.getY() + Constants.HEIGHT + 200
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


        // BOSS_MIDLEVEL_JUMPSCARE
        // Muncul sekali setelah mencapai 50% Level 3.
        if (game.getLevel() == 3
                && !bossZone
                && heightThisLevel >= levelConfig.getTargetHeight() * 0.50) {

            bossZone = true;

            // Boss muncul mendadak di atas Player,
            // bukan menimpa posisi Player.
            double bossX =
                    (Constants.WIDTH - Constants.BOSS_WIDTH) / 2.0;

            double bossY = player.getY() - 270;

            boss = new Boss(bossX, bossY);

            bossShootTimer = 1.5;
            bossJumpscareTimer = 1.4;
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

        EnemyType type = spawnedEnemyCount % 2 == 0
                ? EnemyType.STATIONARY
                : EnemyType.MOVING;

        // Posisi bervariasi, bukan selalu di kiri.
        double[] positions = {
                230, 850, 690, 380, 1020, 520, 900, 300
        };

        double x = positions[
                spawnedEnemyCount % positions.length
        ];

        enemies.add(
                EnemyFactory.createEnemy(type, x, nextEnemyY)
        );

        nextEnemyY -= 320;
        spawnedEnemyCount++;
    }


    // ENEMY_FREE_ROAM_V1
    // Enemy menggunakan ketinggian platform sebagai acuan
    // pembagian area, bukan sebagai jalur geraknya.
    private void spawnPlatformEnemies(
            List<Platform> generatedPlatforms
    ) {

        int spacing = game.getLevel() == 3 ? 3 : 2;

        for (int i = 2; i < generatedPlatforms.size(); i += spacing) {

            Platform reference = generatedPlatforms.get(i);

            // Lokasi horizontal menyebar di seluruh arena.
            double enemyX = 180
                    + (spawnedEnemyCount * 257) % 850;

            // Enemy muncul di udara, bukan di atas platform.
            double enemyY = reference.getY()
                    - 100
                    - (spawnedEnemyCount % 3) * 35;

            boolean spawnRed = spawnedEnemyCount % 2 == 0;

            if (spawnRed) {
                // Merah terbang di Level 2 dan 3.
                enemies.add(
                        new StationaryEnemy(
                                enemyX,
                                enemyY,
                                true
                        )
                );
            } else {
                // Oranye terbang bebas.
                enemies.add(
                        EnemyFactory.createEnemy(
                                EnemyType.MOVING,
                                enemyX,
                                enemyY
                        )
                );
            }

            spawnedEnemyCount++;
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


            // Spawn Enemy pada platform baru.
            if (game.getLevel() == 2 || game.getLevel() == 3) {
                spawnPlatformEnemies(newPlatforms);
            }

            lastPlatformY -=
                    8 * levelConfig.getVerticalSpacing();
        }
    }


    // RESPAWN PLAYER
    // DQ_SAFE_RESPAWN_V2
    // Respawn di pijakan nyata yang ada; bukan memaksa x=580 tiap terkena hit.
    private void respawnPlayer() {
        double cameraTop = camera.getY();
        double preferredY = cameraTop + Constants.HEIGHT * 0.55;
        double oldCenterX = player.getCenterX();

        Platform best = null;
        double bestScore = Double.MAX_VALUE;

        for (Platform platform : platforms) {
            if (!platform.isActive()) continue;

            // NormalPlatform lebih aman untuk respawn daripada moving/breakable.
            if (!(platform instanceof com.kelompok13.doodlequest.platform.NormalPlatform)) {
                continue;
            }

            double py = platform.getY();
            if (py < cameraTop + 145 || py > cameraTop + Constants.HEIGHT - 110) {
                continue;
            }

            double px = platform.getX() + platform.getWidth() / 2;
            boolean nearEnemy = false;
            for (Enemy enemy : enemies) {
                if (enemy.isActive()
                        && Math.abs(enemy.getX() + enemy.getWidth() / 2 - px) < 95
                        && Math.abs(enemy.getY() - py) < 105) {
                    nearEnemy = true;
                    break;
                }
            }
            if (nearEnemy) continue;

            double score = Math.abs(py - preferredY)
                    + 0.30 * Math.abs(px - oldCenterX);
            if (score < bestScore) {
                bestScore = score;
                best = platform;
            }
        }

        double spawnX;
        double surfaceY;
        if (best != null) {
            spawnX = best.getX() + (best.getWidth() - player.getWidth()) / 2.0;
            surfaceY = best.getY();
        } else {
            // Cadangan jika semua platform di layar tak aman/tak tersedia.
            // Pijakan dibuat dekat posisi terakhir kodok, bukan dipaksa di tengah.
            spawnX = Math.max(20,
                    Math.min(Constants.WIDTH - player.getWidth() - 20,
                            oldCenterX - player.getWidth() / 2.0));
            surfaceY = cameraTop + Constants.HEIGHT * 0.55;
            double platformX = Math.max(0,
                    Math.min(Constants.WIDTH - Constants.PLATFORM_WIDTH,
                            spawnX - (Constants.PLATFORM_WIDTH - player.getWidth()) / 2.0));
            platforms.add(PlatformFactory.create(
                    PlatformType.NORMAL,
                    platformX,
                    surfaceY,
                    levelConfig.getLevelNumber()
            ));
        }

        player.spawnAt(spawnX, surfaceY);
        player.makeInvulnerable(2.5);
        player.bounce();
    }


    // GAME OVER
    private void changeToGameOver() {

        AudioManager.stopLevel1Music();
        AudioManager.stopLevel3Music();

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

            level3Background.draw(
                    gc,
                    camera.getY(),
                    heightThisLevel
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


        // EFEK STOMP +50 (world coordinates)
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFont(javafx.scene.text.Font.font("Arial", 24));
        for (StompPopup pop : stompPopups) {
            gc.setFill(Color.rgb(255, 239, 102, Math.max(0, pop.life / 0.70)));
            gc.fillText("+50", pop.x, pop.y);
        }
        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);

        // DRAW PLAYER
        player.draw(gc);



        gc.restore();


        // HUD
        hud.draw(gc);

        // Status Boss: memperjelas phase saat bertarung.
        if (game.getLevel() == 3 && boss != null && boss.isActive()) {
            boolean chase = boss.isChasing();
            double pressure = boss.getPressure();
            gc.save();
            gc.setFill(Color.rgb(37, 20, 60, 0.78));
            gc.fillRoundRect(434, 99, 412, 42, 16, 16);
            gc.setFill(pressure > 0.70
                    ? Color.web("#ff8a89") : Color.web("#f5d7ff"));
            gc.setFont(javafx.scene.text.Font.font("Arial", 18));
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText(chase
                    ? (pressure > 0.7 ? "SKY GUARDIAN - DANGER!" : "SKY GUARDIAN - CHASING")
                    : "SKY GUARDIAN - PATROL", 640, 126);
            gc.restore();
        }

        // Efek jumpscare ketika Boss pertama muncul.
        if (bossJumpscareTimer > 0) {
            double progress = bossJumpscareTimer / 1.4;

            gc.save();

            gc.setFill(Color.rgb(
                    89, 25, 145,
                    Math.min(0.45, progress * 0.45)
            ));

            gc.fillRect(
                    0, 0,
                    Constants.WIDTH,
                    Constants.HEIGHT
            );

            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);

            gc.setFill(Color.web("#fff1b8"));
            gc.setStroke(Color.web("#2c103d"));
            gc.setLineWidth(5);

            gc.setFont(javafx.scene.text.Font.font(
                    "Arial",
                    javafx.scene.text.FontWeight.EXTRA_BOLD,
                    64
            ));

            gc.strokeText("SKY GUARDIAN!", 640, 275);
            gc.fillText("SKY GUARDIAN!", 640, 275);

            gc.setFont(javafx.scene.text.Font.font(
                    "Arial", 27
            ));

            gc.fillText(
                    "THE BOSS HAS AWAKENED",
                    640, 320
            );

            gc.restore();
        }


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
