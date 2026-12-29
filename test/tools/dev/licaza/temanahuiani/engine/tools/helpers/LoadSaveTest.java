package dev.licaza.temanahuiani.engine.tools.helpers;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class LoadSaveTest {

    // Not square, so swapped rows and columns show up
    private static final int COLUMNS = 5;
    private static final int ROWS = 3;

    // LoadSave appends ".txt" to the level name, so names are paths without it
    @TempDir Path dir;

    private String levelName() {
        return dir.resolve("level").toString();
    }

    private Path levelFile() {
        return dir.resolve("level.txt");
    }

    @Test
    void newLevelHasGivenGroundNoRoadAndZeroPathPoints() {
        int[][] tiles = new int[ROWS][COLUMNS];
        tiles[0][1] = 1;
        tiles[2][4] = 2;

        LoadSave.CreateLevel(levelName(), tiles);

        assertArrayEquals(tiles, LoadSave.GetLevelData(levelName()));
        assertArrayEquals(new int[ROWS][COLUMNS], LoadSave.GetLevelRoads(levelName()));
        assertEquals(
                List.of(new PathPoint(0, 0), new PathPoint(0, 0)),
                LoadSave.GetLevelPathPoints(levelName()));
    }

    @Test
    void levelFileStartsWithVersionColumnsAndRows() throws IOException {
        LoadSave.CreateLevel(levelName(), new int[ROWS][COLUMNS]);

        List<String> lines = Files.readAllLines(levelFile());
        assertEquals(
                List.of("2", String.valueOf(COLUMNS), String.valueOf(ROWS)), lines.subList(0, 3));
        assertEquals(3 + 2 * COLUMNS * ROWS + 4, lines.size());
    }

    @Test
    void createLevelKeepsAnExistingLevel() {
        LoadSave.CreateLevel(levelName(), new int[ROWS][COLUMNS]);

        int[][] otherTiles = new int[ROWS][COLUMNS];
        otherTiles[0][0] = 7;
        LoadSave.CreateLevel(levelName(), otherTiles);

        assertEquals(0, LoadSave.GetLevelData(levelName())[0][0]);
    }

    @Test
    void savedLevelIsLoadedBack() {
        LoadSave.CreateLevel(levelName(), new int[ROWS][COLUMNS]);

        int[][] tiles = new int[ROWS][COLUMNS];
        tiles[1][3] = 2;
        tiles[ROWS - 1][COLUMNS - 1] = 1;
        int[][] roads = new int[ROWS][COLUMNS];
        roads[1][0] = 1;
        roads[1][1] = 1;
        PathPoint start = new PathPoint(1, 2);
        PathPoint end = new PathPoint(4, 0);

        LoadSave.SaveLevel(levelName(), tiles, roads, start, end);

        assertArrayEquals(tiles, LoadSave.GetLevelData(levelName()));
        assertArrayEquals(roads, LoadSave.GetLevelRoads(levelName()));
        assertEquals(List.of(start, end), LoadSave.GetLevelPathPoints(levelName()));
    }

    @Test
    void missingLevelReturnsNull() {
        assertNull(LoadSave.GetLevelData(levelName()));
        assertNull(LoadSave.GetLevelRoads(levelName()));
        assertNull(LoadSave.GetLevelPathPoints(levelName()));
    }

    @Test
    void levelInTheOldFormatIsRejected() throws IOException {
        // 20x20 tile ids and the path points, with no size first
        Files.write(levelFile(), Collections.nCopies(404, "0"));

        assertThrows(IllegalStateException.class, () -> LoadSave.GetLevelData(levelName()));
        assertThrows(IllegalStateException.class, () -> LoadSave.GetLevelPathPoints(levelName()));
    }

    @Test
    void levelWithoutAVersionIsRejected() throws IOException {
        // ADR 0009's format: the size, the tile ids and the path points
        List<String> lines =
                new ArrayList<>(List.of(String.valueOf(COLUMNS), String.valueOf(ROWS)));
        lines.addAll(Collections.nCopies(COLUMNS * ROWS + 4, "0"));
        Files.write(levelFile(), lines);

        assertThrows(IllegalStateException.class, () -> LoadSave.GetLevelData(levelName()));
        assertThrows(IllegalStateException.class, () -> LoadSave.GetLevelRoads(levelName()));
    }
}
