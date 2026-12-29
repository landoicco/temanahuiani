package dev.licaza.ageofaliens.configs;

import dev.licaza.ageofaliens.configs.TerrainEdges.Edge;
import dev.licaza.ageofaliens.configs.TerrainEdges.Terrain;
import dev.licaza.temanahuiani.engine.tools.helpers.ResourcesLoader;
import dev.licaza.temanahuiani.engine.tools.helpers.SpriteSheet;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * The sprites the game design uses, by cell in the Kenney sheets (D-012). Named for what they show;
 * which tower or level uses each one is decided where it's used. Each sheet's cell size is in
 * D-012.
 */
public final class SheetCells {

    private SheetCells() {}

    /** A sprite's position in a sheet, counted from 0. */
    public record Cell(int column, int row) {}

    private static SpriteSheet load(String file, int cellWidth, int cellHeight) {
        return new SpriteSheet(
                ResourcesLoader.Sprites.LoadSpriteFromFile(new File(file)), cellWidth, cellHeight);
    }

    /**
     * Kenney's Tower Defense (top-down): terrain, towers and projectiles. Each terrain's fill is
     * the flat background of its transitions, not the textured cells at (19..22, 6), so edges meet
     * it without a seam (D-021).
     */
    public static final class TowerDefense {
        public static final String FILE = "towerDefense_tilesheet.png";

        public static final Cell GRASS = new Cell(4, 5);
        public static final Cell DIRT = new Cell(4, 2);
        public static final Cell STONE = new Cell(4, 11);
        public static final Cell SAND = new Cell(4, 8);

        public static final List<Cell> TOWER_BASES =
                List.of(new Cell(19, 7), new Cell(20, 7), new Cell(21, 7), new Cell(22, 7));

        public static final Cell TURRET_TWIN_GUN = new Cell(19, 8);
        public static final Cell TURRET_ROCKET_POD = new Cell(20, 8);
        public static final Cell TURRET_TWO_ROCKETS = new Cell(21, 8);
        public static final Cell TURRET_ONE_ROCKET = new Cell(22, 8);
        public static final Cell TURRET_CANNON = new Cell(19, 9);
        public static final Cell TURRET_TWO_ROCKETS_EMPTY = new Cell(21, 9);
        public static final Cell TURRET_ONE_ROCKET_EMPTY = new Cell(22, 9);

        public static final Cell ROCKET_SMALL = new Cell(21, 10);
        public static final Cell ROCKET_LARGE = new Cell(22, 10);
        public static final List<Cell> BALLS =
                List.of(new Cell(19, 11), new Cell(20, 11), new Cell(21, 11), new Cell(22, 11));
        public static final List<Cell> FLAMES =
                List.of(new Cell(19, 12), new Cell(20, 12), new Cell(21, 12), new Cell(22, 12));
        public static final List<Cell> SMOKE =
                List.of(new Cell(19, 0), new Cell(20, 0), new Cell(21, 0));

        /**
         * The transitions come in bands of three rows, one per background terrain. Each band holds
         * three blocks of 5×3 cells, one per terrain drawn over it: a 3×3 island whose outer cells
         * are the lips, an inner-corner circle and a dot (both unused), and the flat background at
         * (4, 2) of the block.
         */
        static final Map<Terrain, Integer> BAND_ROWS =
                Map.of(Terrain.DIRT, 0, Terrain.GRASS, 3, Terrain.SAND, 6, Terrain.STONE, 9);

        static final Map<Terrain, List<Terrain>> BAND_BLOCKS =
                Map.of(
                        Terrain.DIRT, List.of(Terrain.GRASS, Terrain.SAND, Terrain.STONE),
                        Terrain.GRASS, List.of(Terrain.DIRT, Terrain.SAND, Terrain.STONE),
                        Terrain.SAND, List.of(Terrain.GRASS, Terrain.DIRT, Terrain.STONE),
                        Terrain.STONE, List.of(Terrain.GRASS, Terrain.DIRT, Terrain.SAND));

        /** Where each lip sits in its block's 3×3 island: across from the edge it comes in from. */
        static final Map<Edge, Cell> LIP_OFFSETS =
                Map.of(
                        Edge.TOP, new Cell(1, 2),
                        Edge.BOTTOM, new Cell(1, 0),
                        Edge.LEFT, new Cell(2, 1),
                        Edge.RIGHT, new Cell(0, 1),
                        Edge.TOP_LEFT, new Cell(2, 2),
                        Edge.TOP_RIGHT, new Cell(0, 2),
                        Edge.BOTTOM_LEFT, new Cell(2, 0),
                        Edge.BOTTOM_RIGHT, new Cell(0, 0));

        private TowerDefense() {}

        public static SpriteSheet load() {
            return SheetCells.load(FILE, 64, 64);
        }

        /** The lip of {@code over} coming into a {@code base} cell from {@code edge}. */
        public static Cell Lip(Terrain base, Terrain over, Edge edge) {
            Cell block = block(base, over);
            Cell offset = LIP_OFFSETS.get(edge);
            return new Cell(block.column() + offset.column(), block.row() + offset.row());
        }

