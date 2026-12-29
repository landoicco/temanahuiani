package dev.licaza.ageofaliens.scenes;

import static dev.licaza.ageofaliens.configs.Constants.*;

import dev.licaza.ageofaliens.main.Game;
import dev.licaza.ageofaliens.ui.ToolBar;
import dev.licaza.temanahuiani.engine.commons.api.SceneMethods;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;
import dev.licaza.temanahuiani.engine.commons.objects.Tile;
import dev.licaza.temanahuiani.engine.tools.helpers.LoadSave;

import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class Editing extends GameScene implements SceneMethods {

    // Ids of the toolbar's tools that aren't ground tiles
    public static final int START_TOOL = -1, END_TOOL = -2, ROAD_TOOL = -3;
    private int[][] lvl, roads;
    private int mouseX, mouseY;
    private int lastTileX, lastTileY, lastTileId;
    private boolean drawSelected;
    private Tile selectedTile;
    private PathPoint start, end;
    private ToolBar toolBar;

    public Editing(Game game) {
        super(game);

        loadLevel();
        toolBar = new ToolBar(0, GRID.height(), LOGICAL_WIDTH, ACTION_BAR_HEIGHT, this);
    }

    public void update() {
        updateTick();
    }

    @Override
    public void render(Graphics g) {
        drawLevel(g);
        toolBar.draw(g);
        drawSelectedTile(g);
        drawPathPoints(g);
    }

    @Override
    public void mouseClicked(int x, int y) {
        if (y >= GRID.height()) {
            toolBar.mouseClicked(x, y);
        } else {
            changeTile(mouseX, mouseY, true);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        if (y >= GRID.height()) {
            toolBar.mouseMoved(x, y);
            drawSelected = false;
        } else {
            mouseX = (x / GRID.tileSize()) * GRID.tileSize();
            mouseY = (y / GRID.tileSize()) * GRID.tileSize();
            drawSelected = true;
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (y >= GRID.height()) {
            toolBar.mousePressed(x, y);
        }
    }

    @Override
    public void mouseReleased(int x, int y) {
        toolBar.mouseReleased(x, y);
    }

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_R) {
            toolBar.rotateSprite();
        }
    }

    @Override
    public void mouseDragged(int x, int y) {
        if (y < GRID.height()) {
            changeTile(x, y, false);
        }
    }

    public void saveLevel() {
        LoadSave.SaveLevel("default_level", lvl, roads, start, end);
        game.getPlaying().setLevel(lvl, roads);
    }

    public void setSelectedTile(Tile tile) {
        this.selectedTile = tile;
        drawSelected = true;
    }

    private void loadLevel() {
        String lvlName = "default_level";
        lvl = LoadSave.GetLevelData(lvlName);
        roads = LoadSave.GetLevelRoads(lvlName);
        ArrayList<PathPoint> points = LoadSave.GetLevelPathPoints(lvlName);
        start = points.get(0);
        end = points.get(1);
    }

    // A click with the road tool adds or removes road; dragging only adds it
    private void changeTile(int x, int y, boolean clicked) {
        if (selectedTile == null) {
            return;
        }

        int tileX = x / GRID.tileSize();
        int tileY = y / GRID.tileSize();

        if (selectedTile.getId() >= 0) {

            if (lastTileX == tileX && lastTileY == tileY && lastTileId == selectedTile.getId())
                return;

            lastTileX = tileX;
            lastTileY = tileY;
            lastTileId = selectedTile.getId();

            lvl[tileY][tileX] = selectedTile.getId();

        } else if (selectedTile.getId() == ROAD_TOOL) {
            if (clicked) {
                roads[tileY][tileX] = 1 - roads[tileY][tileX];
            } else {
                roads[tileY][tileX] = 1;
            }
        } else {
            // The landing point and the flag go on the road
            if (roads[tileY][tileX] != 0) {
                if (selectedTile.getId() == START_TOOL) {
                    start = new PathPoint(tileX, tileY);
                } else {
                    end = new PathPoint(tileX, tileY);
                }
            }
        }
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

    private void drawSelectedTile(Graphics g) {
        if (selectedTile != null && drawSelected) {
            g.drawImage(
                    selectedTile.getSprite(),
                    mouseX,
                    mouseY,
                    GRID.tileSize(),
                    GRID.tileSize(),
                    null);
        }
    }

    private void drawPathPoints(Graphics g) {
        if (start != null) {
            drawOnTile(g, toolBar.getStartPathImg(), start);
        }
        if (end != null) {
            drawOnTile(g, toolBar.getEndPathImg(), end);
        }
    }

    // Scaled to the tile, as the markers' art may come at another size
    private void drawOnTile(Graphics g, BufferedImage img, PathPoint point) {
        int size = GRID.tileSize();
        g.drawImage(img, point.xCord() * size, point.yCord() * size, size, size, null);
    }
}
