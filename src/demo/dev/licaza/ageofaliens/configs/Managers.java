package dev.licaza.ageofaliens.configs;

import dev.licaza.ageofaliens.configs.Constants.*;
import dev.licaza.ageofaliens.configs.SheetCells.Cell;
import dev.licaza.temanahuiani.engine.commons.actors.*;
import dev.licaza.temanahuiani.engine.commons.misc.Constants.Directions;
import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.commons.misc.IntArrayProvider;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;
import dev.licaza.temanahuiani.engine.commons.objects.Tile;
import dev.licaza.temanahuiani.engine.tools.helpers.ImageFix;
import dev.licaza.temanahuiani.engine.tools.helpers.SpriteSheet;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;

import javax.sound.sampled.*;

public final class Managers {
    public static final class ProjectileManager
            extends dev.licaza.temanahuiani.engine.core.managers.ProjectileManager {
        public ProjectileManager(Grid grid, Supplier<List<Enemy>> enemiesSupplier) {
            super(grid, enemiesSupplier);
        }

        // Indexed by projectile type
        @Override
        protected void loadProjectileImages() {
            SpriteSheet sheet = SheetCells.TowerDefense.load();
            projectileImages = new BufferedImage[3];
            projectileImages[Projectiles.SHELL] =
                    sprite(sheet, SheetCells.TowerDefense.BALLS.get(3));
            projectileImages[Projectiles.BULLET] =
                    sprite(sheet, SheetCells.TowerDefense.BALLS.get(0));
            projectileImages[Projectiles.ROCKET] =
                    sprite(sheet, SheetCells.TowerDefense.ROCKET_SMALL);

            loadExplosionImages();
        }

        @Override
        protected void loadExplosionImages() {
            SpriteSheet sheet = SheetCells.TowerDefense.load();
            explosionImages =
                    SheetCells.TowerDefense.SMOKE.stream()
                            .map(cell -> sprite(sheet, cell))
                            .toArray(BufferedImage[]::new);
        }

        @Override
        protected int getProjectileType(int towerType) {
            return Projectiles.GetType(towerType);
        }

        @Override
        protected float getProjectileSpeed(int projectileType) {
            return Constants.TilesPerSecondToPixels(
                    Projectiles.GetSpeedInTilesPerSecond(projectileType));
        }

        @Override
        protected boolean isRotating(int projectileType) {
            return Projectiles.IsRotating(projectileType);
        }

        @Override
        protected float getExplosionRadius(int projectileType) {
            return Constants.TilesToPixels(Projectiles.GetExplosionRadiusInTiles(projectileType));
        }
    }

    public static final class TowerManager
            extends dev.licaza.temanahuiani.engine.core.managers.TowerManager {
        public TowerManager(
                Supplier<List<Enemy>> enemiesSupplier,
                BiConsumer<Tower, Enemy> shootEnemyConsumer) {
            super(enemiesSupplier, shootEnemyConsumer);
        }

        // The pack's turrets already point up
        @Override
        protected void loadTowerImages() {
            SpriteSheet sheet = SheetCells.TowerDefense.load();
            List<Cell> bases = SheetCells.TowerDefense.TOWER_BASES;
            baseImgs = new BufferedImage[3];
            turretImgs = new BufferedImage[3];
            towerImgs = new BufferedImage[3];
            load(sheet, Towers.CANNON, bases.get(0), SheetCells.TowerDefense.TURRET_CANNON);
            load(sheet, Towers.MACHINE_GUN, bases.get(1), SheetCells.TowerDefense.TURRET_TWIN_GUN);
            load(
                    sheet,
                    Towers.ROCKET_LAUNCHER,
                    bases.get(2),
                    SheetCells.TowerDefense.TURRET_ONE_ROCKET);
        }

        @Override
        protected Tower createTower(int towerType, int x, int y, int id) {
            return new Tower(
                    x,
                    y,
                    id,
                    towerType,
                    Towers.GetDamage(towerType),
                    Math.round(Constants.TilesToPixels(Towers.GetRangeInTiles(towerType))),
                    Constants.SecondsToUpdates(Towers.GetCooldownInSeconds(towerType)));
        }

        private void load(SpriteSheet sheet, int towerType, Cell base, Cell turret) {
            baseImgs[towerType] = sprite(sheet, base);
            turretImgs[towerType] = sprite(sheet, turret);
            towerImgs[towerType] =
                    ImageFix.BuildImage(
                            new BufferedImage[] {baseImgs[towerType], turretImgs[towerType]});
        }
    }

