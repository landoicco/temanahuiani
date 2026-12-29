package dev.licaza.temanahuiani.engine.tools.helpers;

import java.awt.image.BufferedImage;

/** A sheet of same-sized sprites laid out on a grid with no margin or spacing (D-012). */
public final class SpriteSheet {

    private final BufferedImage image;
    private final int cellWidth;
    private final int cellHeight;

    public SpriteSheet(BufferedImage image, int cellWidth, int cellHeight) {
        if (cellWidth <= 0 || cellHeight <= 0) {
            throw new IllegalArgumentException(
                    "Cell size must be positive: " + cellWidth + "x" + cellHeight);
        }
        // A size that doesn't divide the sheet means the wrong cell size for it
        if (image.getWidth() % cellWidth != 0 || image.getHeight() % cellHeight != 0) {
            throw new IllegalArgumentException(
                    "Cell size "
                            + cellWidth
                            + "x"
                            + cellHeight
                            + " doesn't divide the "
                            + image.getWidth()
                            + "x"
                            + image.getHeight()
                            + " sheet");
        }
        this.image = image;
        this.cellWidth = cellWidth;
        this.cellHeight = cellHeight;
    }

    public int columns() {
        return image.getWidth() / cellWidth;
    }

    public int rows() {
        return image.getHeight() / cellHeight;
    }

    /**
     * The sprite at the given cell, counted from 0 at the top left; it shares pixels with the
     * sheet.
     */
    public BufferedImage sprite(int column, int row) {
        if (column < 0 || column >= columns() || row < 0 || row >= rows()) {
            throw new IndexOutOfBoundsException(
                    "Cell ("
                            + column
                            + ", "
                            + row
                            + ") is outside the "
                            + columns()
                            + "x"
                            + rows()
                            + " sheet");
        }
        return image.getSubimage(column * cellWidth, row * cellHeight, cellWidth, cellHeight);
    }

    /** {@code count} sprites in a row, starting at the given cell: an animation's frames. */
    public BufferedImage[] sprites(int column, int row, int count) {
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = sprite(column + i, row);
        }
        return frames;
    }
}
