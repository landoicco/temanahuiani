package dev.licaza.ageofaliens.configs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.licaza.ageofaliens.configs.RoadPieces.Piece;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

import org.junit.jupiter.api.Test;

class RoadPiecesTest {

    private static final int R = 1; // Road
    private static final int _0 = 0; // No road

    // A road from the left edge, turning down and then right to the right edge
    private static final int[][] ROADS = {
        {_0, _0, _0, _0},
        {R, R, _0, _0},
        {_0, R, R, R},
        {_0, _0, _0, _0},
    };
    private static final PathPoint START = new PathPoint(0, 1);
    private static final PathPoint END = new PathPoint(3, 2);

    private static Piece at(int x, int y) {
        return RoadPieces.PieceAt(ROADS, x, y, START, END);
    }

    @Test
    void cornersJoinTheirTwoNeighbors() {
        assertEquals(Piece.LEFT_BOTTOM, at(1, 1));
        assertEquals(Piece.RIGHT_TOP, at(1, 2));
    }

    @Test
    void straightPiecesFollowTheRoad() {
        assertEquals(Piece.HORIZONTAL, at(2, 2));

        int[][] column = {{_0, R, _0}, {_0, R, _0}, {_0, R, _0}};
        assertEquals(Piece.VERTICAL, RoadPieces.PieceAt(column, 1, 1, null, null));
    }

    @Test
    void roadEndsRunOffTheMapEdge() {
        assertEquals(Piece.HORIZONTAL, at(0, 1));
        assertEquals(Piece.HORIZONTAL, at(3, 2));
    }

    @Test
    void otherCellsOnTheEdgeDontJoinIt() {
        int[][] corner = {{R, R}, {R, _0}};
        assertEquals(Piece.BOTTOM_RIGHT, RoadPieces.PieceAt(corner, 0, 0, null, null));
    }

    @Test
    void crossingsGetAStraightPiece() {
        int[][] crossing = {{_0, R, _0}, {R, R, R}, {_0, R, _0}};
        assertEquals(Piece.HORIZONTAL, RoadPieces.PieceAt(crossing, 1, 1, null, null));
    }
}
