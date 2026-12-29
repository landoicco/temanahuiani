package dev.licaza.ageofaliens.ui;

import static dev.licaza.ageofaliens.configs.Colors.*;
import static dev.licaza.ageofaliens.configs.MediaSource.*;
import static dev.licaza.ageofaliens.configs.UIPositions.Editing.ToolBar.*;

import dev.licaza.ageofaliens.configs.Managers.TileManager;
import dev.licaza.ageofaliens.configs.RoadPieces;
import dev.licaza.ageofaliens.configs.SheetCells;
import dev.licaza.ageofaliens.configs.SheetCells.Cell;
import dev.licaza.ageofaliens.main.GameStates;
import dev.licaza.ageofaliens.scenes.Editing;
import dev.licaza.temanahuiani.engine.commons.misc.ColorPalette;
import dev.licaza.temanahuiani.engine.commons.misc.IntPoint2D;
import dev.licaza.temanahuiani.engine.commons.objects.Tile;
import dev.licaza.temanahuiani.engine.tools.gui.MyButton;
import dev.licaza.temanahuiani.engine.tools.gui.TextButton;
import dev.licaza.temanahuiani.engine.tools.helpers.ImageFix;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.Clip;

public final class ToolBar extends Bar {

    private static final Color BACKGROUND_COLOR = GetColorFromPalette(ColorPalette.BACKGROUND);
    private static final Color PRIMARY_COLOR = GetColorFromPalette(ColorPalette.PRIMARY);
    private static final Color ACCENT_THREE = GetColorFromPalette(ColorPalette.ACCENT_THREE);
    private static final Color TEXT_COLOR = GetColorFromPalette(ColorPalette.TEXT);
    private static final Map COLOR_MAP = GetColorMap();

    private static final Clip HOVER_CLIP = Sounds.GetAudioClip("HOVER");
    private static final Clip CLICK_CLIP = Sounds.GetAudioClip("CLICK");

    private static final Font BASE_FONT = Fonts.GetBaseFont();
    private static final Font HEADER_FONT = Fonts.GetHeaderFont();

    private TextButton bMenu, bSave;
    private MyButton bPathStart, bPathEnd, bRoad;
    private BufferedImage pathStart, pathEnd, roadIcon;
    private Tile selectedTile;
    private Editing editing;

    private Map<MyButton, ArrayList<Tile>> tilesMap = new HashMap<>();
    private MyButton bGrass, bWater, bTerrains, currentButton;
    private int currentBtnIndex;

    public ToolBar(int x, int y, int width, int height, Editing editing) {
        super(x, y, width, height);

        this.editing = editing;

        initPathImages();
        initButtons();
    }

    public void draw(Graphics g) {
        g.setColor(BACKGROUND_COLOR);
        g.fillRect(x, y, width, height);

        drawTileDescriptor(g);
        drawButtons(g);
    }

    public BufferedImage getStartPathImg() {
        return pathStart;
    }

    public BufferedImage getEndPathImg() {
        return pathEnd;
    }

    public void mouseClicked(int x, int y) {
        if (bMenu.getBounds().contains(x, y)) {
            CLICK_CLIP.start();
            GameStates.setGameState(GameStates.MENU);
        } else if (bSave.getBounds().contains(x, y)) {
            CLICK_CLIP.start();
            saveLevel();
        } else if (bGrass.getBounds().contains(x, y)) {
            selectedTile = editing.getGame().getTileManager().getTile(bGrass.id);
            editing.setSelectedTile(selectedTile);
        } else if (bWater.getBounds().contains(x, y)) {
            selectedTile = editing.getGame().getTileManager().getTile(bWater.id);
            editing.setSelectedTile(selectedTile);
        } else if (bRoad.getBounds().contains(x, y)) {
            selectedTile = new Tile(roadIcon, Editing.ROAD_TOOL, Editing.ROAD_TOOL);
            editing.setSelectedTile(selectedTile);
        } else if (bPathStart.getBounds().contains(x, y)) {
            selectedTile = new Tile(pathStart, Editing.START_TOOL, Editing.START_TOOL);
            editing.setSelectedTile(selectedTile);
        } else if (bPathEnd.getBounds().contains(x, y)) {
            selectedTile = new Tile(pathEnd, Editing.END_TOOL, Editing.END_TOOL);
            editing.setSelectedTile(selectedTile);
        } else {
            for (MyButton b : tilesMap.keySet()) {
                if (b.getBounds().contains(x, y)) {
                    selectedTile = tilesMap.get(b).get(0);
                    editing.setSelectedTile(selectedTile);
                    currentButton = b;
                    currentBtnIndex = 0;
                    return;
                }
            }
        }
    }