    private static BufferedImage sprite(SpriteSheet sheet, Cell cell) {
        return sheet.sprite(cell.column(), cell.row());
    }

    public static final class EnemyManager
            extends dev.licaza.temanahuiani.engine.core.managers.EnemyManager {
        private final PathPoint start;
        private final IntConsumer rewardPlayerCallback;
        private final int walkFrameUpdates = Constants.SecondsToUpdates(Enemies.WALK_FRAME_SECONDS);
        private final int hitUpdates = Constants.SecondsToUpdates(Enemies.HIT_SECONDS);

        // Indexed by enemy type, direction and frame
        private final BufferedImage[][][] sprites = new BufferedImage[Enemies.ALL.length][4][];

        // The hit pose, indexed by enemy type and direction
        private final BufferedImage[][] hitSprites = new BufferedImage[Enemies.ALL.length][4];

        public EnemyManager(
                Grid grid,
                IntConsumer rewardPlayerCallback,
                Runnable removeOneLiveCallback,
                IntArrayProvider roadArrayCallback,
                PathPoint start,
                PathPoint end) {
            super(grid, rewardPlayerCallback, removeOneLiveCallback, roadArrayCallback, start, end);

            this.rewardPlayerCallback = rewardPlayerCallback;
            this.start = start;
            loadSprites();
        }

        @Override
        protected BufferedImage getEnemySprite(
                int enemyType, int direction, int tick, int updatesSinceHurt) {
            int facing = direction < 0 ? Directions.DOWN : direction;
            if (updatesSinceHurt >= 0 && updatesSinceHurt < hitUpdates) {
                return hitSprites[enemyType][facing];
            }
            BufferedImage[] frames = sprites[enemyType][facing];
            return frames[(tick / walkFrameUpdates) % frames.length];
        }

        // The last blow shows too, before the alien goes
        @Override
        protected int getDyingUpdates() {
            return hitUpdates;
        }

        @Override
        public void addEnemy(int enemyType) {
            int size = getGrid().tileSize();
            getEnemies()
                    .add(
                            new Enemy(
                                    start.xCord() * size,
                                    start.yCord() * size,
                                    size,
                                    0,
                                    enemyType,
                                    Enemies.GetHealth(enemyType),
                                    Constants.TilesPerSecondToPixels(
                                            Enemies.GetSpeedInTilesPerSecond(enemyType)),
                                    rewardPlayerCallback));
        }

        // walk for right and down, mirrored for left, climb (the back) for up (D-018);
        // hit faces like walk, also when climbing, as the pack has no hit from the back
        private void loadSprites() {
            SpriteSheet sheet = SheetCells.Alien.load();
            for (int type : Enemies.ALL) {
                SheetCells.Alien alien = Enemies.GetAlien(type);
                // hit is cut with each pose it replaces, so the health bar stays put
                BufferedImage[] walk = alienFramesWithHit(sheet, alien.walk, alien.hit);
                BufferedImage[] back = alienFramesWithHit(sheet, alien.back, alien.hit);
                BufferedImage hit = walk[walk.length - 1];
                walk = Arrays.copyOf(walk, walk.length - 1);
                BufferedImage[] mirrored = new BufferedImage[walk.length];
                for (int i = 0; i < walk.length; i++) mirrored[i] = mirror(walk[i]);

                sprites[type][Directions.RIGHT] = walk;
                sprites[type][Directions.DOWN] = walk;
                sprites[type][Directions.LEFT] = mirrored;
                sprites[type][Directions.UP] = Arrays.copyOf(back, back.length - 1);

                hitSprites[type][Directions.RIGHT] = hit;
                hitSprites[type][Directions.DOWN] = hit;
                hitSprites[type][Directions.UP] = back[back.length - 1];
                hitSprites[type][Directions.LEFT] = mirror(hit);
            }
        }

        // The frames of a pose, then hit, cut together
        private static BufferedImage[] alienFramesWithHit(
                SpriteSheet sheet, List<Cell> pose, Cell hit) {
            List<Cell> cells = new ArrayList<>(pose);
            cells.add(hit);
            return alienFrames(sheet, cells);
        }

        // Cut the empty rows above the tallest frame, so the health bar sits just
        // over the head, then scale to about a tile
        private static BufferedImage[] alienFrames(SpriteSheet sheet, List<Cell> cells) {
            BufferedImage[] frames =
                    cells.stream().map(c -> sprite(sheet, c)).toArray(BufferedImage[]::new);
            int top = Arrays.stream(frames).mapToInt(Managers::firstOpaqueRow).min().orElse(0);
            for (int i = 0; i < frames.length; i++) {
                BufferedImage f = frames[i];
                frames[i] =
                        scale(
                                f.getSubimage(0, top, f.getWidth(), f.getHeight() - top),
                                Enemies.SPRITE_SCALE);
            }
            return frames;
        }
    }

