package dev.licaza.temanahuiani.engine.commons.actors;

import static dev.licaza.temanahuiani.engine.commons.misc.Constants.Directions.*;

import java.awt.Rectangle;
import java.util.function.IntConsumer;

public class Enemy {

    private float x, y;
    private final Rectangle bounds;
    private boolean alive = true;
    private final float speed;
    private int health;
    private final int maxHealth, id, enemyType;
    private int lastDirection = -1;
    private int updatesSinceHurt = -1;

    private final IntConsumer rewardPlayer;

    /** An enemy at a tile's corner; its hitbox covers one tile of the given size. */
    public Enemy(
            float x,
            float y,
            int size,
            int id,
            int enemyType,
            int startHealth,
            float speed,
            IntConsumer rewardPlayer) {
        this.x = x;
        this.y = y;
        this.id = id;
        this.enemyType = enemyType;
        this.maxHealth = this.health = startHealth;
        this.speed = speed;
        this.rewardPlayer = rewardPlayer;

        bounds = new Rectangle((int) x, (int) y, size, size);
    }

    public void move(float speed, int direction) {
        lastDirection = direction;

        switch (direction) {
            case LEFT:
                this.x -= speed;
                break;
            case UP:
                this.y -= speed;
                break;
            case RIGHT:
                this.x += speed;
                break;
            case DOWN:
                this.y += speed;
                break;
        }

        updateHitbox();
    }

    public void hurt(int damage) {
        // Dead enemies already paid their reward and showed their last blow
        if (!alive) {
            return;
        }
        this.health -= damage;
        updatesSinceHurt = 0;
        if (health <= 0) {
            alive = false;
            rewardPlayer.accept(enemyType);
        }
    }

    /** Counts one update towards {@link #getUpdatesSinceHurt}. */
    public void countUpdateSinceHurt() {
        if (updatesSinceHurt >= 0 && updatesSinceHurt < Integer.MAX_VALUE) {
            updatesSinceHurt++;
        }
    }

    /** Removes it without damage, e.g. when it reaches the end, so it shows no hit. */
    public void kill() {
        alive = false;
        health = 0;
        updatesSinceHurt = -1;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        updateHitbox();
    }

    public void setLastDirection(int newDirection) {
        this.lastDirection = newDirection;
    }

    public float getEnemySpeed() {
        return speed;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public int getId() {
        return id;
    }

    public int getHealth() {
        return health;
    }

    public int getEnemyType() {
        return enemyType;
    }

    public int getLastDirection() {
        return lastDirection;
    }

    /** Updates since it last took damage, or -1 if it never did. */
    public int getUpdatesSinceHurt() {
        return updatesSinceHurt;
    }

    public Rectangle getRectangle() {
        return bounds;
    }

    public float getHealthBarFloat() {
        return health / (float) maxHealth;
    }

    public boolean isAlive() {
        return alive;
    }

    private void updateHitbox() {
        bounds.x = (int) x;
        bounds.y = (int) y;
    }
}
