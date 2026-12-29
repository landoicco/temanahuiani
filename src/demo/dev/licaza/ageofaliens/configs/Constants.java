package dev.licaza.ageofaliens.configs;

import dev.licaza.temanahuiani.engine.commons.misc.Grid;
import dev.licaza.temanahuiani.engine.core.main.Game;

public class Constants {
    // The Kenney sheets' native tile size (ADR 0009)
    public static final Grid GRID = new Grid(64, 20, 10);

    // The action bar sits below the map; together they are the logical size.
    public static final int ACTION_BAR_HEIGHT = 128;
    public static final int LOGICAL_WIDTH = GRID.width();
    public static final int LOGICAL_HEIGHT = GRID.height() + ACTION_BAR_HEIGHT;

    public static class Tiles {
        public static final int WATER = 0;
        public static final int GRASS = 1;
    }

    /**
     * Aliens and their starting numbers, from the GDD (D-014). Ids are the ones the waves use, from
     * the enemies they replace.
     */
    public static class Enemies {
        public static final int GREEN = 0;
        public static final int YELLOW = 1;
        public static final int PINK = 2;
        public static final int BLUE = 3;

        public static final int[] ALL = {GREEN, YELLOW, PINK, BLUE};

        /** Sprites are scaled down from the sheet to about a tile (D-018). */
        public static final float SPRITE_SCALE = 0.4f;

        public static final float WALK_FRAME_SECONDS = 0.2f;

        /** How long the hit pose shows after an alien takes damage. */
        public static final float HIT_SECONDS = 0.15f;

        public static float GetReward(int enemyType) {
            return switch (enemyType) {
                case GREEN, BLUE -> 5;
                case YELLOW -> 2;
                case PINK -> 15;
                default -> 0;
            };
        }

        public static int GetHealth(int enemyType) {
            return switch (enemyType) {
                case GREEN -> 60;
                case YELLOW -> 15;
                case PINK -> 200;
                case BLUE -> 30;
                default -> 0;
            };
        }

        public static float GetSpeedInTilesPerSecond(int enemyType) {
            return switch (enemyType) {
                case GREEN, YELLOW -> 0.94f;
                case PINK -> 0.56f;
                case BLUE -> 1.4f;
                default -> 0;
            };
        }

        public static SheetCells.Alien GetAlien(int enemyType) {
            return switch (enemyType) {
                case GREEN -> SheetCells.Alien.GREEN;
                case YELLOW -> SheetCells.Alien.YELLOW;
                case PINK -> SheetCells.Alien.PINK;
                case BLUE -> SheetCells.Alien.BLUE;
                default -> throw new IllegalArgumentException("Unknown enemy: " + enemyType);
            };
        }
    }

    // The game's numbers use tiles and seconds; the engine works in pixels and
    // updates (D-016)

    /** Pixels for a distance in tiles. */
    public static float TilesToPixels(float tiles) {
        return tiles * GRID.tileSize();
    }

    /** Pixels per update for a speed in tiles per second. */
    public static float TilesPerSecondToPixels(float tilesPerSecond) {
        return (float) (TilesToPixels(tilesPerSecond) / Game.UPS);
    }

    /** Updates for a time in seconds. */
    public static int SecondsToUpdates(float seconds) {
        return (int) Math.round(seconds * Game.UPS);
    }

    /** Towers and their starting numbers, from the GDD (D-014). */
    public static class Towers {
        public static final int CANNON = 0;
        public static final int MACHINE_GUN = 1;
        public static final int ROCKET_LAUNCHER = 2;

        public static int GetTowerCost(int towerType) {
            return switch (towerType) {
                case CANNON -> 65;
                case MACHINE_GUN -> 30;
                case ROCKET_LAUNCHER -> 90;
                default -> 0;
            };
        }

        public static String GetName(int towerType) {
            return switch (towerType) {
                case CANNON -> "Cannon";
                case MACHINE_GUN -> "Machine gun";
                case ROCKET_LAUNCHER -> "Rocket launcher";
                default -> "";
            };
        }

        public static int GetDamage(int towerType) {
            return switch (towerType) {
                case CANNON -> 40;
                case MACHINE_GUN -> 15;
                case ROCKET_LAUNCHER -> 100;
                default -> 0;
            };
        }

        public static float GetRangeInTiles(int towerType) {
            return switch (towerType) {
                case CANNON, MACHINE_GUN -> 3;
                case ROCKET_LAUNCHER -> 5;
                default -> 0;
            };
        }

        public static float GetCooldownInSeconds(int towerType) {
            return switch (towerType) {
                case CANNON -> 1.5f;
                case MACHINE_GUN -> 0.25f;
                case ROCKET_LAUNCHER -> 2;
                default -> 0;
            };
        }
    }

    /** What each tower fires, from the GDD (D-014). */
    public static class Projectiles {
        public static final int SHELL = 0;
        public static final int BULLET = 1;
        public static final int ROCKET = 2;

        public static int GetType(int towerType) {
            return switch (towerType) {
                case Towers.CANNON -> SHELL;
                case Towers.MACHINE_GUN -> BULLET;
                case Towers.ROCKET_LAUNCHER -> ROCKET;
                default -> throw new IllegalArgumentException("Unknown tower: " + towerType);
            };
        }

        public static float GetSpeedInTilesPerSecond(int projectileType) {
            return switch (projectileType) {
                case SHELL -> 7.5f;
                case BULLET -> 15;
                case ROCKET -> 5;
                default -> 0;
            };
        }

        /** Shells hurt every enemy this close to where they land. */
        public static float GetExplosionRadiusInTiles(int projectileType) {
            return projectileType == SHELL ? 1.25f : 0;
        }

        /** Only rockets have a front to point at their target. */
        public static boolean IsRotating(int projectileType) {
            return projectileType == ROCKET;
        }
    }
}
