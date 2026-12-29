package dev.licaza.temanahuiani.engine.core.managers;

import static dev.licaza.temanahuiani.engine.tools.math.Functions.Angles.AngleTowards;
import static dev.licaza.temanahuiani.engine.tools.math.Functions.Pythagoras.*;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.actors.Tower;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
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

    // Indexed by tower type: base and turret drawn apart in play, and both in one image for
    // the UI
    protected BufferedImage[] baseImgs, turretImgs, towerImgs;

    public TowerManager(
            Supplier<List<Enemy>> enemiesSupplier, BiConsumer<Tower, Enemy> shootEnemyConsumer) {
        this.enemiesSupplier = enemiesSupplier;
        this.shootEnemyConsumer = shootEnemyConsumer;

        loadTowerImages();
    }

    public void update() {
        for (Tower t : towers) {
            t.update();
            aimAndShoot(t);
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        for (Tower t : towers) {
            g2d.drawImage(baseImgs[t.getTowerType()], t.getX(), t.getY(), null);

            BufferedImage turret = turretImgs[t.getTowerType()];
            AffineTransform transform = g2d.getTransform();
            g2d.rotate(
                    Math.toRadians(t.getRotation()),
                    t.getX() + turret.getWidth() / 2.0,
                    t.getY() + turret.getHeight() / 2.0);
            g2d.drawImage(turret, t.getX(), t.getY(), null);
            g2d.setTransform(transform);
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

    /** Fills baseImgs and turretImgs, with turrets pointing up, and towerImgs. */
    protected abstract void loadTowerImages();

    /** A new tower of the given type, with the game's damage, range and cooldown. */
    protected abstract Tower createTower(int towerType, int x, int y, int id);

    // The turret follows its target between shots, so it already faces it when it fires
    private void aimAndShoot(Tower t) {
        Enemy target = findTarget(t);
        if (target == null) {
            return;
        }

        t.setRotation(AngleTowards(t.getX(), t.getY(), target.getX(), target.getY()));

        if (t.isCooldownOver()) {
            shootEnemyConsumer.accept(t, target);
            t.resetCooldown();
        }
    }

    private Enemy findTarget(Tower t) {
        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive() && isEnemyInRange(t, e)) {
                return e;
            }
        }
        return null;
    }

    private boolean isEnemyInRange(Tower t, Enemy e) {
        int range = GetHypotenuseDistance(t.getX(), t.getY(), e.getX(), e.getY());
        return range < t.getRange();
    }
}
