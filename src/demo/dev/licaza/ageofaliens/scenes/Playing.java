package dev.licaza.ageofaliens.scenes;

import static dev.licaza.ageofaliens.configs.Constants.ACTION_BAR_HEIGHT;
import static dev.licaza.ageofaliens.configs.Constants.GRID;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_WIDTH;
import static dev.licaza.ageofaliens.configs.Managers.*;
import static dev.licaza.ageofaliens.configs.MediaSource.*;
import static dev.licaza.ageofaliens.main.GameStates.*;

import dev.licaza.ageofaliens.configs.Constants.*;
import dev.licaza.ageofaliens.main.Game;
import dev.licaza.ageofaliens.ui.ActionBar;
import dev.licaza.temanahuiani.engine.commons.actors.Enemy;
import dev.licaza.temanahuiani.engine.commons.actors.Tower;
import dev.licaza.temanahuiani.engine.commons.api.SceneMethods;
import dev.licaza.temanahuiani.engine.commons.misc.IntArrayProvider;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;
import dev.licaza.temanahuiani.engine.core.managers.WaveManager;
import dev.licaza.temanahuiani.engine.tools.helpers.LoadSave;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import javax.sound.sampled.Clip;

public class Playing extends GameScene implements SceneMethods {

    private static final Clip BG_MUSIC = Sounds.GetAudioClip("PLAY");

    private int[][] lvl, roads;
    private int mouseX, mouseY, goldTick;
    private boolean isGamePaused;

    private Game game;
    private ActionBar actionBar;
    private EnemyManager enemyManager;
    private WaveManager waveManager;
    private TowerManager towerManager;
    private ProjectileManager projectileManager;
    private Tower selectedTower;
    private PathPoint start, end;

    // "Callbacks" to be called inside managers
    private final IntArrayProvider roadArrayProvider =
            () -> LoadSave.GetLevelRoads(TileManager.LEVEL_NAME);
    private final Supplier<List<Enemy>> enemiesSupplier = () -> enemyManager.getEnemies();
    private final BiConsumer<Tower, Enemy> shootEnemyConsumer = this::shootEnemy;
    private final IntConsumer rewardPlayerCallback = this::rewardPlayer;
    private final Runnable removeOneLiveRunnable = this::removeOneLive;

    public Playing(Game game) {
        super(game);
        this.game = game;

        actionBar = new ActionBar(0, GRID.height(), LOGICAL_WIDTH, ACTION_BAR_HEIGHT, this);
        loadLevel();

        enemyManager =
                new EnemyManager(
                        game.getGrid(),
                        rewardPlayerCallback,
                        removeOneLiveRunnable,
                        roadArrayProvider,
                        start,
                        end);
        towerManager = new TowerManager(enemiesSupplier, shootEnemyConsumer);
        projectileManager = new ProjectileManager(game.getGrid(), enemiesSupplier);
        waveManager = new WaveManager();
    }

    public void update() {
        if (isGamePaused) return;

        updateTick();
        waveManager.update();

        // Gold tick (3 secs...)
        goldTick++;
        if (goldTick % (60 * 3) == 0) actionBar.addGold(1);

        if (isAllEnemiesDead()) {
            if (isThereMoreWaves()) {
                waveManager.startWaveTimer();

                if (isWaveTimerOver()) {
                    waveManager.increaseWaveIndex();
                    enemyManager.getEnemies().clear();
                    waveManager.resetEnemyIndex();
                }
            }
        }
        if (shouldSpawnNewEnemy()) {
            spawnEnemy();
        }

        enemyManager.update();
        towerManager.update();
        projectileManager.update();

        // Losing the last life wins over clearing the last wave in the same update
        if (actionBar.getLives() > 0 && isRoundCleared()) {
            endRound(true);
        }
    }

    public void shootEnemy(Tower t, Enemy e) {
        projectileManager.newProjectile(t, e);
    }

    public void rewardPlayer(int enemyType) {
        actionBar.addGold((int) Enemies.GetReward(enemyType));
    }

    public void removeTower(Tower displayedTower) {
        towerManager.removeTower(displayedTower);
    }

    public void upgradeTower(Tower displayedTower) {
        towerManager.upgradeTower(displayedTower);
    }

    public void setGamePaused(boolean gamePaused) {
        this.isGamePaused = gamePaused;
    }

    public boolean isGamePaused() {
        return isGamePaused;
    }

    public TowerManager getTowerManager() {
        return towerManager;
    }

    public EnemyManager getEnemyManager() {
        return enemyManager;
    }

    public WaveManager getWaveManager() {
        return waveManager;
    }

    @Override
    public void render(Graphics g) {
        BG_MUSIC.loop(Clip.LOOP_CONTINUOUSLY);
        drawFrame(g);

        drawSelectedTower(g);
        drawHighlight(g);
        drawWaveInfos(g);
    }

    /** The level as it stands, without music or the mouse's highlights: RoundEnd draws over it. */
    public void drawFrame(Graphics g) {
        drawLevel(g);

        actionBar.draw(g);
        enemyManager.draw(g);
        towerManager.draw(g);
        projectileManager.draw(g);
    }

