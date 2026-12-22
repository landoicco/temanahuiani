package dev.licaza.temanahuiani.engine.commons.misc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class GridTest {

    @Test
    void mapSizeInPixelsIsTilesTimesTileSize() {
        Grid grid = new Grid(64, 20, 10);

        assertEquals(1280, grid.width());
        assertEquals(640, grid.height());
    }

    @Test
    void sizesMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Grid(0, 20, 10));
        assertThrows(IllegalArgumentException.class, () -> new Grid(64, -1, 10));
        assertThrows(IllegalArgumentException.class, () -> new Grid(64, 20, 0));
    }
}