    public void mouseMoved(int x, int y) {
        bMenu.setMouseOver(false);
        bSave.setMouseOver(false);

        bGrass.setMouseOver(false);
        bWater.setMouseOver(false);
        bRoad.setMouseOver(false);
        bPathStart.setMouseOver(false);
        bPathEnd.setMouseOver(false);

        for (MyButton b : tilesMap.keySet()) {
            b.setMouseOver(false);
        }

        if (bMenu.getBounds().contains(x, y)) {
            HOVER_CLIP.start();
            bMenu.setMouseOver(true);
        } else if (bSave.getBounds().contains(x, y)) {
            HOVER_CLIP.start();
            bSave.setMouseOver(true);
        } else if (bGrass.getBounds().contains(x, y)) {
            bGrass.setMouseOver(true);
        } else if (bWater.getBounds().contains(x, y)) {
            bWater.setMouseOver(true);
        } else if (bRoad.getBounds().contains(x, y)) {
            bRoad.setMouseOver(true);
        } else if (bPathStart.getBounds().contains(x, y)) {
            bPathStart.setMouseOver(true);
        } else if (bPathEnd.getBounds().contains(x, y)) {
            bPathEnd.setMouseOver(true);
        } else {
            HOVER_CLIP.setFramePosition(0);
            for (MyButton b : tilesMap.keySet()) {
                if (b.getBounds().contains(x, y)) {
                    b.setMouseOver(true);
                }
            }
        }
    }

    public void mousePressed(int x, int y) {
        if (bMenu.getBounds().contains(x, y)) {
            bMenu.setMousePressed(true);
        } else if (bSave.getBounds().contains(x, y)) {
            bSave.setMousePressed(true);
        } else if (bGrass.getBounds().contains(x, y)) {
            bGrass.setMousePressed(true);
        } else if (bWater.getBounds().contains(x, y)) {
            bWater.setMousePressed(true);
        } else if (bRoad.getBounds().contains(x, y)) {
            bRoad.setMousePressed(true);
        } else if (bPathStart.getBounds().contains(x, y)) {
            bPathStart.setMousePressed(true);
        } else if (bPathEnd.getBounds().contains(x, y)) {
            bPathEnd.setMousePressed(true);
        } else {
            for (MyButton b : tilesMap.keySet()) {
                if (b.getBounds().contains(x, y)) {
                    b.setMousePressed(true);
                }
            }
        }
    }

    public void mouseReleased(int x, int y) {
        // Rewind the clip so it plays from the start next time
        CLICK_CLIP.setFramePosition(0);

        bMenu.resetBooleans();
        bSave.resetBooleans();

        bGrass.resetBooleans();
        bWater.resetBooleans();
        bRoad.resetBooleans();
        bPathStart.resetBooleans();
        bPathEnd.resetBooleans();

        for (MyButton b : tilesMap.keySet()) {
            b.resetBooleans();
        }
    }

    public void rotateSprite() {
        currentBtnIndex++;
        if (currentBtnIndex >= tilesMap.get(currentButton).size()) {
            currentBtnIndex = 0;
        }
        selectedTile = tilesMap.get(currentButton).get(currentBtnIndex);
        editing.setSelectedTile(selectedTile);
    }

    private void initButtons() {
        IntPoint2D pMenuButton = GetElementPoint("MENU_BTN"),
                pSaveButton = GetElementPoint("SAVE_BTN");
        int buttonsWidth = GetValue("BTNS_WIDTH"), buttonsHeight = GetValue("BTNS_HEIGHT");

        bMenu =
                new TextButton(
                        "Menu",
                        pMenuButton.x(),
                        pMenuButton.y(),
                        buttonsWidth,
                        buttonsHeight,
                        COLOR_MAP);
        bSave =
                new TextButton(
                        "Save",
                        pSaveButton.x(),
                        pSaveButton.y(),
                        buttonsWidth,
                        buttonsHeight,
                        COLOR_MAP);

        // Tile buttons properties
        int width = 50;
        int height = 50;
        int xStart = GetElementPoint("FIRST_TILE_BTN").x();
        int yStart = GetElementPoint("FIRST_TILE_BTN").y();
        int xOffset = (int) (width * 1.1f);
        int id = 0;

        // Init basic tile buttons
        bGrass = new MyButton("Grass", xStart, yStart, width, height, id++);
        bWater = new MyButton("Water", xStart + xOffset, yStart, width, height, id++);
        bRoad = new MyButton("Road", xStart + xOffset * id, yStart, width, height, id++);

        // Init tile ArrayLists
        initMapButtons(
                bTerrains,
                editing.getGame().getTileManager().getTerrains(),
                xStart,
                yStart,
                xOffset,
                width,
                height,
                id++);

        // Init path definer buttons
        bPathStart = new MyButton("Start", xStart, yStart + xOffset, width, height, id++);
        bPathEnd = new MyButton("End", xStart + xOffset, yStart + xOffset, width, height, id++);
    }

