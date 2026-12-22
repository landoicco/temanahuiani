package dev.licaza.temanahuiani.engine.core.main;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.Optional;

class ViewportTest {

    @Test
    void windowOfTheLogicalSizeIsNotScaled() {
        Viewport viewport = new Viewport(640, 800, 640, 800);

        assertEquals(1.0, viewport.scale());
        assertEquals(0.0, viewport.offsetX());
        assertEquals(0.0, viewport.offsetY());
        assertEquals(Optional.of(new Point(10, 20)), viewport.toLogical(10, 20));
    }

    @Test
    void scaleFitsTheTighterSide() {
        // Twice as wide, but only 1.5 times as tall
        Viewport viewport = new Viewport(1280, 768, 2560, 1152);

        assertEquals(1.5, viewport.scale());
    }

    @Test
    void widerWindowCentersTheGameBetweenSideBars() {
        Viewport viewport = new Viewport(100, 50, 400, 100);

        assertEquals(2.0, viewport.scale());
        assertEquals(100.0, viewport.offsetX());
        assertEquals(0.0, viewport.offsetY());
    }

    @Test
    void tallerWindowCentersTheGameBetweenTopAndBottomBars() {
        Viewport viewport = new Viewport(100, 50, 200, 300);

        assertEquals(2.0, viewport.scale());
        assertEquals(0.0, viewport.offsetX());
        assertEquals(100.0, viewport.offsetY());
    }

    @Test
    void windowPointMapsBackToTheLogicalPoint() {
        Viewport viewport = new Viewport(100, 50, 400, 100);

        assertEquals(Optional.of(new Point(0, 0)), viewport.toLogical(100, 0));
        assertEquals(Optional.of(new Point(25, 10)), viewport.toLogical(150, 21));
        assertEquals(Optional.of(new Point(99, 49)), viewport.toLogical(299, 99));
    }

    @Test
    void pointsInTheBarsAreOutside() {
        Viewport viewport = new Viewport(100, 50, 400, 100);

        assertEquals(Optional.empty(), viewport.toLogical(99, 50));
        assertEquals(Optional.empty(), viewport.toLogical(300, 50));
    }

    @Test
    void smallerWindowScalesDown() {
        Viewport viewport = new Viewport(1280, 768, 640, 384);

        assertEquals(0.5, viewport.scale());
        assertEquals(Optional.of(new Point(1278, 766)), viewport.toLogical(639, 383));
    }
}
