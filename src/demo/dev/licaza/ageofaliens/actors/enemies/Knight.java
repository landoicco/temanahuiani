package dev.licaza.ageofaliens.actors.enemies;

import static dev.licaza.ageofaliens.configs.Constants.*;

import dev.licaza.temanahuiani.engine.commons.actors.Enemy;

import java.util.function.IntConsumer;

public class Knight extends Enemy {

    private static final float speed = 0.3f;
    private static final int startHealth = 60;

    public Knight(float x, float y, int id, IntConsumer callback) {
        super(x, y, id, Enemies.KNIGHT, startHealth, callback);
    }

    @Override
    public float getEnemySpeed() {
        return speed;
    }
}
