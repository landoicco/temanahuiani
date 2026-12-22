package dev.licaza.ageofaliens.inputs;

import dev.licaza.ageofaliens.main.Game;
import dev.licaza.ageofaliens.main.GameStates;
import dev.licaza.temanahuiani.engine.commons.api.SceneMethods;

import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.Optional;
import java.util.function.BiFunction;

/** Forwards mouse events to the current scene in logical coordinates (ADR 0009). */
public class MyMouseListener implements MouseListener, MouseMotionListener {

    private interface SceneEvent {
        void send(SceneMethods scene, int x, int y);
    }

    private final Game game;
    private final BiFunction<Integer, Integer, Optional<Point>> toLogical;

    public MyMouseListener(Game game, BiFunction<Integer, Integer, Optional<Point>> toLogical) {
        this.game = game;
        this.toLogical = toLogical;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) forward(e, SceneMethods::mouseClicked);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        forward(e, SceneMethods::mousePressed);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        forward(e, SceneMethods::mouseMoved);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        forward(e, SceneMethods::mouseReleased);
    }

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {
        forward(e, SceneMethods::mouseDragged);
    }

    // Events in the bars around the game are dropped: scenes would read them
    // as positions off the map
    private void forward(MouseEvent e, SceneEvent event) {
        toLogical.apply(e.getX(), e.getY()).ifPresent(p -> event.send(currentScene(), p.x, p.y));
    }

    private SceneMethods currentScene() {
        return switch (GameStates.gameState) {
            case MENU -> game.getMenu();
            case PLAYING -> game.getPlaying();
            case CREDITS -> game.getCredits();
            case EDIT -> game.getEditing();
            case GAME_OVER -> game.getGameOver();
        };
    }
}
