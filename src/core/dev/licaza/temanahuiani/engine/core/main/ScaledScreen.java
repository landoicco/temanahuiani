package dev.licaza.temanahuiani.engine.core.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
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
        this.frame = new BufferedImage(logicalWidth, logicalHeight, BufferedImage.TYPE_INT_RGB);

        setPreferredSize(new Dimension(logicalWidth, logicalHeight));
        // Color of the bars around the game when the window's aspect ratio differs
        setBackground(Color.BLACK);
    }

    // The game is drawn here at its logical size, then scaled to the window in one
    // go: scaling each sprite instead leaves gaps between tiles at fractional scales
    private final BufferedImage frame;

    @Override
    protected final void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D frameGraphics = frame.createGraphics();
        try {
            frameGraphics.setColor(getBackground());
            frameGraphics.fillRect(0, 0, logicalWidth, logicalHeight);
            render(frameGraphics);
        } finally {
            frameGraphics.dispose();
        }

        Viewport viewport = viewport();
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(
                    frame,
                    (int) Math.round(viewport.offsetX()),
                    (int) Math.round(viewport.offsetY()),
                    (int) Math.round(logicalWidth * viewport.scale()),
                    (int) Math.round(logicalHeight * viewport.scale()),
                    null);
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
