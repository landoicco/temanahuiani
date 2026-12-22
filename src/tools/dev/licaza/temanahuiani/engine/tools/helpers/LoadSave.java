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

    public static BufferedImage GetSpriteAtlas() {
        BufferedImage img = null;
        InputStream is =
                LoadSave.class.getClassLoader().getResourceAsStream("spriteatlas_roads.png");
        try {
            img = ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
        }

        return img;
    }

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

    // Level files hold one integer per line: columns, rows, the tile ids row
    // by row, then the start and end points (ADR 0009)
    private static final int HEADER_SIZE = 2;
    private static final int PATH_POINTS_SIZE = 4;

    public static void SaveLevel(String name, int[][] idArray, PathPoint start, PathPoint end) {
        File levelFile = new File(name + ".txt");

        if (levelFile.exists()) {
            WriteToFile(levelFile, idArray, start, end);
        } else {
            System.out.println("File: " + name + ".txt does not exist!");
            return;
        }
    }

    /** Creates the level with the given tiles, rows first, unless it already exists. */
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

        WriteToFile(newLevel, idArray, new PathPoint(0, 0), new PathPoint(0, 0));
    }

    public static int[][] GetLevelData(String name) {
        File lvlFile = new File(name + ".txt");
        if (!lvlFile.exists()) {
            System.out.println("File: " + name + " does not exists");
            return null;
        }

        ArrayList<Integer> list = ReadLevelFile(lvlFile);
        int columns = list.get(0);
        int rows = list.get(1);

        return ArrayListTo2Dint(
                new ArrayList<>(list.subList(HEADER_SIZE, HEADER_SIZE + columns * rows)),
                rows,
                columns);
    }

    public static ArrayList<PathPoint> GetLevelPathPoints(String name) {
        File lvlFile = new File(name + ".txt");
        if (!lvlFile.exists()) {
            System.out.println("File: " + name + " does not exists");
            return null;
        }

        ArrayList<Integer> list = ReadLevelFile(lvlFile);
        int i = HEADER_SIZE + list.get(0) * list.get(1);
        ArrayList<PathPoint> points = new ArrayList<>();
        points.add(new PathPoint(list.get(i), list.get(i + 1)));
        points.add(new PathPoint(list.get(i + 2), list.get(i + 3)));

        return points;
    }

    private static void WriteToFile(File file, int[][] idArray, PathPoint start, PathPoint end) {
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println(idArray[0].length);
            pw.println(idArray.length);
            for (int i : TwoDTo1DintArray(idArray)) {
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

    // Fails loudly on files in the old format (no size header), which ADR 0009 dropped
    private static ArrayList<Integer> ReadLevelFile(File file) {
        ArrayList<Integer> list = ReadFromFile(file);
        boolean valid =
                list.size() >= HEADER_SIZE
                        && list.get(0) > 0
                        && list.get(1) > 0
                        && list.size()
                                == HEADER_SIZE + list.get(0) * list.get(1) + PATH_POINTS_SIZE;
        if (!valid) {
            throw new IllegalStateException("Not a valid level file: " + file);
        }

        return list;
    }
}
