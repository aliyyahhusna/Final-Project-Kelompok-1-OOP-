package com.kelompok13.doodlequest.player;

import com.kelompok13.doodlequest.audio.AudioManager;
import com.kelompok13.doodlequest.core.GameManager;
import com.kelompok13.doodlequest.enemy.Boss;
import com.kelompok13.doodlequest.enemy.Enemy;
import com.kelompok13.doodlequest.enemy.Projectile;
import com.kelompok13.doodlequest.enemy.ProjectilePool;
import com.kelompok13.doodlequest.platform.Platform;
import com.kelompok13.doodlequest.audio.AudioManager;

import javafx.geometry.Rectangle2D;

import java.util.List;

/**
 * Satu-satunya tempat yang memutuskan hasil tabrakan dengan pemain:
 * mendarat, stomp, kena hit, dan jatuh keluar layar.
 *
 * Pengurangan nyawa hanya dilakukan di sini melalui GameManager.
 */
public class CollisionSystem {

    public static final int STOMP_SCORE = 50;

    private final GameManager game;

    public CollisionSystem() {
        this(GameManager.getInstance());
    }

    public CollisionSystem(GameManager game) {
        this.game = game;
    }


    /**
     * Memeriksa pendaratan pemain pada platform.
     */
    public void checkPlatforms(
            Player player,
            List<? extends Platform> platforms
    ) {

        if (platforms == null) {
            return;
        }

        Platform landed = null;

        for (Platform platform : platforms) {

            if (platform == null || !platform.isActive()) {
                continue;
            }

            if (isLandingOn(player, platform.getBounds())) {

                // Kalau dua platform bertumpuk,
                // ambil permukaan paling atas.
                if (landed == null ||
                        platform.getY() < landed.getY()) {

                    landed = platform;
                }
            }
        }

        if (landed != null) {

            player.landOn(landed.getY());

            landed.onLanded(player);

            // PLAY JUMP SOUND
            AudioManager.playJump();
        }
    }


    /**
     * Stomp dari atas = musuh kalah + bounce + skor.
     * Selain itu = pemain terkena hit.
     */
    public void checkEnemies(
            Player player,
            List<? extends Enemy> enemies
    ) {

        if (enemies == null) {
            return;
        }

        for (Enemy enemy : enemies) {

            if (enemy == null || !enemy.isActive()) {
                continue;
            }

            Rectangle2D bounds = enemy.getBounds();

            if (isLandingOn(player, bounds)) {

                enemy.defeat();

                player.landOn(bounds.getMinY());

                player.bounce();

                // PLAY JUMP SOUND
                AudioManager.playJump();

                game.addScore(STOMP_SCORE);

            } else if (player.getBounds().intersects(bounds)) {

                damage(player);
            }
        }
    }


    /**
     * Peluru yang mengenai pemain dikembalikan ke pool.
     */
    public void checkProjectiles(
            Player player,
            ProjectilePool pool
    ) {

        if (pool == null) {
            return;
        }

        for (Projectile projectile :
                pool.getActiveProjectiles()) {

            if (player.getBounds().intersects(
                    projectile.getBounds()
            )) {

                pool.release(projectile);

                damage(player);
            }
        }
    }


    /**
     * Boss hanya kalah melalui stomp di kepala.
     * Mengembalikan true jika boss baru saja dikalahkan.
     */
    public boolean checkBoss(
            Player player,
            Boss boss
    ) {

        if (boss == null || !boss.isActive()) {
            return false;
        }

        Rectangle2D playerBounds = player.getBounds();

        Rectangle2D head = boss.getHeadBounds();

        boolean overHead =
                playerBounds.getMaxX() > head.getMinX()
                        && playerBounds.getMinX() < head.getMaxX();

        boolean comingFromAbove =
                player.isFalling()
                        && player.getPreviousBottom() <= head.getMaxY();

        if (overHead && comingFromAbove) {

            if (playerBounds.intersects(head)) {

                boss.defeat();

                player.landOn(head.getMinY());

                player.bounce();

                // PLAY JUMP SOUND
                AudioManager.playJump();

                return true;
            }

            // Sedang turun ke arah kepala.
            // Jangan dihitung kena badan dulu.
            return false;
        }

        if (playerBounds.intersects(boss.getBounds())) {

            damage(player);
        }

        return false;
    }


    /**
     * Memeriksa apakah pemain jatuh melewati batas bawah layar.
     */
    public boolean checkFall(Player player, double cameraBottomWorldY) {

        if (player.getY() > cameraBottomWorldY) {

            // PLAY PLAYER FALL SOUND
            AudioManager.playFall();

            game.loseLife();

            player.makeInvulnerable(Player.INVULNERABLE_SECONDS);

            return true;
        }

        return false;
    }


    /**
     * Mengurangi nyawa jika pemain tidak sedang invulnerable.
     */
    private void damage(Player player) {

        if (player.takeHit()) {

            game.loseLife();
        }
    }


    /**
     * Memeriksa apakah pemain benar-benar mendarat
     * dari atas permukaan target.
     */
    private boolean isLandingOn(
            Player player,
            Rectangle2D target
    ) {

        if (!player.isFalling()) {
            return false;
        }

        Rectangle2D p = player.getBounds();

        boolean horizontalOverlap =
                p.getMaxX() > target.getMinX()
                        && p.getMinX() < target.getMaxX();

        boolean wasAbove =
                player.getPreviousBottom() <= target.getMinY();

        boolean nowAtOrBelowTop =
                player.getBottom() >= target.getMinY();

        return horizontalOverlap
                && wasAbove
                && nowAtOrBelowTop;
    }
}
