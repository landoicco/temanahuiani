package dev.licaza.temanahuiani.engine.core.managers;

import static dev.licaza.temanahuiani.engine.tools.math.Functions.Pythagoras.*;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.actors.Tower;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public abstract class TowerManager {

    private int towerCount = 0;
    private ArrayList<Tower> towers = new ArrayList<>();

    // "Callbacks"
    private final Supplier<List<Enemy>> enemiesSupplier;
    private final BiConsumer<Tower, Enemy> shootEnemyConsumer;

    protected BufferedImage[] towerImgs;

    public TowerManager(
            Supplier<List<Enemy>> enemiesSupplier, BiConsumer<Tower, Enemy> shootEnemyConsumer) {
        this.enemiesSupplier = enemiesSupplier;
        this.shootEnemyConsumer = shootEnemyConsumer;

        loadTowerImages();
    }

    public void update() {
        for (Tower t : towers) {
            t.update();
            attackEnemyIfClose(t);
        }
    }

    public void draw(Graphics g) {
        for (Tower t : towers) {
            g.drawImage(towerImgs[t.getTowerType()], t.getX(), t.getY(), null);
        }
    }

    public Tower getTowerAt(int x, int y) {
        for (Tower t : towers) {
            if (t.getX() == x && t.getY() == y) {
                return t;
            }
        }
        return null;
    }

    public BufferedImage[] getTowerImgs() {
        return towerImgs;
    }

    public void addTower(Tower selectedTower, int xPos, int yPos) {
        towers.add(createTower(selectedTower.getTowerType(), xPos, yPos, towerCount++));
    }

    public void removeTower(Tower displayedTower) {
        for (int i = 0; i < towers.size(); i++)
            if (towers.get(i).getId() == displayedTower.getId()) towers.remove(i);
    }

    public void upgradeTower(Tower displayedTower) {
        for (Tower t : towers) {
            if (t.getId() == displayedTower.getId())
                // TODO: per-tower upgrades (D-007)
                t.upgradeTower(1, 10.0f, 3.0f);
        }
    }

    public void reset() {
        towers.clear();
        towerCount = 0;
    }

    protected abstract void loadTowerImages();

    /** A new tower of the given type, with the game's damage, range and cooldown. */
    protected abstract Tower createTower(int towerType, int x, int y, int id);

    private void attackEnemyIfClose(Tower t) {
        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive()) {
                if (isEnemyInRange(t, e)) {
                    if (t.isCooldownOver()) {
                        shootEnemyConsumer.accept(t, e);
                        t.resetCooldown();
                    }
                } else {
                    // Do nothing
                }
            }
        }
    }

    private boolean isEnemyInRange(Tower t, Enemy e) {
        int range = GetHypotenuseDistance(t.getX(), t.getY(), e.getX(), e.getY());
        return range < t.getRange();
    }
}