    private static int firstOpaqueRow(BufferedImage img) {
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++) if ((img.getRGB(x, y) >>> 24) != 0) return y;
        return 0;
    }

    private static BufferedImage scale(BufferedImage img, float factor) {
        int w = Math.round(img.getWidth() * factor);
        int h = Math.round(img.getHeight() * factor);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    private static BufferedImage mirror(BufferedImage img) {
        BufferedImage out =
                new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(img, img.getWidth(), 0, -img.getWidth(), img.getHeight(), null);
        g.dispose();
        return out;
    }

    /**
     * The level's ground tiles. Ids are what level files store, so new tiles go at the end; 0 and 1
     * are the toolbar's grass and water buttons. Roads are a layer of their own (D-015, ADR 0010).
     * Ground cells take edges from their neighbors (D-021); water has none.
     */
    public static final class TileManager
            extends dev.licaza.temanahuiani.engine.core.managers.TileManager {
        public static final String LEVEL_NAME = "default_level";

        /** A terrain's fill with its lips drawn over it, the key of a composed sprite. */
        private record Ground(int id, List<TerrainEdges.Lip> lips) {}

        private final ArrayList<Tile> terrains = new ArrayList<>();
        private final List<TerrainEdges.Terrain> terrainOfId = new ArrayList<>();
        private final Map<Ground, BufferedImage> groundSprites = new HashMap<>();
        private final Map<RoadPieces.Piece, BufferedImage> roadPieces =
                new EnumMap<>(RoadPieces.Piece.class);
        private SpriteSheet towerDefense;

        public TileManager() {
            createTiles();
            loadRoadPieces();
        }

        /** Buildable terrain besides grass. */
        public ArrayList<Tile> getTerrains() {
            return terrains;
        }

        public BufferedImage getRoadSprite(RoadPieces.Piece piece) {
            return roadPieces.get(piece);
        }

        @Override
        public void createTiles() {
            towerDefense = SheetCells.TowerDefense.load();
            SpriteSheet mapPack = SheetCells.MapPack.load();
            int id = 0;

            tiles.add(
                    new Tile(
                            sprite(
                                    towerDefense,
                                    SheetCells.TowerDefense.Fill(TerrainEdges.Terrain.GRASS)),
                            id++,
                            Tiles.GRASS));
            terrainOfId.add(TerrainEdges.Terrain.GRASS);
            tiles.add(
                    new Tile(sprite(mapPack, SheetCells.MapPack.WATER.get(0)), id++, Tiles.WATER));
            terrainOfId.add(null);
            for (TerrainEdges.Terrain terrain :
                    List.of(
                            TerrainEdges.Terrain.DIRT,
                            TerrainEdges.Terrain.STONE,
                            TerrainEdges.Terrain.SAND)) {
                terrains.add(
                        new Tile(
                                sprite(towerDefense, SheetCells.TowerDefense.Fill(terrain)),
                                id++,
                                Tiles.GRASS));
                terrainOfId.add(terrain);
            }

            tiles.addAll(terrains);
        }

        /**
         * The sprite for the ground cell at (x, y): its tile, with the edges its neighbors call
         * for.
         */
        public BufferedImage getGroundSprite(int[][] ground, int x, int y) {
            int id = ground[y][x];
            List<TerrainEdges.Lip> lips = TerrainEdges.LipsAt(ground, x, y, this::terrainOf);
            if (lips.isEmpty()) {
                return getSprite(id);
            }
            return groundSprites.computeIfAbsent(new Ground(id, lips), this::compose);
        }

        private TerrainEdges.Terrain terrainOf(int id) {
            return id >= 0 && id < terrainOfId.size() ? terrainOfId.get(id) : null;
        }

        // Copy only the pixels that differ from the flat background, so the fill shows through
        // (D-021)
        private BufferedImage compose(Ground ground) {
            BufferedImage fill = getSprite(ground.id());
            BufferedImage out =
                    new BufferedImage(
                            fill.getWidth(), fill.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics g = out.getGraphics();
            g.drawImage(fill, 0, 0, null);
            g.dispose();
            TerrainEdges.Terrain base = terrainOf(ground.id());
            for (TerrainEdges.Lip lip : ground.lips()) {
                BufferedImage piece =
                        sprite(
                                towerDefense,
                                SheetCells.TowerDefense.Lip(base, lip.over(), lip.edge()));
                BufferedImage background =
                        sprite(
                                towerDefense,
                                SheetCells.TowerDefense.LipBackground(base, lip.over()));
                for (int y = 0; y < out.getHeight(); y++)
                    for (int x = 0; x < out.getWidth(); x++)
                        if (piece.getRGB(x, y) != background.getRGB(x, y)) {
                            out.setRGB(x, y, piece.getRGB(x, y));
                        }
            }
            return out;
        }

        /** Draws the road layer over the ground. */
        public void drawRoads(Graphics g, int[][] roads, PathPoint start, PathPoint end) {
            int size = Constants.GRID.tileSize();
            for (int y = 0; y < roads.length; y++)
                for (int x = 0; x < roads[y].length; x++)
                    if (roads[y][x] != 0) {
                        RoadPieces.Piece piece = RoadPieces.PieceAt(roads, x, y, start, end);
                        g.drawImage(roadPieces.get(piece), x * size, y * size, null);
                    }
        }

        private void loadRoadPieces() {
            SpriteSheet mapPack = SheetCells.MapPack.load();
            roadPieces.put(
                    RoadPieces.Piece.HORIZONTAL,
                    sprite(mapPack, SheetCells.MapPack.ROAD_HORIZONTAL));
            roadPieces.put(
                    RoadPieces.Piece.VERTICAL, sprite(mapPack, SheetCells.MapPack.ROAD_VERTICAL));
            roadPieces.put(
                    RoadPieces.Piece.BOTTOM_RIGHT,
                    sprite(mapPack, SheetCells.MapPack.ROAD_BOTTOM_RIGHT));
            roadPieces.put(
                    RoadPieces.Piece.LEFT_BOTTOM,
                    sprite(mapPack, SheetCells.MapPack.ROAD_LEFT_BOTTOM));
            roadPieces.put(
                    RoadPieces.Piece.TOP_LEFT, sprite(mapPack, SheetCells.MapPack.ROAD_TOP_LEFT));
            roadPieces.put(
                    RoadPieces.Piece.RIGHT_TOP, sprite(mapPack, SheetCells.MapPack.ROAD_RIGHT_TOP));
        }
    }
}
