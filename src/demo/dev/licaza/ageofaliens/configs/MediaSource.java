package dev.licaza.ageofaliens.configs;

import dev.licaza.temanahuiani.engine.tools.helpers.ResourcesLoader;

import java.awt.Font;

import javax.sound.sampled.Clip;

public class MediaSource {
    public static final class Fonts {
        private static final Font HEADER_FONT =
                ResourcesLoader.Fonts.LoadFont(Assets.Open("caveat-brush.ttf"));
        private static final Font BASE_FONT =
                ResourcesLoader.Fonts.LoadFont(Assets.Open("patrick-hand.ttf"));

        public static final Font GetHeaderFont() {
            return HEADER_FONT;
        }

        public static final Font GetBaseFont() {
            return BASE_FONT;
        }
    }

    public static final class Sounds {
        private static final Clip HOVER = ResourcesLoader.Audio.LoadClip(Assets.Open("equip.wav"));
        private static final Clip CLICK =
                ResourcesLoader.Audio.LoadClip(Assets.Open("use-item.wav"));
        private static final Clip MENU = ResourcesLoader.Audio.LoadClip(Assets.Open("menu.wav"));
        private static final Clip PLAY = ResourcesLoader.Audio.LoadClip(Assets.Open("playing.wav"));
        private static final Clip MONEY = ResourcesLoader.Audio.LoadClip(Assets.Open("money.wav"));

        public static final Clip GetAudioClip(String s) {
            return switch (s) {
                case "HOVER" -> HOVER;
                case "CLICK" -> CLICK;
                case "MENU" -> MENU;
                case "PLAY" -> PLAY;
                case "MONEY" -> MONEY;
                default -> throw new IllegalArgumentException("Audio clip not defined!");
            };
        }
    }

    private MediaSource() {}
}