        /** The flat background of the block {@link #Lip} takes {@code over}'s lips from. */
        public static Cell LipBackground(Terrain base, Terrain over) {
            Cell block = block(base, over);
            return new Cell(block.column() + 4, block.row() + 2);
        }

        private static Cell block(Terrain base, Terrain over) {
            int index = BAND_BLOCKS.get(base).indexOf(over);
            if (index < 0) {
                throw new IllegalArgumentException(over + " has no lips over " + base);
            }
            return new Cell(index * 5, BAND_ROWS.get(base));
        }
    }

    /**
     * Kenney's Map Pack: water and one-tile roads, which the Tower Defense pack lacks. Road pieces
     * have transparent backgrounds, to draw over terrain (D-015).
     */
    public static final class MapPack {
        public static final String FILE = "mapPack_tilesheet.png";

        public static final List<Cell> WATER =
                List.of(new Cell(16, 10), new Cell(15, 11), new Cell(16, 11));

        public static final Cell ROAD_HORIZONTAL = new Cell(6, 8);
        public static final Cell ROAD_VERTICAL = new Cell(5, 8);

        // Rounded corners, named for the two sides they join
        public static final Cell ROAD_BOTTOM_RIGHT = new Cell(0, 8);
        public static final Cell ROAD_LEFT_BOTTOM = new Cell(1, 8);
        public static final Cell ROAD_TOP_LEFT = new Cell(1, 9);
        public static final Cell ROAD_RIGHT_TOP = new Cell(0, 9);

        private MapPack() {}

        public static SpriteSheet load() {
            return SheetCells.load(FILE, 64, 64);
        }
    }

    /** Kenney's Platformer Pack Remastered, players sheet: one alien per helmet color. */
    public enum Alien {
        BEIGE(c(0, 1), c(0, 0), c(0, 7), c(1, 2), c(1, 1), c(0, 6)),
        BLUE(c(5, 5), c(5, 4), c(6, 3), c(3, 3), c(6, 5), c(6, 2)),
        GREEN(c(4, 2), c(4, 1), c(5, 0), c(5, 3), c(5, 2), c(4, 7)),
        PINK(c(2, 7), c(2, 6), c(3, 5), c(4, 0), c(3, 7), c(3, 4)),
        YELLOW(c(1, 4), c(1, 3), c(2, 2), c(2, 5), c(2, 4), c(2, 1));

        public static final String FILE = "spritesheet_players.png";

        /**
         * Facing the viewer, turned slightly right, legs moving: the pack has no side view (D-018).
         */
        public final List<Cell> walk;

        /** Standing, facing the viewer. */
        public final Cell front;

        /** The pack's climbing pose, the only one seen from the back. */
        public final List<Cell> back;

        public final Cell hit;

        Alien(Cell walk1, Cell walk2, Cell front, Cell back1, Cell back2, Cell hit) {
            this.walk = List.of(walk1, walk2);
            this.front = front;
            this.back = List.of(back1, back2);
            this.hit = hit;
        }

        public static SpriteSheet load() {
            return SheetCells.load(FILE, 128, 256);
        }
    }

    /**
     * Kenney's Platformer Pack Remastered, items sheet: coins. The flags on this sheet are in
     * {@link Flag}.
     */
    public static final class Items {
        public static final String FILE = "spritesheet_items.png";

        public static final Cell COIN_BRONZE = new Cell(3, 0);
        public static final Cell COIN_SILVER = new Cell(2, 2);
        public static final Cell COIN_GOLD = new Cell(5, 3);

        private Items() {}

        public static SpriteSheet load() {
            return SheetCells.load(FILE, 128, 128);
        }
    }

    /** Flags from the items sheet: two frames waving and one fallen. */
    public enum Flag {
        BLUE(c(2, 0), c(1, 3), c(2, 1)),
        GREEN(c(1, 1), c(1, 0), c(1, 2)),
        RED(c(0, 2), c(0, 1), c(0, 3)),
        YELLOW(c(2, 3), c(5, 2), c(0, 0));

        public final List<Cell> waving;
        public final Cell down;

        Flag(Cell wave1, Cell wave2, Cell down) {
            this.waving = List.of(wave1, wave2);
            this.down = down;
        }
    }

    /** Kenney's Platformer Pack Remastered, HUD sheet: coins and hearts. */
    public static final class Hud {
        public static final String FILE = "spritesheet_hud.png";

        public static final Cell COIN = new Cell(0, 4);
        public static final Cell HEART_FULL = new Cell(0, 2);
        public static final Cell HEART_HALF = new Cell(0, 1);
        public static final Cell HEART_EMPTY = new Cell(0, 3);

        private Hud() {}

        public static SpriteSheet load() {
            return SheetCells.load(FILE, 128, 128);
        }
    }

    private static Cell c(int column, int row) {
        return new Cell(column, row);
    }
}
