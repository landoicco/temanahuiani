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

    public static GameStates gameState = MENU;

    public static void setGameState(GameStates state) {

        // Select background music to play...
        if (state == MENU) {
            playClip.stop();
            menuClip.start();
        }
        if (state == PLAYING) {
            menuClip.stop();
            playClip.start();
        }
        // Rewound so the next round starts its music from the beginning
        if (state == ROUND_END) {
            playClip.stop();
            playClip.setFramePosition(0);
        }

        gameState = state;
    }
}
