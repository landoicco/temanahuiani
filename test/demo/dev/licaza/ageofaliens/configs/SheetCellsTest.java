package dev.licaza.ageofaliens.configs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.licaza.ageofaliens.configs.SheetCells.Alien;
import dev.licaza.ageofaliens.configs.SheetCells.Cell;
import dev.licaza.ageofaliens.configs.SheetCells.Flag;
import dev.licaza.ageofaliens.configs.SheetCells.Hud;
import dev.licaza.ageofaliens.configs.SheetCells.Items;
import dev.licaza.ageofaliens.configs.SheetCells.MapPack;
import dev.licaza.ageofaliens.configs.SheetCells.TowerDefense;
import dev.licaza.ageofaliens.configs.TerrainEdges.Edge;
import dev.licaza.ageofaliens.configs.TerrainEdges.Terrain;
import dev.licaza.temanahuiani.engine.tools.helpers.SpriteSheet;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/** Every named cell is inside its sheet and shows something, so a typo can't pick an empty one. */
class SheetCellsTest {

    /** The cells in a class's static fields, or in an enum constant's fields. */
    private static List<Cell> cells(Class<?> type, Object owner) throws IllegalAccessException {
        List<Cell> cells = new ArrayList<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) != (owner == null)) {
                continue;
            }
            Object value = field.get(owner);
            if (value instanceof Cell cell) {
                cells.add(cell);
            } else if (value instanceof List<?> list) {
                list.stream()
                        .filter(Cell.class::isInstance)
                        .map(Cell.class::cast)
                        .forEach(cells::add);
            }
        }
        return cells;
    }

    private static List<Cell> cells(Enum<?>[] constants) throws IllegalAccessException {
        List<Cell> cells = new ArrayList<>();
        for (Enum<?> constant : constants) {
            cells.addAll(cells(constant.getDeclaringClass(), constant));
        }
        return cells;
    }

    private static boolean hasOpaquePixel(BufferedImage sprite) {
        for (int x = 0; x < sprite.getWidth(); x++) {
            for (int y = 0; y < sprite.getHeight(); y++) {
                if ((sprite.getRGB(x, y) >>> 24) != 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void assertCellsShowSomething(SpriteSheet sheet, List<Cell> cells) {
        assertFalse(cells.isEmpty());
        for (Cell cell : cells) {
            assertTrue(hasOpaquePixel(sheet.sprite(cell.column(), cell.row())), cell + " is empty");
        }
    }

    @Test
    void towerDefenseCells() throws IllegalAccessException {
        assertCellsShowSomething(TowerDefense.load(), cells(TowerDefense.class, null));
    }

    @Test
    void terrainFillsAreFlat() {
        SpriteSheet sheet = TowerDefense.load();
        for (Terrain terrain : Terrain.values()) {
            assertFlat(sheet, TowerDefense.Fill(terrain), terrain + " fill");
        }
    }

    /**
     * Every block's background is flat, and each lip differs from it only on the side it comes in
     * from, so a shifted block or a swapped offset fails.
     */
    @Test
    void terrainLipsSitOnTheirEdge() {
        SpriteSheet sheet = TowerDefense.load();
        for (Terrain base : Terrain.values()) {
            for (Terrain over : Terrain.values()) {
                if (over == base) {
                    continue;
                }
                Cell background = TowerDefense.LipBackground(base, over);
                assertFlat(sheet, background, over + " over " + base);
                for (Edge edge : Edge.values()) {
                    assertDiffersOnlyOn(
                            sheet,
                            TowerDefense.Lip(base, over, edge),
                            background,
                            edge,
                            over + " over " + base + " from " + edge);
                }
            }
        }
    }

    private static void assertFlat(SpriteSheet sheet, Cell cell, String what) {
        BufferedImage sprite = sheet.sprite(cell.column(), cell.row());
        int color = sprite.getRGB(0, 0);
        assertTrue((color >>> 24) != 0, what + " at " + cell + " is empty");
        for (int x = 0; x < sprite.getWidth(); x++) {
            for (int y = 0; y < sprite.getHeight(); y++) {
                assertEquals(color, sprite.getRGB(x, y), what + " at " + cell + " is not flat");
            }
        }
    }

    private static void assertDiffersOnlyOn(
            SpriteSheet sheet, Cell lip, Cell background, Edge edge, String what) {
        BufferedImage piece = sheet.sprite(lip.column(), lip.row());
        BufferedImage flat = sheet.sprite(background.column(), background.row());
        int halfWidth = piece.getWidth() / 2;
        int halfHeight = piece.getHeight() / 2;
        boolean differs = false;
        for (int x = 0; x < piece.getWidth(); x++) {
            for (int y = 0; y < piece.getHeight(); y++) {
                if (piece.getRGB(x, y) == flat.getRGB(x, y)) {
                    continue;
                }
                differs = true;
                boolean top = y < halfHeight;
                boolean left = x < halfWidth;
                boolean onSide =
                        switch (edge) {
                            case TOP -> top;
                            case BOTTOM -> !top;
                            case LEFT -> left;
                            case RIGHT -> !left;
                            case TOP_LEFT -> top && left;
                            case TOP_RIGHT -> top && !left;
                            case BOTTOM_LEFT -> !top && left;
                            case BOTTOM_RIGHT -> !top && !left;
                        };
                assertTrue(onSide, what + " at " + lip + " differs at (" + x + ", " + y + ")");
            }
        }
        assertTrue(differs, what + " at " + lip + " is the plain background");
    }

    @Test
    void mapPackCells() throws IllegalAccessException {
        assertCellsShowSomething(MapPack.load(), cells(MapPack.class, null));
    }

    @Test
    void alienCells() throws IllegalAccessException {
        assertCellsShowSomething(Alien.load(), cells(Alien.values()));
    }

    @Test
    void itemAndFlagCells() throws IllegalAccessException {
        assertCellsShowSomething(Items.load(), cells(Items.class, null));
        assertCellsShowSomething(Items.load(), cells(Flag.values()));
    }

    @Test
    void hudCells() throws IllegalAccessException {
        assertCellsShowSomething(Hud.load(), cells(Hud.class, null));
    }
}
