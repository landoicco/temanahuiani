package dev.licaza.ageofaliens.configs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// The game's numbers are in tiles and seconds; these check the conversion to
// pixels and updates at 64 px tiles and 60 updates per second (D-016)
class ConstantsTest {

    @Test
    void tilesBecomePixels() {
        assertEquals(192f, Constants.TilesToPixels(3));
        assertEquals(80f, Constants.TilesToPixels(1.25f));
    }

    @Test
    void tilesPerSecondBecomePixelsPerUpdate() {
        assertEquals(16f, Constants.TilesPerSecondToPixels(15));
    }

    @Test
    void secondsBecomeUpdates() {
        assertEquals(15, Constants.SecondsToUpdates(0.25f));
        assertEquals(120, Constants.SecondsToUpdates(2));
    }

    @Test
    void everyTowerFiresAProjectileThatMoves() {
        for (int tower :
                new int[] {
                    Constants.Towers.CANNON,
                    Constants.Towers.MACHINE_GUN,
                    Constants.Towers.ROCKET_LAUNCHER
                }) {
            int projectile = Constants.Projectiles.GetType(tower);
            assertTrue(
                    Constants.Projectiles.GetSpeedInTilesPerSecond(projectile) > 0,
                    Constants.Towers.GetName(tower));
        }
    }

    @Test
    void everyAlienWalksAndHasHealthAndAReward() {
        for (int alien : Constants.Enemies.ALL) {
            assertTrue(Constants.Enemies.GetSpeedInTilesPerSecond(alien) > 0, "speed of " + alien);
            assertTrue(Constants.Enemies.GetHealth(alien) > 0, "health of " + alien);
            assertTrue(Constants.Enemies.GetReward(alien) > 0, "reward of " + alien);
        }
    }
}
