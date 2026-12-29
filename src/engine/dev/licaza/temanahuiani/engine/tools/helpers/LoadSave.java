package dev.licaza.temanahuiani.engine.tools.helpers;

import static dev.licaza.temanahuiani.engine.tools.math.Functions.Matrix.*;

import dev.licaza.temanahuiani.engine.commons.objects.PathPoint;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

import javax.imageio.ImageIO;

public class LoadSave {

    public static BufferedImage GetSpriteAtlas(String atlasName) {
        BufferedImage img = null;
        InputStream is = LoadSave.class.getClassLoader().getResourceAsStream(atlasName + ".png");
        try {
            img = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return img;
    }

    // Level files hold one integer per line: the format version, columns, rows,
    // the ground ids row by row, the road layer (0 or 1) row by row, then the
    // start and end points (ADR 0010)
    private static final int FORMAT_VERSION = 2;
    private static final int HEADER_SIZE = 3;
    private static final int PATH_POINTS_SIZE = 4;

    public static void SaveLevel(
            String name, int[][] idArray, int[][] roadArray, PathPoint start, PathPoint end) {
        File levelFile = new File(name + ".txt");

        if (levelFile.exists()) {
            WriteToFile(levelFile, idArray, roadArray, start, end);
        } else {
            System.out.println("File: " + name + ".txt does not exist!");
            return;
        }
    }

    /**
     * Creates the level with the given ground, rows first, and no road, unless it already exists.
     */
    public static void CreateLevel(String name, int[][] idArray) {
        File newLevel = new File(name + ".txt");

        if (newLevel.exists()) {
            return;
        }

        try {
            newLevel.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }

        int[][] noRoad = new int[idArray.length][idArray[0].length];
        WriteToFile(newLevel, idArray, noRoad, new PathPoint(0, 0), new PathPoint(0, 0));
    }

    public static int[][] GetLevelData(String name) {
        File lvlFile = new File(name + ".txt");
        if (!lvlFile.exists()) {
            System.out.println("File: " + name + " does not exists");
            return null;
        }

        ArrayList<Integer> list = ReadLevelFile(lvlFile);
        return GetLayer(list, 0);
    }

    /** The level's road layer, rows first: 1 where a cell has road, 0 elsewhere. */
    public static int[][] GetLevelRoads(String name) {
        File lvlFile = new File(name + ".txt");
        if (!lvlFile.exists()) {
            System.out.println("File: " + name + " does not exists");
            return null;
        }

        return GetLayer(ReadLevelFile(lvlFile), 1);
    }

    public static ArrayList<PathPoint> GetLevelPathPoints(String name) {
        File lvlFile = new File(name + ".txt");
        if (!lvlFile.exists()) {
            System.out.println("File: " + name + " does not exists");
            return null;
        }

        ArrayList<Integer> list = ReadLevelFile(lvlFile);
        int i = HEADER_SIZE + 2 * list.get(1) * list.get(2);
        ArrayList<PathPoint> points = new ArrayList<>();
        points.add(new PathPoint(list.get(i), list.get(i + 1)));
        points.add(new PathPoint(list.get(i + 2), list.get(i + 3)));

        return points;
    }

    private static void WriteToFile(
            File file, int[][] idArray, int[][] roadArray, PathPoint start, PathPoint end) {
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println(FORMAT_VERSION);
            pw.println(idArray[0].length);
            pw.println(idArray.length);
            for (int i : TwoDTo1DintArray(idArray)) {
                pw.println(i);
            }
            for (int i : TwoDTo1DintArray(roadArray)) {
                pw.println(i);
            }
            pw.println(start.xCord());
            pw.println(start.yCord());
            pw.println(end.xCord());
            pw.println(end.yCord());
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static ArrayList<Integer> ReadFromFile(File file) {
        ArrayList<Integer> list = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextInt()) {
                list.add(sc.nextInt());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return list;
    }

    // The ground (layer 0) or the road (layer 1), rows first
    private static int[][] GetLayer(ArrayList<Integer> list, int layer) {
        int columns = list.get(1);
        int rows = list.get(2);
        int from = HEADER_SIZE + layer * columns * rows;

        return ArrayListTo2Dint(
                new ArrayList<>(list.subList(from, from + columns * rows)), rows, columns);
    }

    // Fails loudly on files in another format, such as ADR 0009's, which had no version
    private static ArrayList<Integer> ReadLevelFile(File file) {
        ArrayList<Integer> list = ReadFromFile(file);
        if (list.isEmpty() || list.get(0) != FORMAT_VERSION) {
            throw new IllegalStateException(
                    "Not a level file in format " + FORMAT_VERSION + ": " + file);
        }
        boolean valid =
                list.size() >= HEADER_SIZE
                        && list.get(1) > 0
                        && list.get(2) > 0
                        && list.size()
                                == HEADER_SIZE + 2 * list.get(1) * list.get(2) + PATH_POINTS_SIZE;
        if (!valid) {
            throw new IllegalStateException("Not a valid level file: " + file);
        }

        return list;
    }
}
