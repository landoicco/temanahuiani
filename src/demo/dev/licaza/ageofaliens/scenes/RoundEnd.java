package dev.licaza.ageofaliens.scenes;

import static dev.licaza.ageofaliens.configs.Colors.*;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_HEIGHT;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_WIDTH;
import static dev.licaza.ageofaliens.configs.MediaSource.*;
import static dev.licaza.ageofaliens.configs.UIPositions.RoundEnd.*;
import static dev.licaza.ageofaliens.main.GameStates.*;

import dev.licaza.ageofaliens.main.Game;
import dev.licaza.temanahuiani.engine.commons.api.SceneMethods;
import dev.licaza.temanahuiani.engine.commons.misc.ColorPalette;
import dev.licaza.temanahuiani.engine.tools.gui.TextButton;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import javax.sound.sampled.Clip;

/** The end of a round, won or lost, over the level's last frame. */
public class RoundEnd extends GameScene implements SceneMethods {
    private static final float TITLE_FONT_SIZE = 80f;
    private static final float BUTTON_FONT_SIZE = 40f;

    private static final Clip hoverClip = Sounds.GetAudioClip("HOVER");
    private static final Clip clickClip = Sounds.GetAudioClip("CLICK");

    private static final Font headerFont = Fonts.GetHeaderFont();
    private static final Font baseFont = Fonts.GetBaseFont();

    private static final Color TITLE_COLOR = GetColorFromPalette(ColorPalette.ACCENT_ONE);
    private static final Color TEXT_COLOR = GetColorFromPalette(ColorPalette.TEXT);
    private static final Color OVERLAY_COLOR =
            new Color(
                    TEXT_COLOR.getRed(),
                    TEXT_COLOR.getGreen(),
                    TEXT_COLOR.getBlue(),
                    GetValue("OVERLAY_ALPHA"));

    private TextButton bReplay, bMenu;
    private TextButton pressed; // The button the current press began on, if any
    private boolean won;

    public RoundEnd(Game game) {
        super(game);
        initButtons();
    }

    /** Sets the title before the scene is shown. */
    public void setWon(boolean won) {
        this.won = won;
    }

    @Override
    public void render(Graphics g) {
        game.getPlaying().drawFrame(g);

        g.setColor(OVERLAY_COLOR);
        g.fillRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);

        drawTitle(g);

        g.setFont(baseFont.deriveFont(BUTTON_FONT_SIZE));
        bReplay.draw(g);
        bMenu.draw(g);
    }

    @Override
    public void mouseClicked(int x, int y) {}

    @Override
    public void mouseMoved(int x, int y) {
        bReplay.setMouseOver(false);
        bMenu.setMouseOver(false);

        if (bReplay.getBounds().contains(x, y)) {
            hoverClip.start();
            bReplay.setMouseOver(true);
        } else if (bMenu.getBounds().contains(x, y)) {
            hoverClip.start();
            bMenu.setMouseOver(true);
        } else {
            // Rewind the clip so it plays from the start next time
            hoverClip.setFramePosition(0);
        }
    }

    @Override
    public void mousePressed(int x, int y) {
        if (bReplay.getBounds().contains(x, y)) pressed = bReplay;
        else if (bMenu.getBounds().contains(x, y)) pressed = bMenu;
        if (pressed != null) pressed.setMousePressed(true);
    }

    // On release, not click: a press begun in Playing must not end on a button here
    @Override
    public void mouseReleased(int x, int y) {
        if (pressed != null && pressed.getBounds().contains(x, y)) {
            clickClip.start();
            game.getPlaying().resetEverything();
            setGameState(pressed == bReplay ? PLAYING : MENU);
        }
        pressed = null;

        bReplay.resetBooleans();
        bMenu.resetBooleans();

        // Rewind the clip so it plays from the start next time
        clickClip.setFramePosition(0);
    }

    @Override
    public void mouseDragged(int x, int y) {}

    private void initButtons() {
        int width = GetValue("BTN_WIDTH"),
                height = GetValue("BTN_HEIGHT"),
                padding = GetValue("BTNS_PADDING");
        int x = (LOGICAL_WIDTH - width) / 2, y = GetValue("FIRST_BTN_Y");

        bReplay = new TextButton("Replay", x, y, width, height, GetColorMap());
        bMenu = new TextButton("Menu", x, y + height + padding, width, height, GetColorMap());
    }

    private void drawTitle(Graphics g) {
        g.setFont(headerFont.deriveFont(TITLE_FONT_SIZE));
        g.setColor(TITLE_COLOR);

        String title = won ? "YOU WIN" : "GAME OVER";
        int x = (LOGICAL_WIDTH - g.getFontMetrics().stringWidth(title)) / 2;

        g.drawString(title, x, GetValue("TITLE_Y"));
    }
}