    /** Shows the end of the round; Replay or Menu on that screen resets everything. */
    public void endRound(boolean won) {
        game.getRoundEnd().setWon(won);
        setGameState(ROUND_END);
    }

    @Override
    public void mouseClicked(int x, int y) {
        // Clicks below the map go to the action bar
        if (y >= GRID.height()) {
            actionBar.mouseClicked(x, y);
            return;
        } else {
            if (selectedTower != null) {
                if (isTileGrass(mouseX, mouseY) && getTowerAt(mouseX, mouseY) == null) {
                    towerManager.addTower(selectedTower, mouseX, mouseY);

                    removeGold(selectedTower.getTowerType());
                    selectedTower = null;

                    return;
                }
            } else {
                Tower t = getTowerAt(mouseX, mouseY);
                actionBar.displayTower(t);
            }
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        if (y >= GRID.height()) {
            actionBar.mouseMoved(x, y);
        } else {
            mouseX = (x / GRID.tileSize()) * GRID.tileSize();
            mouseY = (y / GRID.tileSize()) * GRID.tileSize();
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (y >= GRID.height()) {
            actionBar.mousePressed(x, y);
        }
    }

    @Override
    public void mouseReleased(int x, int y) {
        actionBar.mouseReleased(x, y);
    }

    @Override
    public void mouseDragged(int x, int y) {}

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
            selectedTower = null;
        }
    }

    public void setSelectedTower(Tower selectedTower) {
        this.selectedTower = selectedTower;
    }

    public void setLevel(int[][] lvl, int[][] roads) {
        this.lvl = lvl;
        this.roads = roads;
    }

    public void removeOneLive() {
        actionBar.removeOneLive();
    }

    public void resetEverything() {
        actionBar.resetEverything();

        enemyManager.reset();
        towerManager.reset();
        projectileManager.reset();
        waveManager.reset();

        mouseX = mouseY = goldTick = 0;
        selectedTower = null;
        isGamePaused = false;
    }

    private void loadLevel() {
        String lvlName = "default_level";
        lvl = LoadSave.GetLevelData(lvlName);
        roads = LoadSave.GetLevelRoads(lvlName);
        ArrayList<PathPoint> points = LoadSave.GetLevelPathPoints(lvlName);
        start = points.get(0);
        end = points.get(1);
    }

    private void drawSelectedTower(Graphics g) {
        if (selectedTower == null) {
            return;
        }
        g.drawImage(
                towerManager.getTowerImgs()[selectedTower.getTowerType()], mouseX, mouseY, null);
    }

    private void drawHighlight(Graphics g) {
        g.setColor(Color.WHITE);
        g.drawRect(mouseX, mouseY, GRID.tileSize(), GRID.tileSize());
    }

    // Towers go on buildable ground with no road over it
    private boolean isTileGrass(int x, int y) {
        int column = x / GRID.tileSize();
        int row = y / GRID.tileSize();
        int tileType = game.getTileManager().getTile(lvl[row][column]).getTileType();
        return tileType == Tiles.GRASS && roads[row][column] == 0;
    }

    private boolean isAllEnemiesDead() {

        if (waveManager.isThereEnemiesLeft()) return false;

        for (Enemy e : enemyManager.getEnemies()) if (e.isAlive()) return false;

        return true;
    }

    // The last alien's killing blow has finished showing
    private boolean isRoundCleared() {
        return waveManager.isLastEnemySpawned() && !enemyManager.hasEnemiesOnMap();
    }

    private boolean isThereMoreWaves() {
        return waveManager.isThereMoreWaves();
    }

    private boolean isWaveTimerOver() {
        return waveManager.isWaveTimerOver();
    }

    private Tower getTowerAt(int x, int y) {
        return towerManager.getTowerAt(x, y);
    }

    private void drawLevel(Graphics g) {
        for (int i = 0; i < lvl.length; i++) {
            for (int j = 0; j < lvl[i].length; j++) {
                int id = lvl[i][j];
                if (isAnimation(id)) {
                    g.drawImage(
                            getSprite(id, animationIndex),
                            j * GRID.tileSize(),
                            i * GRID.tileSize(),
                            null);
                } else {
                    g.drawImage(
                            game.getTileManager().getGroundSprite(lvl, j, i),
                            j * GRID.tileSize(),
                            i * GRID.tileSize(),
                            null);
                }
            }
        }
        game.getTileManager().drawRoads(g, roads, start, end);
    }

    private void drawWaveInfos(Graphics g) {}

    private void removeGold(int towerType) {
        actionBar.payForTower(towerType);
    }

    private void spawnEnemy() {
        enemyManager.spawnEnemy(waveManager.getNextEnemy());
    }

    private boolean shouldSpawnNewEnemy() {
        if (waveManager.shouldSpawnNewEnemy()) {
            if (waveManager.isThereEnemiesLeft()) {
                return true;
            }
        }
        return false;
    }
}
