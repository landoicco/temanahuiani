package dev.licaza.ageofaliens.configs;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Picks the edges a ground cell takes from its neighbors, so levels only store one terrain per cell
 * (D-021). A terrain spills a lip into each neighbor that ranks below it; a cell draws its own flat
 * fill, then every lip its neighbors call for.
 */
public final class TerrainEdges {

    private TerrainEdges() {}

    /** The terrains with edges, ranked bottom to top: each spills over the ones before it. */
    public enum Terrain {
        STONE,
        DIRT,
        SAND,
        GRASS
    }

    /** The side or corner of a cell a lip comes in from. */
    public enum Edge {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT,
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT
    }

    /** A lip of terrain {@code over} coming in from {@code edge}. */
    public record Lip(Terrain over, Edge edge) {}

    /**
     * The lips for the cell at (x, y), lowest terrain first, the order to draw them in. A corner
     * lip only comes in when neither side next to it already brings that terrain. Cells and
     * neighbors with no terrain (water) take and give no lips.
     */
    public static List<Lip> LipsAt(int[][] ground, int x, int y, IntFunction<Terrain> terrainOf) {
        List<Lip> lips = new ArrayList<>();
        Terrain base = at(ground, x, y, terrainOf);
        if (base == null) {
            return lips;
        }
        Terrain[] terrains = Terrain.values();
        for (int i = base.ordinal() + 1; i < terrains.length; i++) {
            Terrain over = terrains[i];
            boolean top = at(ground, x, y - 1, terrainOf) == over;
            boolean bottom = at(ground, x, y + 1, terrainOf) == over;
            boolean left = at(ground, x - 1, y, terrainOf) == over;
            boolean right = at(ground, x + 1, y, terrainOf) == over;
            addIf(lips, top, over, Edge.TOP);
            addIf(lips, bottom, over, Edge.BOTTOM);
            addIf(lips, left, over, Edge.LEFT);
            addIf(lips, right, over, Edge.RIGHT);
            addIf(
                    lips,
                    corner(ground, x - 1, y - 1, over, top, left, terrainOf),
                    over,
                    Edge.TOP_LEFT);
            addIf(
                    lips,
                    corner(ground, x + 1, y - 1, over, top, right, terrainOf),
                    over,
                    Edge.TOP_RIGHT);
            addIf(
                    lips,
                    corner(ground, x - 1, y + 1, over, bottom, left, terrainOf),
                    over,
                    Edge.BOTTOM_LEFT);
            addIf(
                    lips,
                    corner(ground, x + 1, y + 1, over, bottom, right, terrainOf),
                    over,
                    Edge.BOTTOM_RIGHT);
        }
        return lips;
    }

    private static boolean corner(
            int[][] ground,
            int x,
            int y,
            Terrain over,
            boolean side,
            boolean otherSide,
            IntFunction<Terrain> terrainOf) {
        return !side && !otherSide && at(ground, x, y, terrainOf) == over;
    }

    private static void addIf(List<Lip> lips, boolean condition, Terrain over, Edge edge) {
        if (condition) {
            lips.add(new Lip(over, edge));
        }
    }

    private static Terrain at(int[][] ground, int x, int y, IntFunction<Terrain> terrainOf) {
        if (y < 0 || y >= ground.length || x < 0 || x >= ground[y].length) {
            return null;
        }
        return terrainOf.apply(ground[y][x]);
    }
}
