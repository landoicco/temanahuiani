package dev.licaza.ageofaliens.configs;

import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

/**
 * Picks the Map Pack road piece for a road cell from its road neighbors, so levels only store where
 * the road is (ADR 0010).
 */
public final class RoadPieces {

    private RoadPieces() {}

    /** The pieces, named like the cells in {@link SheetCells.MapPack}. */
    public enum Piece {
        HORIZONTAL,
        VERTICAL,
        BOTTOM_RIGHT,
        LEFT_BOTTOM,
        TOP_LEFT,
        RIGHT_TOP
    }

    /**
     * The piece for the road cell at (x, y). The landing point and the flag also join the map edge
     * they sit on, so the road runs off the map there. Crossings, forks and dead ends have no piece
     * yet: they get the closest straight one until the tile system draws them (D-004).
     */
    public static Piece PieceAt(int[][] roads, int x, int y, PathPoint start, PathPoint end) {
        boolean edgeJoins = isAt(start, x, y) || isAt(end, x, y);
        boolean left = joins(roads, x - 1, y, edgeJoins);
        boolean right = joins(roads, x + 1, y, edgeJoins);
        boolean up = joins(roads, x, y - 1, edgeJoins);
        boolean down = joins(roads, x, y + 1, edgeJoins);

        int sides = count(left) + count(right) + count(up) + count(down);
        if (sides == 2) {
            if (right && down) return Piece.BOTTOM_RIGHT;
            if (left && down) return Piece.LEFT_BOTTOM;
            if (up && left) return Piece.TOP_LEFT;
            if (right && up) return Piece.RIGHT_TOP;
        }
        if (left && right) return Piece.HORIZONTAL;
        if (up || down) return Piece.VERTICAL;
        return Piece.HORIZONTAL;
    }

    // A neighbor joins if it's road; off the map, only if the cell is an end of the road
    private static boolean joins(int[][] roads, int x, int y, boolean edgeJoins) {
        boolean inside = y >= 0 && y < roads.length && x >= 0 && x < roads[0].length;
        return inside ? roads[y][x] != 0 : edgeJoins;
    }

    private static boolean isAt(PathPoint point, int x, int y) {
        return point != null && point.xCord() == x && point.yCord() == y;
    }

    private static int count(boolean side) {
        return side ? 1 : 0;
    }
}
