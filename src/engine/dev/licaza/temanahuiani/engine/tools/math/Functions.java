package dev.licaza.temanahuiani.engine.tools.math;

import java.util.ArrayList;

public class Functions {
    public static class Matrix {
        // Create a 2D matrix of integers from an ArrayList
        public static int[][] ArrayListTo2Dint(ArrayList<Integer> list, int ySize, int xSize) {
            int[][] newArray = new int[ySize][xSize];

            for (int j = 0; j < newArray.length; j++) {
                for (int i = 0; i < newArray[j].length; i++) {
                    int index = j * xSize + i;
                    newArray[j][i] = list.get(index);
                }
            }

            return newArray;
        }

        // Create a 1D matrix from 2D matrix
        public static int[] TwoDTo1DintArray(int[][] twoDimArray) {
            int[] oneDimArray = new int[twoDimArray.length * twoDimArray[0].length];

            for (int j = 0; j < twoDimArray.length; j++) {
                for (int i = 0; i < twoDimArray[j].length; i++) {
                    int index = j * twoDimArray[0].length + i;
                    oneDimArray[index] = twoDimArray[j][i];
                }
            }

            return oneDimArray;
        }
    }

    public static class Pythagoras {
        public static int GetHypotenuseDistance(float x1, float y1, float x2, float y2) {
            float xDiff = Math.abs(x2 - x1);
            float yDiff = Math.abs(y2 - y1);

            return (int) Math.hypot(xDiff, yDiff);
        }
    }

    public static class Angles {
        /**
         * Degrees from up, clockwise on screen (y grows down), to turn a sprite drawn pointing up
         * at (fromX, fromY) towards (toX, toY); in [0, 360).
         */
        public static float AngleTowards(float fromX, float fromY, float toX, float toY) {
            double degrees = Math.toDegrees(Math.atan2(toX - fromX, fromY - toY));
            float angle = (float) ((degrees + 360) % 360);
            // Just under 360 in double can round up to 360 in float
            return angle >= 360 ? 0 : angle;
        }
    }
}
