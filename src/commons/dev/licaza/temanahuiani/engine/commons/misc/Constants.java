package dev.licaza.temanahuiani.engine.commons.misc;

/** Bundle of all constants needed for other engine modules */
public class Constants {
    public static final class Directions {
        public static final int LEFT = 0;
        public static final int UP = 1;
        public static final int RIGHT = 2;
        public static final int DOWN = 3;
    }

    /** Tile ids; only ROAD is walkable (D-005). */
    public static final class Tiles {
        public static final int ROAD_TILE = 2;

        public static final int WATER = 0;
        public static final int GRASS = 1;
        public static final int ROAD = 2;
    }

    public static class Enemies {
        public static final int ORC = 0;
        public static final int BAT = 1;
        public static final int KNIGHT = 2;
        public static final int WOLF = 3;
    }
}
