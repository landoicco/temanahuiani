package dev.licaza.temanahuiani.engine.tools.helpers;

import java.awt.*;
import java.awt.image.*;
import java.io.*;

import javax.imageio.ImageIO;
import javax.sound.sampled.*;

/** Loads a game's assets from streams the game opens itself (ADR 0012); each closes its stream. */
public class ResourcesLoader {

    private ResourcesLoader() {} // No instance should exist

    public static final class Audio {
        public static Clip LoadClip(InputStream source) {
            Clip clip = null;

            try (InputStream is = source;
                    AudioInputStream audioIn =
                            AudioSystem.getAudioInputStream(new BufferedInputStream(is))) {
                clip = AudioSystem.getClip();
                clip.open(audioIn);
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            return clip;
        }
    }

    public static final class Fonts {
        public static Font LoadFont(InputStream source) {
            Font font = null;

            try (InputStream is = source) {
                font = Font.createFont(Font.TRUETYPE_FONT, is);
            } catch (IOException | FontFormatException e) {
                e.printStackTrace();
            }

            return font;
        }
    }

    public static final class Sprites {
        public static BufferedImage LoadSprite(InputStream source) {
            BufferedImage img = null;
            try (InputStream is = source) {
                img = ImageIO.read(is);
            } catch (IOException e) {
                e.printStackTrace();
            }

            return img;
        }
    }
}
