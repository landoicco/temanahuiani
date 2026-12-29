package dev.licaza.temanahuiani.engine.commons.misc;

/** Size of the game's square tiles in pixels, and of its map in tiles (ADR 0009). */
public record Grid(int tileSize, int columns, int rows) {

    public Grid {
        if (tileSize <= 0 || columns <= 0 || rows <= 0) {
            throw new IllegalArgumentException(
                    "Grid sizes must be positive: " + tileSize + ", " + columns + ", " + rows);
        }
    }

    /** Map width in pixels. */
    public int width() {
        return columns * tileSize;
    }

    /** Map height in pixels. */
    public int height() {
        return rows * tileSize;
    }
}
