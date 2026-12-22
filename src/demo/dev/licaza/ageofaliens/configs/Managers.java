package dev.licaza.ageofaliens.configs;

import static dev.licaza.ageofaliens.configs.MediaSource.*;

import dev.licaza.ageofaliens.actors.enemies.*;
import dev.licaza.ageofaliens.configs.Constants.*;
import dev.licaza.ageofaliens.configs.SheetCells.Cell;
import dev.licaza.temanahuiani.engine.commons.actors.*;
import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.commons.misc.IntArrayProvider;
import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;
import dev.licaza.temanahuiani.engine.commons.objects.Tile;
import dev.licaza.temanahuiani.engine.tools.helpers.ImageFix;
import dev.licaza.temanahuiani.engine.tools.helpers.SpriteSheet;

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

        // A base with a turret on top, indexed by tower type; the turret will
        // turn on its own later (roadmap Next 7)
        @Override
        protected void loadTowerImages() {
            SpriteSheet sheet = SheetCells.TowerDefense.load();
            List<Cell> bases = SheetCells.TowerDefense.TOWER_BASES;
            towerImgs = new BufferedImage[3];
            towerImgs[Towers.CANNON] =
                    tower(sheet, bases.get(0), SheetCells.TowerDefense.TURRET_CANNON);
            towerImgs[Towers.MACHINE_GUN] =
                    tower(sheet, bases.get(1), SheetCells.TowerDefense.TURRET_TWIN_GUN);
            towerImgs[Towers.ROCKET_LAUNCHER] =
                    tower(sheet, bases.get(2), SheetCells.TowerDefense.TURRET_ONE_ROCKET);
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

        private static BufferedImage tower(SpriteSheet sheet, Cell base, Cell turret) {
            return ImageFix.BuildImage(
                    new BufferedImage[] {sprite(sheet, base), sprite(sheet, turret)});
        }
    }

    private static BufferedImage sprite(SpriteSheet sheet, Cell cell) {
        return sheet.sprite(cell.column(), cell.row());
    }

    public static final class EnemyManager
            extends dev.licaza.temanahuiani.engine.core.managers.EnemyManager {
        private PathPoint start;
        private IntConsumer rewardPlayerCallback;

        // "Callbacks"
        public EnemyManager(
                Grid grid,
                IntConsumer rewardPlayerCallback,
                Runnable removeOneLiveCallback,
                IntArrayProvider typeArrayCallback,
                PathPoint start,
                PathPoint end) {
            super(grid, rewardPlayerCallback, removeOneLiveCallback, typeArrayCallback, start, end);

            this.rewardPlayerCallback = rewardPlayerCallback;
            this.start = start;
        }

        @Override
        protected void loadEffectImages() {
            slowEffect =
                    MediaSource.Sprites.GetSprite("LEGACY").getSubimage(32 * 9, 32 * 2, 32, 32);
        }

        // We use 4 because we know we only have 4 enemy sprites at this point
        @Override
        protected void loadEnemyImages() {
            BufferedImage atlas = MediaSource.Sprites.GetSprite("ACTORS");

            for (int i = 0; i < 4; i++) {
                // For position of enemies in spritesheet_actors
                enemyImgs[i] = atlas.getSubimage((i * 32) + (15 * 32), 10 * 32, 32, 32);
            }
        }

        @Override
        public void addEnemy(int enemyType) {
            int x = start.xCord() * getGrid().tileSize();
            int y = start.yCord() * getGrid().tileSize();
            List<dev.licaza.temanahuiani.engine.commons.actors.Enemy> enemies = getEnemies();

            switch (enemyType) {
                case Enemies.ORC:
                    enemies.add(new Orc(x, y, 0, rewardPlayerCallback));
                    break;
                case Enemies.BAT:
                    enemies.add(new Bat(x, y, 0, rewardPlayerCallback));
                    break;
                case Enemies.KNIGHT:
                    enemies.add(new Knight(x, y, 0, rewardPlayerCallback));
                    break;
                case Enemies.WOLF:
                    enemies.add(new Wolf(x, y, 0, rewardPlayerCallback));
                    break;
            }
        }
    }

    /**
     * The level's tiles. Ids are what level files store, so new tiles go at the end; 0 and 1 are
     * the toolbar's grass and water buttons. Terrain comes from the Tower Defense sheet, water and
     * roads from the Map Pack, with roads drawn over grass (D-015).
     */
    public static final class TileManager
            extends dev.licaza.temanahuiani.engine.core.managers.TileManager {
        public static final String LEVEL_NAME = "default_level";

        private final ArrayList<Tile> plainRoads = new ArrayList<>();
        private final ArrayList<Tile> cornerRoads = new ArrayList<>();
        private final ArrayList<Tile> terrains = new ArrayList<>();

        public TileManager() {
            super(LEVEL_NAME);

            createTiles();
        }

        public ArrayList<Tile> getPlainRoads() {
            return plainRoads;
        }

        public ArrayList<Tile> getCornerRoads() {
            return cornerRoads;
        }

        /** Buildable terrain besides grass. */
        public ArrayList<Tile> getTerrains() {
            return terrains;
        }

        @Override
        public void createTiles() {
            SpriteSheet towerDefense = SheetCells.TowerDefense.load();
            SpriteSheet mapPack = SheetCells.MapPack.load();
            BufferedImage grass = sprite(towerDefense, SheetCells.TowerDefense.GRASS);
            int id = 0;

            tiles.add(new Tile(grass, id++, Tiles.GRASS));
            tiles.add(
                    new Tile(sprite(mapPack, SheetCells.MapPack.WATER.get(0)), id++, Tiles.WATER));

            for (Cell road :
                    List.of(SheetCells.MapPack.ROAD_HORIZONTAL, SheetCells.MapPack.ROAD_VERTICAL)) {
                plainRoads.add(new Tile(overGrass(grass, sprite(mapPack, road)), id++, Tiles.ROAD));
            }
            for (Cell road :
                    List.of(
                            SheetCells.MapPack.ROAD_BOTTOM_RIGHT,
                            SheetCells.MapPack.ROAD_LEFT_BOTTOM,
                            SheetCells.MapPack.ROAD_TOP_LEFT,
                            SheetCells.MapPack.ROAD_RIGHT_TOP)) {
                cornerRoads.add(
                        new Tile(overGrass(grass, sprite(mapPack, road)), id++, Tiles.ROAD));
            }
            for (Cell terrain :
                    List.of(
                            SheetCells.TowerDefense.DIRT,
                            SheetCells.TowerDefense.STONE,
                            SheetCells.TowerDefense.SAND)) {
                terrains.add(new Tile(sprite(towerDefense, terrain), id++, Tiles.GRASS));
            }

            tiles.addAll(plainRoads);
            tiles.addAll(cornerRoads);
            tiles.addAll(terrains);
        }

        private static BufferedImage overGrass(BufferedImage grass, BufferedImage road) {
            return ImageFix.BuildImage(new BufferedImage[] {grass, road});
        }
    }
}
