package dev.licaza.temanahuiani.engine.core.managers;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaveManagerTest {

    private final WaveManager waves = new WaveManager();

    @Test
    void lastEnemyIsNotSpawnedWithWavesLeft() {
        spawnWholeWave();

        assertFalse(waves.isLastEnemySpawned());
    }

    @Test
    void lastEnemyIsSpawnedAfterTheLastWave() {
        spawnAllWaves();

        assertTrue(waves.isLastEnemySpawned());
    }

    @Test
    void resetStartsTheRoundAgain() {
        spawnAllWaves();

        waves.reset();

        assertFalse(waves.isLastEnemySpawned());
    }

    private void spawnAllWaves() {
        spawnWholeWave();
        while (waves.isThereMoreWaves()) {
            waves.increaseWaveIndex();
            waves.resetEnemyIndex();
            spawnWholeWave();
        }
    }

    private void spawnWholeWave() {
        while (waves.isThereEnemiesLeft()) {
            waves.getNextEnemy();
        }
    }
}
