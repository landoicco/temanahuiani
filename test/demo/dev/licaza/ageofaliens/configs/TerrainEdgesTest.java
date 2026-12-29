package dev.licaza.ageofaliens.configs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.licaza.ageofaliens.configs.TerrainEdges.Edge;
import dev.licaza.ageofaliens.configs.TerrainEdges.Lip;
import dev.licaza.ageofaliens.configs.TerrainEdges.Terrain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntFunction;

class TerrainEdgesTest {

    private static final int G = 0; // Grass
    private static final int W = 1; // Water
    private static final int D = 2; // Dirt
    private static final int S = 3; // Stone
    private static final int A = 4; // Sand

    private static final IntFunction<Terrain> TERRAIN_OF =
            id ->
                    switch (id) {
                        case G -> Terrain.GRASS;
                        case D -> Terrain.DIRT;
                        case S -> Terrain.STONE;
                        case A -> Terrain.SAND;
                        default -> null;
                    };

    private static List<Lip> at(int[][] ground, int x, int y) {
        return TerrainEdges.LipsAt(ground, x, y, TERRAIN_OF);
    }

    // One grass cell in the middle of dirt
    private static final int[][] ISLAND = {
        {D, D, D},
        {D, G, D},
        {D, D, D},
    };

    @Test
    void sidesTakeALipFromTheirNeighbor() {
        assertEquals(List.of(new Lip(Terrain.GRASS, Edge.BOTTOM)), at(ISLAND, 1, 0));
        assertEquals(List.of(new Lip(Terrain.GRASS, Edge.LEFT)), at(ISLAND, 2, 1));
    }

    @Test
    void cornersTakeALipFromTheirDiagonal() {
        assertEquals(List.of(new Lip(Terrain.GRASS, Edge.BOTTOM_RIGHT)), at(ISLAND, 0, 0));
        assertEquals(List.of(new Lip(Terrain.GRASS, Edge.TOP_LEFT)), at(ISLAND, 2, 2));
    }

    @Test
    void theTopTerrainTakesNoLips() {
        assertTrue(at(ISLAND, 1, 1).isEmpty());
    }

    @Test
    void aCornerLipIsLeftOutWhenASideBringsTheSameTerrain() {
        // The dirt cell inside the L has grass above, to its left and on the diagonal
        int[][] concave = {
            {G, G},
            {G, D},
        };
        assertEquals(
                List.of(new Lip(Terrain.GRASS, Edge.TOP), new Lip(Terrain.GRASS, Edge.LEFT)),
                at(concave, 1, 1));
    }

    @Test
    void lipsComeLowestTerrainFirst() {
        int[][] ground = {{A, S, G}};
        assertEquals(
                List.of(new Lip(Terrain.SAND, Edge.LEFT), new Lip(Terrain.GRASS, Edge.RIGHT)),
                at(ground, 1, 0));
    }

    @Test
    void waterTakesAndGivesNoLips() {
        int[][] ground = {{G, W, D}};
        assertTrue(at(ground, 1, 0).isEmpty());
        assertTrue(at(ground, 2, 0).isEmpty());
    }

    @Test
    void theMapEdgeGivesNoLips() {
        int[][] ground = {{D}};
        assertTrue(at(ground, 0, 0).isEmpty());
    }
}
