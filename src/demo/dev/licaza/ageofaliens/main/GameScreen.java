package dev.licaza.ageofaliens.main;

import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_HEIGHT;
import static dev.licaza.ageofaliens.configs.Constants.LOGICAL_WIDTH;

import dev.licaza.ageofaliens.inputs.*;
import dev.licaza.temanahuiani.engine.core.main.ScaledScreen;

import java.awt.Graphics2D;

public class GameScreen extends ScaledScreen {
    private Game game;
    private MyMouseListener mouseListener;
    private KeyboardListener keyboardListener;

    public GameScreen(Game game) {
        super(LOGICAL_WIDTH, LOGICAL_HEIGHT);
        this.game = game;
    }

    @Override
    protected void render(Graphics2D g) {
        game.getRender().render(g);
    }

    public void initInputs() {
        mouseListener = new MyMouseListener(game, this::toLogical);
        keyboardListener = new KeyboardListener(game);

        addMouseListener(mouseListener);
        addMouseMotionListener(mouseListener);
        addKeyListener(keyboardListener);

        requestFocus();
    }
}
