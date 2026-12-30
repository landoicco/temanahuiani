package dev.licaza.temanahuiani.engine.core.managers;

import static dev.licaza.temanahuiani.engine.commons.misc.Constants.Directions.*;
import static dev.licaza.temanahuiani.engine.tools.math.PathFinding.*;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.commons.misc.IntArrayProvider;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.function.IntConsumer;

public abstract class EnemyManager {

    private int[][] roadDirectionArray;
    private PathPoint start, end;

    private ArrayList<Enemy> enemies = new ArrayList<>();

    private final Grid grid;
    private final IntConsumer rewardPlayerCallback;
    private final Runnable removeOneLiveCallback;
    private final IntArrayProvider roadArrayCallback;

    // Updates since the manager started, to animate the enemies
    private int tick;

    public EnemyManager(
            Grid grid,
            IntConsumer rewardPlayerCallback,
            Runnable removeOneLiveCallback,
            IntArrayProvider roadArrayCallback,
            PathPoint start,
            PathPoint end) {
        this.grid = grid;
        this.start = start;
        this.end = end;
        this.rewardPlayerCallback = rewardPlayerCallback;
        this.removeOneLiveCallback = removeOneLiveCallback;
        this.roadArrayCallback = roadArrayCallback;

        loadRoadDirectionArray();
    }

    public void update() {
        tick++;
        for (Enemy e : enemies) {
            e.countUpdateSinceHurt();
            if (e.isAlive()) {
                updateEnemyMove(e);
            }
        }
    }

    public void draw(Graphics g) {
        for (Enemy e : enemies) {
            if (e.isAlive() || isDying(e)) {
                drawEnemy(e, g);
            }
        }
    }

    public void spawnEnemy(int nextEnemy) {
        addEnemy(nextEnemy);
    }

    public void rewardPlayer(int enemyType) {
        rewardPlayerCallback.accept(enemyType);
    }

    public int getAmountOfAliveEnemies() {
        int size = 0;
        for (Enemy e : enemies) if (e.isAlive()) size++;

        return size;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    /** Whether any enemy is still drawn: alive, or showing its killing blow. */
    public boolean hasEnemiesOnMap() {
        for (Enemy e : enemies) {
            if (e.isAlive() || isDying(e)) {
                return true;
            }
        }
        return false;
    }

    public void reset() {
        enemies.clear();
    }

    protected Grid getGrid() {
        return grid;
    }

    protected abstract void addEnemy(int enemyType);

    /**
     * How many updates an enemy killed by damage stays on the map, so the game can show the blow; 0
     * removes it at once.
     */
    protected int getDyingUpdates() {
        return 0;
    }

    /**
     * The sprite for an enemy walking in a direction (-1 before its first step), at a tick to
     * animate it; updatesSinceHurt is -1 if it never took damage. It stands on the enemy's tile and
     * may be taller than it.
     */
    protected abstract BufferedImage getEnemySprite(
            int enemyType, int direction, int tick, int updatesSinceHurt);

    // Centered on its tile and standing on its bottom edge, with the health bar
    // just above the sprite
    private void drawEnemy(Enemy e, Graphics g) {
        BufferedImage sprite =
                getEnemySprite(
                        e.getEnemyType(), e.getLastDirection(), tick, e.getUpdatesSinceHurt());
        int size = grid.tileSize();
        int x = (int) e.getX() + (size - sprite.getWidth()) / 2;
        int y = (int) e.getY() + size - sprite.getHeight();
        g.drawImage(sprite, x, y, null);

        int barWidth = (int) (size / 2 * Math.max(0, e.getHealthBarFloat()));
        g.setColor(Color.red);
        g.fillRect((int) e.getX() + (size - barWidth) / 2, y - 6, barWidth, 3);
    }

    private boolean isDying(Enemy e) {
        int updates = e.getUpdatesSinceHurt();
        return updates >= 0 && updates < getDyingUpdates();
    }

    private void loadRoadDirectionArray() {
        roadDirectionArray = GetRoadDirectionArray(roadArrayCallback.get(), start, end);
    }

    private void updateEnemyMove(Enemy e) {
        PathPoint currentTile = getEnemyTile(e);
        int direction = roadDirectionArray[currentTile.yCord()][currentTile.xCord()];

        e.move(e.getEnemySpeed(), direction);

        PathPoint newTile = getEnemyTile(e);
        if (isTilesTheSame(newTile, end)) {
            e.kill();
            removeOneLiveCallback.run();
            return;
        }
        if (!isTilesTheSame(currentTile, newTile)) {
            int newDirection = roadDirectionArray[newTile.yCord()][newTile.xCord()];
            if (newDirection != direction) {
                int tileSize = grid.tileSize();
                e.setPosition(newTile.xCord() * tileSize, newTile.yCord() * tileSize);
                e.setLastDirection(newDirection);
            }
        }
    }

    private boolean isTilesTheSame(PathPoint currentTile, PathPoint newTile) {
        if (currentTile.xCord() == newTile.xCord())
            if (currentTile.yCord() == newTile.yCord()) return true;

        return false;
    }

    // An enemy moving left or up enters a tile from its far edge, so the tile it
    // is on is the one holding its far corner
    private PathPoint getEnemyTile(Enemy e) {
        int size = grid.tileSize();
        int far = size - 1;
        return switch (e.getLastDirection()) {
            case LEFT -> new PathPoint((int) ((e.getX() + far) / size), (int) (e.getY() / size));
            case UP -> new PathPoint((int) (e.getX() / size), (int) ((e.getY() + far) / size));
            default -> new PathPoint((int) (e.getX() / size), (int) (e.getY() / size));
        };
    }
}
