package dev.licaza.ageofaliens.main;

import static dev.licaza.ageofaliens.configs.MediaSource.*;

import javax.sound.sampled.Clip;

public enum GameStates {
    PLAYING,
    MENU,
    CREDITS,
    EDIT,
    ROUND_END;

    private static final Clip menuClip = Sounds.GetAudioClip("MENU");
    private static final Clip playClip = Sounds.GetAudioClip("PLAY");

    // Written by the game loop (endRound), read by the EDT (render, input)
    public static volatile GameStates gameState = MENU;

    public static void setGameState(GameStates state) {

        // Select background music to play...
        if (state == MENU) {
            playClip.stop();
            menuClip.start();
        }
        if (state == PLAYING) {
            menuClip.stop();
            playClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
        // Rewound so the next round starts its music from the beginning
        if (state == ROUND_END) {
            playClip.stop();
            playClip.setFramePosition(0);
        }

        gameState = state;
    }
}
