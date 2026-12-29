package dev.licaza.temanahuiani.engine.core.managers;

import static dev.licaza.temanahuiani.engine.commons.misc.Constants.Directions.DOWN;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.actors.Tower;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class TowerManagerTest {

    private static final int TILE = 64, RANGE = 3 * TILE;
    private static final float DELTA = 0.001f;

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Enemy> shot = new ArrayList<>();

    @Test
    void turretTurnsTowardsAnEnemyInRange() {
        TowerManager manager = manager(1);
        Tower tower = placeTower(manager);
        enemies.add(enemy(3 * TILE, TILE));

        manager.update();

        assertEquals(90, tower.getRotation(), DELTA);
    }

    @Test
    void turretFollowsItsTargetWhileReloading() {
        TowerManager manager = manager(2);
        Tower tower = placeTower(manager);
        Enemy enemy = enemy(3 * TILE, TILE);
        enemies.add(enemy);
        manager.update();
        manager.update(); // Fires

        enemy.move(2 * TILE, DOWN);
        manager.update(); // Reloading

        assertEquals(List.of(enemy), shot);
        assertEquals(135, tower.getRotation(), DELTA);
    }

    @Test
    void turretKeepsItsAngleWithNoEnemyInRange() {
        TowerManager manager = manager(1);
        Tower tower = placeTower(manager);
        enemies.add(enemy(0, TILE));
        manager.update();

        enemies.set(0, enemy(10 * TILE, 10 * TILE));
        manager.update();

        assertEquals(270, tower.getRotation(), DELTA);
    }

    @Test
    void towerAimsAndShootsAtTheFirstEnemyInRange() {
        TowerManager manager = manager(1);
        Tower tower = placeTower(manager);
        Enemy outOfRange = enemy(10 * TILE, TILE);
        Enemy below = enemy(TILE, 2 * TILE);
        Enemy right = enemy(2 * TILE, TILE);
        enemies.addAll(List.of(outOfRange, below, right));

        manager.update();

        assertEquals(List.of(below), shot);
        assertEquals(180, tower.getRotation(), DELTA);
    }

    private TowerManager manager(int cooldown) {
        return new TestTowerManager(enemies, shot, cooldown);
    }

    private static Tower placeTower(TowerManager manager) {
        manager.addTower(new Tower(0, 0, 0, 0), TILE, TILE);
        return manager.getTowerAt(TILE, TILE);
    }

    private static Enemy enemy(int x, int y) {
        return new Enemy(x, y, TILE, 0, 0, 100, 1, reward -> {});
    }

    private static final class TestTowerManager extends TowerManager {
        private final int cooldown;

        TestTowerManager(List<Enemy> enemies, List<Enemy> shot, int cooldown) {
            super(() -> enemies, (tower, enemy) -> shot.add(enemy));
            this.cooldown = cooldown;
        }

        @Override
        protected void loadTowerImages() {}

        @Override
        protected Tower createTower(int towerType, int x, int y, int id) {
            return new Tower(x, y, id, towerType, 10, RANGE, cooldown);
        }
    }
}
