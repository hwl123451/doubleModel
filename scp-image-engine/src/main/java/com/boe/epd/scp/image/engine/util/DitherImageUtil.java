package com.boe.epd.scp.image.engine.util;

import cn.hutool.core.util.RandomUtil;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * @author 10064858
 * @date 2024/2/22 18:15
 */
public class DitherImageUtil {
    private static final Random RANDOM = new Random();

    public static BufferedImage ditherImage(BufferedImage image, Color[] palette) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = image.getRGB(0, 0, width, height, null, 0, width);
        int[] errors = new int[pixels.length * 3];
        for (int y = 0; y < height; y++) {
            int x = 0;
            while (x < width) {
                int[][] coefficients = getCoefficients();
                int index = width * y + x;
                int pixel = pixels[index];
                int r = constraint((pixel >> 16 & 0xFF) + errors[index * 3]);
                int g = constraint((pixel >> 8 & 0xFF) + errors[index * 3 + 1]);
                int b = constraint((pixel & 0xFF) + errors[index * 3 + 2]);
                Color color = new Color(r, g, b);
                Color nearestColor = findNearestColor(color, palette);
                int rDiff = r - nearestColor.getRed();
                int gDiff = g - nearestColor.getGreen();
                int bDiff = b - nearestColor.getBlue();
                pixels[index] = nearestColor.getRGB();

                int total = calculateSum(coefficients) * 50 / RandomUtil.randomInt(30, 50);

                int[] rightDiff = coefficients[0];
                for (int i = 0; i < rightDiff.length; i++) {
                    int target = (index + i + 1) * 3;
                    if (x + i + 1 < width) {
                        errors[target] = (errors[target] + rDiff * rightDiff[i] / total);
                        errors[target + 1] = (errors[target + 1] + gDiff * rightDiff[i] / total);
                        errors[target + 2] = (errors[target + 2] + bDiff * rightDiff[i] / total);
                    }
                }

                for (int i = 1; i < coefficients.length; i++) {
                    int targetY = y + i;
                    if (targetY < height) {
                        int[] coefficient = coefficients[i];
                        int length = coefficient.length;
                        int distance = length >> 1;
                        for (int j = 0; j < coefficient.length; j++) {
                            int offset = j - distance;
                            int targetX = offset + x;
                            if (targetX >= 0 && targetX < width) {
                                int target = (index + width * i + offset) * 3;
                                errors[target] = (errors[target] + rDiff * coefficient[j] / total);
                                errors[target + 1] = (errors[target + 1] + gDiff * coefficient[j] / total);
                                errors[target + 2] = (errors[target + 2] + bDiff * coefficient[j] / total);
                            }
                        }
                    }
                }
                x++;
            }
        }
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        bufferedImage.setRGB(0, 0, width, height, pixels, 0, width);
        return bufferedImage;
    }

    private static int constraint(int a) {
        if (a > 255) {
            return 255;
        }
        return Math.max(a, 0);
    }

    public static int[][] getCoefficients() {
        int i = Math.abs(RANDOM.nextInt() % 3);
        if (i == 0) {
            return new int[][]
                    {
                            new int[]{8, 4},
                            new int[]{2, 4, 8, 4, 2},
                            new int[]{1, 2, 4, 2, 1},
                    };
        } else if (i == 1) {
            return new int[][]
                    {
                            new int[]{7, 5},
                            new int[]{3, 5, 7, 5, 3},
                            new int[]{1, 3, 5, 3, 1}
                    };
        }
        return new int[][]
                {
                        new int[]{5, 3},
                        new int[]{2, 4, 5, 4, 2},
                        new int[]{2, 3, 2}
                };
    }

    private static Color findNearestColor(Color color, Color[] palette) {
        int minDistanceSquared = Integer.MAX_VALUE;
        int bestIndex = 0;
        for (byte i = 0; i < palette.length; i++) {
            int Rdiff = color.getRed() - palette[i].getRed();
            int Gdiff = color.getGreen() - palette[i].getGreen();
            int Bdiff = color.getBlue() - palette[i].getBlue();
            int distanceSquared = Rdiff * Rdiff + Gdiff * Gdiff + Bdiff * Bdiff;
            if (distanceSquared < minDistanceSquared) {
                minDistanceSquared = distanceSquared;
                bestIndex = i;
            }
        }
        return palette[bestIndex];
    }

    private static int calculateSum(int[][] coefficients) {
        int coefficientsSum = 0;
        int i = 0;
        for (int num = coefficients.length; i < num; i++) {
            int[] array = coefficients[i];
            int j = 0;
            for (int num2 = array.length; j < num2; j++) {
                coefficientsSum += array[j];
            }
        }
        return coefficientsSum;
    }
}
