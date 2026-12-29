package dev.licaza.temanahuiani.engine.commons.actors;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnemyTest {

    private static Enemy enemy() {
        return new Enemy(0, 0, 64, 0, 0, 100, 1, type -> {});
    }

    @Test
    void neverHurtCountsNothing() {
        Enemy e = enemy();
        e.countUpdateSinceHurt();
        assertEquals(-1, e.getUpdatesSinceHurt());
    }

    @Test
    void updatesCountFromTheLastHurt() {
        Enemy e = enemy();
        e.hurt(10);
        assertEquals(0, e.getUpdatesSinceHurt());
        e.countUpdateSinceHurt();
        e.countUpdateSinceHurt();
        assertEquals(2, e.getUpdatesSinceHurt());

        e.hurt(10);
        assertEquals(0, e.getUpdatesSinceHurt());
    }

    @Test
    void deadEnemiesTakeNoMoreDamage() {
        int[] rewards = {0};
        Enemy e = new Enemy(0, 0, 64, 0, 0, 10, 1, type -> rewards[0]++);
        e.hurt(10);
        e.countUpdateSinceHurt();
        e.hurt(10);
        assertEquals(1, rewards[0]);
        assertEquals(1, e.getUpdatesSinceHurt());
    }

    @Test
    void killedWithoutDamageShowsNoHit() {
        Enemy e = enemy();
        e.hurt(10);
        e.kill();
        assertEquals(-1, e.getUpdatesSinceHurt());
    }
}
