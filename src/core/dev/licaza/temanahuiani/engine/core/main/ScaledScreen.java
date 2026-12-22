package dev.licaza.temanahuiani.engine.core.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.Optional;

import javax.swing.JPanel;

/**
 * Panel the game draws on at its logical size, scaled to fit the window (ADR 0009). Mouse
 * coordinates go through {@link #toLogical} so scenes only see logical ones.
 */
public abstract class ScaledScreen extends JPanel {

    private final int logicalWidth, logicalHeight;

    protected ScaledScreen(int logicalWidth, int logicalHeight) {
        this.logicalWidth = logicalWidth;
        this.logicalHeight = logicalHeight;

        setPreferredSize(new Dimension(logicalWidth, logicalHeight));
        // Color of the bars around the game when the window's aspect ratio differs
        setBackground(Color.BLACK);
    }

    @Override
    protected final void paintComponent(Graphics g) {
        super.paintComponent(g);

        Viewport viewport = viewport();
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.translate(viewport.offsetX(), viewport.offsetY());
            g2d.scale(viewport.scale(), viewport.scale());
            g2d.clipRect(0, 0, logicalWidth, logicalHeight);
            render(g2d);
        } finally {
            g2d.dispose();
        }
    }

    public Optional<Point> toLogical(int x, int y) {
        return viewport().toLogical(x, y);
    }

    /** Draws the game in logical coordinates. */
    protected abstract void render(Graphics2D g);

    private Viewport viewport() {
        return new Viewport(logicalWidth, logicalHeight, getWidth(), getHeight());
    }
}