    // The landing point is the green alien, padded to a square; the end is the
    // flag the aliens walk to
    private void initPathImages() {
        Cell alien = SheetCells.Alien.GREEN.front;
        pathStart = square(SheetCells.Alien.load().sprite(alien.column(), alien.row()));
        Cell flag = SheetCells.Flag.RED.waving.get(0);
        pathEnd = SheetCells.Items.load().sprite(flag.column(), flag.row());

        // The road tool shows a straight piece over grass
        TileManager tiles = editing.getGame().getTileManager();
        roadIcon =
                ImageFix.BuildImage(
                        new BufferedImage[] {
                            tiles.getSprite(0), tiles.getRoadSprite(RoadPieces.Piece.HORIZONTAL)
                        });
    }

    private static BufferedImage square(BufferedImage img) {
        int side = Math.max(img.getWidth(), img.getHeight());
        BufferedImage out = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);
        Graphics g = out.getGraphics();
        g.drawImage(img, (side - img.getWidth()) / 2, side - img.getHeight(), null);
        g.dispose();
        return out;
    }

    private void drawButtons(Graphics g) {
        float buttonsSize = GetFloatValue("BTNS_FONT_SIZE");
        g.setColor(PRIMARY_COLOR);
        g.setFont(BASE_FONT.deriveFont(buttonsSize));
        bMenu.draw(g);
        bSave.draw(g);

        drawBasicTileButtons(g, bGrass);
        drawBasicTileButtons(g, bWater);

        drawMapButtons(g);
        drawSelectedTile(g);

        drawPathButton(g, bRoad, roadIcon);
        drawPathButton(g, bPathStart, pathStart);
        drawPathButton(g, bPathEnd, pathEnd);
    }

    private void drawPathButton(Graphics g, MyButton b, BufferedImage img) {
        g.drawImage(img, b.x, b.y, b.width, b.height, null);
        drawButtonFeedback(g, b);
    }

    private void drawBasicTileButtons(Graphics g, MyButton b) {
        g.drawImage(getButtonImage(b.id), b.x, b.y, b.width, b.height, null);
        drawButtonFeedback(g, b);
    }

    private void drawMapButtons(Graphics g) {

        for (Map.Entry<MyButton, ArrayList<Tile>> entry : tilesMap.entrySet()) {
            MyButton b = entry.getKey();
            BufferedImage img = entry.getValue().get(0).getSprite();

            g.drawImage(img, b.x, b.y, b.width, b.height, null);

            drawButtonFeedback(g, b);
        }
    }

    private void drawSelectedTile(Graphics g) {
        if (selectedTile != null) {
            g.drawImage(selectedTile.getSprite(), 1100, 660, 50, 50, null);
            g.setColor(Color.BLACK);
            g.drawRect(1100, 660, 50, 50);
        }
    }

    private void drawTileDescriptor(Graphics g) {
        // Background
        IntPoint2D pBackground = GetElementPoint("TILE_DESCRIPTOR"),
                pDescription = GetElementPoint("TILE_DESCRIPTION");
        int backgroundWidth = GetValue("TILE_DESCRIPTOR_WIDTH"),
                backgroundHeight = GetValue("TILE_DESCRIPTOR_HEIGHT");
        float fontSize = GetFloatValue("TILE_DESCRIPTOR_FONT_SIZE");
        g.setColor(ACCENT_THREE);
        g.fillRect(pBackground.x(), pBackground.y(), backgroundWidth, backgroundHeight);

        // Description
        g.setFont(HEADER_FONT.deriveFont(fontSize));
        g.setColor(TEXT_COLOR);
        g.drawString("description...", pDescription.x(), pDescription.y());
    }

    private void initMapButtons(
            MyButton b,
            ArrayList<Tile> list,
            int x,
            int y,
            int xOffset,
            int width,
            int height,
            int id) {
        b = new MyButton("", (x + xOffset * id), y, width, height, id);
        tilesMap.put(b, list);
    }

    private void saveLevel() {
        editing.saveLevel();
    }

    private BufferedImage getButtonImage(int id) {
        return editing.getGame().getTileManager().getSprite(id);
    }
}
