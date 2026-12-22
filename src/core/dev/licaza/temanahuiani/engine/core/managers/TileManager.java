package dev.licaza.temanahuiani.engine.core.managers;

import dev.licaza.temanahuiani.engine.commons.objects.Tile;
import dev.licaza.temanahuiani.engine.tools.helpers.LoadSave;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds the tiles a level is drawn with, by id.
 *
 * <p>Abstract, since each game defines its tiles, their sprites and their types.
 */
public abstract class TileManager {

    private final String levelName;

    protected final List<Tile> tiles;

    public TileManager(String levelName) {
        this.levelName = levelName;
        this.tiles = new ArrayList<>();
    }

    /** Fills {@link #tiles}, each tile at the index of its id. */
    public abstract void createTiles();

    public final List<Tile> getTiles() {
        return tiles;
    }

    public final int[][] getTypeArray() {
        int[][] idArray = LoadSave.GetLevelData(levelName);
        int[][] typeArray = new int[idArray.length][idArray[0].length];

        for (int j = 0; j < idArray.length; j++)
            for (int i = 0; i < idArray[j].length; i++) {
                int id = idArray[j][i];
                typeArray[j][i] = tiles.get(id).getTileType();
            }
        return typeArray;
    }

    public final Tile getTile(int id) {
        return tiles.get(id);
    }

    public final BufferedImage getSprite(int id) {
        return tiles.get(id).getSprite();
    }

    public final BufferedImage getAnimatedSprite(int id, int animationIndex) {
        return tiles.get(id).getSprite(animationIndex);
    }

    public final boolean isAnimatedSprite(int spriteId) {
        return tiles.get(spriteId).isAnimated();
    }
}
