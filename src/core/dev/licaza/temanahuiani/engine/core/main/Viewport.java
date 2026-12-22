package dev.licaza.temanahuiani.engine.core.main;

import java.awt.Point;
import java.util.Optional;

/**
 * Fits the game's fixed logical size into a window of any size, keeping its aspect ratio and
 * centering it (ADR 0009).
 */
public record Viewport(int logicalWidth, int logicalHeight, int windowWidth, int windowHeight) {

    public double scale() {
        return Math.min((double) windowWidth / logicalWidth, (double) windowHeight / logicalHeight);
    }

    public double offsetX() {
        return (windowWidth - logicalWidth * scale()) / 2;
    }

    public double offsetY() {
        return (windowHeight - logicalHeight * scale()) / 2;
    }

    /** The logical point under a window point, empty in the bars around the game. */
    public Optional<Point> toLogical(int x, int y) {
        int logicalX = (int) Math.floor((x - offsetX()) / scale());
        int logicalY = (int) Math.floor((y - offsetY()) / scale());
        boolean inside =
                logicalX >= 0
                        && logicalX < logicalWidth
                        && logicalY >= 0
                        && logicalY < logicalHeight;

        return inside ? Optional.of(new Point(logicalX, logicalY)) : Optional.empty();
    }
}
