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
    private int HPbarWidth = 20;

    private ArrayList<Enemy> enemies = new ArrayList<>();

    private final Grid grid;
    private final IntConsumer rewardPlayerCallback;
    private final Runnable removeOneLiveCallback;
    private final IntArrayProvider typeArrayCallback;

    protected BufferedImage[] enemyImgs;
    protected BufferedImage slowEffect;

    public EnemyManager(
            Grid grid,
            IntConsumer rewardPlayerCallback,
            Runnable removeOneLiveCallback,
            IntArrayProvider typeArrayCallback,
            PathPoint start,
            PathPoint end) {
        this.grid = grid;
        this.start = start;
        this.end = end;
        this.enemyImgs = new BufferedImage[4];

        this.rewardPlayerCallback = rewardPlayerCallback;
        this.removeOneLiveCallback = removeOneLiveCallback;
        this.typeArrayCallback = typeArrayCallback;

        loadEffectImages();
        loadEnemyImages();
        loadRoadDirectionArray();
    }

    public void update() {
        for (Enemy e : enemies) {
            if (e.isAlive()) {
                updateEnemyMoveNew(e);
            }
        }
    }

    public void draw(Graphics g) {
        for (Enemy e : enemies) {
            if (e.isAlive()) {
                drawEnemy(e, g);
                drawHealthBar(e, g);
                drawEffects(e, g);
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

    public void reset() {
        enemies.clear();
    }

    protected Grid getGrid() {
        return grid;
    }

    protected abstract void addEnemy(int enemyType);

    protected abstract void loadEffectImages();

    protected abstract void loadEnemyImages();

    private void drawEnemy(Enemy e, Graphics g) {
        g.drawImage(enemyImgs[e.getEnemyType()], (int) e.getX(), (int) e.getY(), null);
    }

    private void drawEffects(Enemy e, Graphics g) {
        if (e.isSlowed()) {
            g.drawImage(slowEffect, (int) e.getX(), (int) e.getY(), null);
        }
    }

    private void loadRoadDirectionArray() {
        roadDirectionArray = GetRoadDirectionArray(typeArrayCallback.get(), start, end);
    }

    /** Moves the enemy along the precomputed road direction array. */
    private void updateEnemyMoveNew(Enemy e) {
        PathPoint currentTile = getEnemyTile(e);
        int direction = roadDirectionArray[currentTile.yCord()][currentTile.xCord()];

        e.move(e.getEnemySpeed(), direction);

        PathPoint newTile = getEnemyTile(e);
        if (isTilesTheSame(newTile, end)) {
            e.kill();
            removeOneLiveCallback.run();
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

    private void drawHealthBar(Enemy e, Graphics g) {
        g.setColor(Color.red);
        g.fillRect(
                (int) e.getX() + grid.tileSize() / 2 - (getNewBarWidth(e) / 2),
                (int) e.getY() - 10,
                getNewBarWidth(e),
                3);
    }

    private int getNewBarWidth(Enemy e) {
        return (int) (HPbarWidth * e.getHealthBarFloat());
    }
}
