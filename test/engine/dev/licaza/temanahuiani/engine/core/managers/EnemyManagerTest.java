package dev.licaza.temanahuiani.engine.core.managers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

class EnemyManagerTest {

    private static final int TILE = 64, DYING_UPDATES = 2;

    private final EnemyManager manager = new TestEnemyManager();

    @Test
    void noEnemiesMeansAnEmptyMap() {
        assertFalse(manager.hasEnemiesOnMap());
    }

    @Test
    void aliveEnemyIsOnTheMap() {
        manager.getEnemies().add(enemy());

        assertTrue(manager.hasEnemiesOnMap());
    }

    @Test
    void killedEnemyStaysOnTheMapWhileItShowsTheBlow() {
        Enemy enemy = enemy();
        manager.getEnemies().add(enemy);
        enemy.hurt(100);

        assertTrue(manager.hasEnemiesOnMap());

        for (int i = 0; i < DYING_UPDATES; i++) {
            manager.update();
        }

        assertFalse(manager.hasEnemiesOnMap());
    }

    @Test
    void enemyAtTheEndLeavesTheMapAtOnce() {
        Enemy enemy = enemy();
        manager.getEnemies().add(enemy);

        enemy.kill();

        assertFalse(manager.hasEnemiesOnMap());
    }

    private static Enemy enemy() {
        return new Enemy(0, TILE, TILE, 0, 0, 100, 1, reward -> {});
    }

    // A straight road along the middle row of a 3×3 grid
    private static final class TestEnemyManager extends EnemyManager {
        TestEnemyManager() {
            super(
                    new Grid(TILE, 3, 3),
                    reward -> {},
                    () -> {},
                    () -> new int[][] {{0, 0, 0}, {1, 1, 1}, {0, 0, 0}},
                    new PathPoint(0, 1),
                    new PathPoint(2, 1));
        }

        @Override
        protected void addEnemy(int enemyType) {}

        @Override
        protected int getDyingUpdates() {
            return DYING_UPDATES;
        }

        @Override
        protected BufferedImage getEnemySprite(
                int enemyType, int direction, int tick, int updatesSinceHurt) {
            return null;
        }
    }
}
