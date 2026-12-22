package dev.licaza.ageofaliens.scenes;

import static dev.licaza.ageofaliens.configs.Colors.*;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_HEIGHT;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_WIDTH;
import static dev.licaza.ageofaliens.configs.MediaSource.*;
import static dev.licaza.ageofaliens.configs.UIPositions.Menu.*;

import dev.licaza.ageofaliens.main.Game;
import dev.licaza.ageofaliens.main.GameStates;
import dev.licaza.temanahuiani.engine.commons.api.SceneMethods;
import dev.licaza.temanahuiani.engine.commons.misc.ColorPalette;
import dev.licaza.temanahuiani.engine.tools.gui.TextButton;

import java.awt.*;
import java.util.Map;

import javax.sound.sampled.*;

public class Menu extends GameScene implements SceneMethods {
    private static final float BUTTON_FONT_SIZE = 50f;
    private static final float HEADER_FONT_SIZE = 80f;
    private static final float FOOTER_FONT_SIZE = 20f;

    private static final Clip hoverClip = Sounds.GetAudioClip("HOVER");
    private static final Clip clickClip = Sounds.GetAudioClip("CLICK");
    private static final Clip menuClip = Sounds.GetAudioClip("MENU");

    private static final Font headerFont = Fonts.GetHeaderFont();
    private static final Font baseFont = Fonts.GetBaseFont();

    // Set color palette
    private static final Color BG_COLOR = GetColorFromPalette(ColorPalette.BACKGROUND);
    private static final Color PRIMARY_COLOR = GetColorFromPalette(ColorPalette.PRIMARY);
    private static final Color ACCENT_COLOR = GetColorFromPalette(ColorPalette.ACCENT_ONE);
    private static final Color TEXT_COLOR = GetColorFromPalette(ColorPalette.TEXT);

    private static final Map<ColorPalette, Color> colorPalette = GetColorMap();

    private TextButton bPlaying, bEdit, bCredits, bQuit;

    public Menu(Game game) {
        super(game);

        initButtons();
    }

    @Override
    public void render(Graphics g) {
        menuClip.loop(Clip.LOOP_CONTINUOUSLY);

        // Draw background
        g.setColor(BG_COLOR);
        g.fillRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);

        drawHeader(g);
        drawButtons(g);
        drawFooter(g);
    }

    @Override
    public void mouseClicked(int x, int y) {
        if (bPlaying.getBounds().contains(x, y)) {
            clickClip.start();
            GameStates.setGameState(GameStates.PLAYING);
        }
        if (bEdit.getBounds().contains(x, y)) {
            clickClip.start();
            GameStates.setGameState(GameStates.EDIT);
        }
        if (bCredits.getBounds().contains(x, y)) {
            clickClip.start();
            GameStates.setGameState(GameStates.CREDITS);
        }
        if (bQuit.getBounds().contains(x, y)) {
            clickClip.start();
            System.exit(0);
        }
    }

    @Override
    public void mouseMoved(int x, int y) {
        bPlaying.setMouseOver(false);
        bEdit.setMouseOver(false);
        bCredits.setMouseOver(false);
        bQuit.setMouseOver(false);

        if (bPlaying.getBounds().contains(x, y)) {
            hoverClip.start();
            bPlaying.setMouseOver(true);
        } else if (bEdit.getBounds().contains(x, y)) {
            hoverClip.start();
            bEdit.setMouseOver(true);
        } else if (bCredits.getBounds().contains(x, y)) {
            hoverClip.start();
            bCredits.setMouseOver(true);
        } else if (bQuit.getBounds().contains(x, y)) {
            hoverClip.start();
            bQuit.setMouseOver(true);
        } else {
            // Rewind the clip so it plays from the start next time
            hoverClip.setFramePosition(0);
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (bPlaying.getBounds().contains(x, y)) {
            bPlaying.setMousePressed(true);
        }
        if (bEdit.getBounds().contains(x, y)) {
            bEdit.setMousePressed(true);
        }
        if (bCredits.getBounds().contains(x, y)) {
            bCredits.setMousePressed(true);
        }
        if (bQuit.getBounds().contains(x, y)) {
            bQuit.setMousePressed(true);
        }
    }

    @Override
    public void mouseReleased(int x, int y) {
        bPlaying.resetBooleans();
        bEdit.resetBooleans();
        bCredits.resetBooleans();
        bQuit.resetBooleans();

        // Rewind the clip so it plays from the start next time
        clickClip.setFramePosition(0);
    }

    @Override
    public void mouseDragged(int x, int y) {}

    private void initButtons() {
        int height, width, xPos, yPos, padding;
        height = GetValue("BTN_HEIGHT");
        width = GetValue("BTN_WIDTH");
        xPos = GetHeaderPoint().x();
        yPos = GetHeaderPoint().y();
        padding = GetValue("BTNS_PADDING");

        bPlaying = new TextButton("Play", xPos, yPos, width, height, colorPalette);
        bEdit =
                new TextButton(
                        "Edit", xPos, yPos + (height + padding), width, height, colorPalette);
        bCredits =
                new TextButton(
                        "Credits",
                        xPos,
                        yPos + 2 * (height + padding),
                        width,
                        height,
                        colorPalette);
        bQuit =
                new TextButton(
                        "Quit", xPos, yPos + 3 * (height + padding), width, height, colorPalette);
    }

    private void drawButtons(Graphics g) {
        g.setColor(PRIMARY_COLOR);
        g.setFont(baseFont.deriveFont(BUTTON_FONT_SIZE));

        bPlaying.draw(g);
        bEdit.draw(g);
        bCredits.draw(g);
        bQuit.draw(g);
    }

    private void drawHeader(Graphics g) {
        g.setFont(headerFont.deriveFont(HEADER_FONT_SIZE));
        g.setColor(TEXT_COLOR);

        String title = "Age of Aliens";
        int xPos = (LOGICAL_WIDTH - g.getFontMetrics().stringWidth(title)) / 2;

        g.drawString(title, xPos, 180);
    }

    private void drawFooter(Graphics g) {
        g.setColor(PRIMARY_COLOR);
        g.setFont(baseFont.deriveFont(FOOTER_FONT_SIZE));

        g.drawString("v0.0.1", 1200, 758);
    }
}
