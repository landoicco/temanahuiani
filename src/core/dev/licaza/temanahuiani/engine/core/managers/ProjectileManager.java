package dev.licaza.temanahuiani.engine.core.managers;

import static dev.licaza.temanahuiani.engine.commons.misc.Constants.Projectiles.*;
import static dev.licaza.temanahuiani.engine.commons.misc.Constants.Towers.*;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.actors.Tower;
import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.commons.objects.Projectile;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class ProjectileManager {
    private ArrayList<Projectile> projectiles = new ArrayList<>();
    private ArrayList<Explosion> explosions = new ArrayList<>();
    private final Grid grid;
    private Supplier<List<Enemy>> enemiesSupplier;

    private int projectileID;

    protected BufferedImage[] projectileImages, explosionImages;

    public ProjectileManager(Grid grid, Supplier<List<Enemy>> enemiesSupplier) {
        this.grid = grid;
        this.enemiesSupplier = enemiesSupplier;

        loadProjectileImages();
    }

    public void update() {
        for (Projectile p : projectiles) {
            if (p.isActive()) {
                p.move();
                if (isProjectileHittingEnemy(p)) {
                    p.setActive(false);

                    if (p.getProjectileType() == BOMB) {
                        explosions.add(new Explosion(p.getPosition()));
                        explodeOnEnemies(p);
                    }
                } else if (isProjectileOutOfBounds(p)) {
                    p.setActive(false);
                }
            }

            for (Explosion e : explosions) {
                if (e.getIndex() < 7) e.update();
            }
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        for (Projectile p : projectiles) {
            if (p.isActive()) {
                if (shouldProjectileRotate(p.getProjectileType())) {
                    g2d.translate(p.getPosition().x, p.getPosition().y);
                    g2d.rotate(Math.toRadians(p.getRotation()));

                    g2d.drawImage(projectileImages[p.getProjectileType()], -16, -16, null);

                    g2d.rotate(-Math.toRadians(p.getRotation()));
                    g2d.translate(-p.getPosition().x, -p.getPosition().y);
                } else {
                    g2d.drawImage(
                            projectileImages[p.getProjectileType()],
                            (int) p.getPosition().x - 16,
                            (int) p.getPosition().y - 16,
                            null);
                }
            }
        }

        drawExplosions(g2d);
    }

    public void newProjectile(Tower t, Enemy e) {
        int type = getProjectileType(t);

        int xDistance = (int) (t.getX() - e.getX());
        int yDistance = (int) (t.getY() - e.getY());

        int totalDistance = Math.abs(xDistance) + Math.abs(yDistance);

        // Split the speed between x and y in proportion to the distance
        float xPer = (float) Math.abs(xDistance) / totalDistance;

        float xSpeed = xPer * GetSpeed(type);
        float ySpeed = GetSpeed(type) - xSpeed;

        if (t.getX() > e.getX()) xSpeed *= -1;
        if (t.getY() > e.getY()) ySpeed *= -1;

        float rotate = 0;

        if (shouldProjectileRotate(type)) {
            float arcValue = (float) Math.atan(yDistance / (float) xDistance);
            rotate = (float) Math.toDegrees(arcValue);

            if (xDistance < 0) rotate += 90;
            else rotate += 270;
        }

        for (Projectile p : projectiles) {
            if (!p.isActive())
                if (p.getProjectileType() == type) {
                    p.reuse(t.getX() + 16, t.getY() + 16, xSpeed, ySpeed, t.getDamage(), rotate);
                    return;
                }
        }

        projectiles.add(
                new Projectile(
                        t.getX() + 16,
                        t.getY() + 16,
                        xSpeed,
                        ySpeed,
                        t.getDamage(),
                        rotate,
                        projectileID++,
                        type));
    }

    public void reset() {
        projectiles.clear();
        explosions.clear();

        projectileID = 0;
    }

    protected abstract void loadProjectileImages();

    protected abstract void loadExplosionImages();

    private boolean isProjectileHittingEnemy(Projectile p) {
        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive()) {
                if (e.getRectangle().contains(p.getPosition())) {
                    e.hurt(p.getDamage());

                    // Game rule in the engine: CHAINS slows the enemy (D-005)
                    if (p.getProjectileType() == CHAINS) {
                        e.slow();
                    }

                    return true;
                }
            }
        }
        return false;
    }

    private int getProjectileType(Tower t) {
        switch (t.getTowerType()) {
            case ARCHER:
                return ARROW;
            case CANNON:
                return BOMB;
            case WIZARD:
                return CHAINS;
        }

        return 0;
    }

    private void explodeOnEnemies(Projectile p) {
        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive()) {
                float radius = 40.0f;

                float xDistance = Math.abs(p.getPosition().x - e.getX());
                float yDistance = Math.abs(p.getPosition().y - e.getY());

                float realDistance = (float) Math.hypot(xDistance, yDistance);

                if (realDistance <= radius) {
                    e.hurt(p.getDamage());
                }
            }
        }
    }

    /** Game rule in the engine: only ARROW rotates towards its target (D-005). */
    private boolean shouldProjectileRotate(int type) {
        return type == ARROW;
    }

    private void drawExplosions(Graphics2D g2d) {
        for (Explosion e : explosions)
            if (e.getIndex() < 7)
                g2d.drawImage(
                        explosionImages[e.getIndex()],
                        (int) e.getPosition().x - 16,
                        (int) e.getPosition().y - 16,
                        null);
    }

    // Projectiles chase enemies, which only walk on the map
    private boolean isProjectileOutOfBounds(Projectile p) {
        Point2D.Float position = p.getPosition();
        return position.x < 0
                || position.x > grid.width()
                || position.y < 0
                || position.y > grid.height();
    }

    /** Since only here we care about explosions, it stays here */
    private class Explosion {
        private Point2D.Float position;
        private int tick, index;

        public Explosion(Point2D.Float position) {
            this.position = position;
        }

        public void update() {
            tick++;
            if (tick >= 12) {
                tick = 0;
                index++;
            }
        }

        public int getIndex() {
            return index;
        }

        public Point2D.Float getPosition() {
            return position;
        }
    }
}
