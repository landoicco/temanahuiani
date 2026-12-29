package dev.licaza.temanahuiani.engine.core.main;

import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.tools.helpers.LoadSave;

import java.util.concurrent.locks.LockSupport;

import javax.swing.JFrame;

public class Game extends JFrame {

    private final double FPS_SET = 120.0;

    /** Game updates per second: speeds and cooldowns per update are based on it. */
    public static final double UPS = 60.0;

    private final Grid grid;
    private Runnable updateGameCallback;

    protected Game(String title, Grid grid) {
        super(title);
        this.grid = grid;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        // Resizable on purpose: ScaledScreen scales the game to the window (ADR 0009)
        setResizable(true);
    }

    protected void setUpdateGameCallback(Runnable updateGameCallback) {
        this.updateGameCallback = updateGameCallback;
    }

    public Grid getGrid() {
        return grid;
    }

    /** Creates a level of tile 0 at the grid's size, unless it already exists. */
    protected void createDefaultLevel(String fileName) {
        LoadSave.CreateLevel(fileName, new int[grid.rows()][grid.columns()]);
    }

    protected Runnable getGameLoop() {
        return gameLoop;
    }

    private final Runnable gameLoop =
            () -> {
                double timePerFrame = 1_000_000_000.0 / FPS_SET;
                double timePerUpdate = 1_000_000_000.0 / UPS;
                long lastFrame = System.nanoTime();
                long lastTimeUPS = System.nanoTime();

                long now;

                while (true) {
                    now = System.nanoTime();

                    // Render
                    if (now - lastFrame >= timePerFrame) {
                        lastFrame = now;
                        repaint();
                    }

                    // Update
                    if (now - lastTimeUPS >= timePerUpdate) {
                        lastTimeUPS = now;
                        updateGameCallback.run();
                    }

                    // Sleep until the next render or update is due, instead of
                    // spinning and keeping a CPU core busy
                    double nextEvent =
                            Math.min(lastFrame + timePerFrame, lastTimeUPS + timePerUpdate);
                    long sleepNanos = (long) nextEvent - System.nanoTime();
                    if (sleepNanos > 0) {
                        LockSupport.parkNanos(sleepNanos);
                    }
                }
            };
}
