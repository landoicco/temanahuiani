package dev.licaza.temanahuiani.engine.tools.helpers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;

class SpriteSheetTest {

    // 3x2 cells of 4x8 px, not square like the Platformer Pack's aliens
    private static final int CELL_WIDTH = 4;
    private static final int CELL_HEIGHT = 8;
    private static final int COLUMNS = 3;
    private static final int ROWS = 2;

    /** Each cell is filled with a color that encodes its column and row. */
    private static BufferedImage sheet() {
        BufferedImage image =
                new BufferedImage(
                        COLUMNS * CELL_WIDTH, ROWS * CELL_HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < image.getHeight(); y++) {
                image.setRGB(x, y, color(x / CELL_WIDTH, y / CELL_HEIGHT));
            }
        }
        return image;
    }

    private static int color(int column, int row) {
        return (column << 8) | row;
    }

    /** The cell color, checked at both corners of the sprite. */
    private static void assertCell(int column, int row, BufferedImage sprite) {
        assertEquals(CELL_WIDTH, sprite.getWidth());
        assertEquals(CELL_HEIGHT, sprite.getHeight());
        assertEquals(color(column, row), sprite.getRGB(0, 0) & 0xFFFFFF);
        assertEquals(color(column, row), sprite.getRGB(CELL_WIDTH - 1, CELL_HEIGHT - 1) & 0xFFFFFF);
    }

    @Test
    void countsColumnsAndRows() {
        SpriteSheet sheet = new SpriteSheet(sheet(), CELL_WIDTH, CELL_HEIGHT);

        assertEquals(COLUMNS, sheet.columns());
        assertEquals(ROWS, sheet.rows());
    }

    @Test
    void cutsTheSpriteAtACell() {
        SpriteSheet sheet = new SpriteSheet(sheet(), CELL_WIDTH, CELL_HEIGHT);

        assertCell(0, 0, sheet.sprite(0, 0));
        assertCell(2, 1, sheet.sprite(2, 1));
    }

    @Test
    void cutsAnimationFramesAlongARow() {
        SpriteSheet sheet = new SpriteSheet(sheet(), CELL_WIDTH, CELL_HEIGHT);

        BufferedImage[] frames = sheet.sprites(1, 1, 2);

        assertEquals(2, frames.length);
        assertCell(1, 1, frames[0]);
        assertCell(2, 1, frames[1]);
    }

    @Test
    void rejectsACellOutsideTheSheet() {
        SpriteSheet sheet = new SpriteSheet(sheet(), CELL_WIDTH, CELL_HEIGHT);

        assertThrows(IndexOutOfBoundsException.class, () -> sheet.sprite(COLUMNS, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> sheet.sprite(0, ROWS));
        assertThrows(IndexOutOfBoundsException.class, () -> sheet.sprite(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> sheet.sprites(2, 0, 2));
    }

    @Test
    void rejectsACellSizeThatDoesNotDivideTheSheet() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SpriteSheet(sheet(), CELL_WIDTH + 1, CELL_HEIGHT));
        assertThrows(IllegalArgumentException.class, () -> new SpriteSheet(sheet(), 0, 1));
    }
}
