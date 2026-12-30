package dev.licaza.ageofaliens.configs;

import java.io.InputStream;

/** Opens the game's assets from its own module, to hand them to the engine (ADR 0012). */
public final class Assets {

    // Where the build puts src/demo/res in the jar
    private static final String ROOT = "/dev/licaza/ageofaliens/res/";

    private Assets() {}

    public static InputStream Open(String name) {
        InputStream is = Assets.class.getResourceAsStream(ROOT + name);
        if (is == null) throw new IllegalStateException("Asset not found: " + name);
        return is;
    }
}
