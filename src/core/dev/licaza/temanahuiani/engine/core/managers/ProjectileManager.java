package dev.licaza.temanahuiani.engine.core.managers;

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

/**
 * Fires, moves and draws projectiles. The game says what each tower fires and how its projectiles
 * behave.
 */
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

                    if (getExplosionRadius(p.getProjectileType()) > 0) {
                        explosions.add(new Explosion(p.getPosition()));
                        explodeOnEnemies(p);
                    }
                } else if (isProjectileOutOfBounds(p)) {
                    p.setActive(false);
                }
            }
        }

        for (Explosion e : explosions) {
            if (e.getIndex() < explosionImages.length) e.update();
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        for (Projectile p : projectiles) {
            if (p.isActive()) {
                BufferedImage img = projectileImages[p.getProjectileType()];
                int halfWidth = img.getWidth() / 2, halfHeight = img.getHeight() / 2;

                if (isRotating(p.getProjectileType())) {
                    g2d.translate(p.getPosition().x, p.getPosition().y);
                    g2d.rotate(Math.toRadians(p.getRotation()));

                    g2d.drawImage(img, -halfWidth, -halfHeight, null);

                    g2d.rotate(-Math.toRadians(p.getRotation()));
                    g2d.translate(-p.getPosition().x, -p.getPosition().y);
                } else {
                    g2d.drawImage(
                            img,
                            (int) p.getPosition().x - halfWidth,
                            (int) p.getPosition().y - halfHeight,
                            null);
                }
            }
        }

        drawExplosions(g2d);
    }

    public void newProjectile(Tower t, Enemy e) {
        int type = getProjectileType(t.getTowerType());
        float speed = getProjectileSpeed(type);

        int xDistance = (int) (t.getX() - e.getX());
        int yDistance = (int) (t.getY() - e.getY());

        int totalDistance = Math.abs(xDistance) + Math.abs(yDistance);

        // Split the speed between x and y in proportion to the distance
        float xPer = (float) Math.abs(xDistance) / totalDistance;

        float xSpeed = xPer * speed;
        float ySpeed = speed - xSpeed;

        if (t.getX() > e.getX()) xSpeed *= -1;
        if (t.getY() > e.getY()) ySpeed *= -1;

        // Rotating sprites point up; turn them clockwise towards the target
        float rotate = 0;

        if (isRotating(type)) {
            float arcValue = (float) Math.atan(yDistance / (float) xDistance);
            rotate = (float) Math.toDegrees(arcValue);

            if (xDistance < 0) rotate += 90;
            else rotate += 270;
        }

        // Fired from the middle of the tower's tile
        int x = t.getX() + grid.tileSize() / 2;
        int y = t.getY() + grid.tileSize() / 2;

        for (Projectile p : projectiles) {
            if (!p.isActive())
                if (p.getProjectileType() == type) {
                    p.reuse(x, y, xSpeed, ySpeed, t.getDamage(), rotate);
                    return;
                }
        }

        projectiles.add(
                new Projectile(x, y, xSpeed, ySpeed, t.getDamage(), rotate, projectileID++, type));
    }

    public void reset() {
        projectiles.clear();
        explosions.clear();

        projectileID = 0;
    }

    protected abstract void loadProjectileImages();

    protected abstract void loadExplosionImages();

    /** The type of projectile a tower type fires, an index into {@code projectileImages}. */
    protected abstract int getProjectileType(int towerType);

    /** Speed in pixels per update. */
    protected abstract float getProjectileSpeed(int projectileType);

    /** Whether the sprite turns to face its target. */
    protected abstract boolean isRotating(int projectileType);

    /** Radius in pixels hurt on impact, besides the enemy hit; 0 for none. */
    protected abstract float getExplosionRadius(int projectileType);

    private boolean isProjectileHittingEnemy(Projectile p) {
        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive()) {
                if (e.getRectangle().contains(p.getPosition())) {
                    e.hurt(p.getDamage());
                    return true;
                }
            }
        }
        return false;
    }

    private void explodeOnEnemies(Projectile p) {
        float radius = getExplosionRadius(p.getProjectileType());

        for (Enemy e : enemiesSupplier.get()) {
            if (e.isAlive()) {
                float xDistance = Math.abs(p.getPosition().x - e.getX());
                float yDistance = Math.abs(p.getPosition().y - e.getY());

                float realDistance = (float) Math.hypot(xDistance, yDistance);

                if (realDistance <= radius) {
                    e.hurt(p.getDamage());
                }
            }
        }
    }

    private void drawExplosions(Graphics2D g2d) {
        for (Explosion e : explosions)
            if (e.getIndex() < explosionImages.length) {
                BufferedImage img = explosionImages[e.getIndex()];
                g2d.drawImage(
                        img,
                        (int) e.getPosition().x - img.getWidth() / 2,
                        (int) e.getPosition().y - img.getHeight() / 2,
                        null);
            }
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
