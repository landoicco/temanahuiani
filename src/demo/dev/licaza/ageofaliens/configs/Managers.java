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

        @Override
        protected void loadProjectileImages() {
            BufferedImage atlas = Sprites.GetSprite("ACTORS");
            projectileImages = new BufferedImage[3];

            for (int i = 0; i < 3; i++) {
                projectileImages[i] = atlas.getSubimage((20 + i) * 32, (10) * 32, 32, 32);
            }

            loadExplosionImages();
        }

        @Override
        protected void loadExplosionImages() {
            BufferedImage atlas = Sprites.GetSprite("LEGACY");
            explosionImages = new BufferedImage[7];

            for (int i = 0; i < 7; i++) {
                explosionImages[i] = atlas.getSubimage(i * 32, 2 * 32, 32, 32);
            }
        }
    }

    public static final class TowerManager
            extends dev.licaza.temanahuiani.engine.core.managers.TowerManager {
        public TowerManager(
                Supplier<List<Enemy>> enemiesSupplier,
                BiConsumer<Tower, Enemy> shootEnemyConsumer) {
            super(enemiesSupplier, shootEnemyConsumer);
        }

        @Override
        protected void loadTowerImages() {
            BufferedImage atlas = Sprites.GetSprite("ACTORS");
            towerImgs = new BufferedImage[3];
            for (int i = 0; i < 3; i++) {
                BufferedImage topImg = atlas.getSubimage((20 + i) * 32, (8) * 32, 32, 32);
                BufferedImage backgroundImg = atlas.getSubimage((20 + i) * 32, (7) * 32, 32, 32);
                towerImgs[i] = ImageFix.BuildImage(new BufferedImage[] {backgroundImg, topImg});
            }
        }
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

        private static BufferedImage sprite(SpriteSheet sheet, Cell cell) {
            return sheet.sprite(cell.column(), cell.row());
        }

        private static BufferedImage overGrass(BufferedImage grass, BufferedImage road) {
            return ImageFix.BuildImage(new BufferedImage[] {grass, road});
        }
    }
}
