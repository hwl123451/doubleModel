package com.boe.epd.scp.image.engine.util;

import java.awt.image.BufferedImage;
import java.util.Arrays;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ImageUtils {
    public static final int MODE_NORMAL = 0;
    public static final int MODE_MASTER_SLAVE = 1;
    public static final int MODE_74 = 2;

    public static byte[] getImageBytes(BufferedImage bufferedImage, int mode) {
        if (bufferedImage == null) {
            return null;
        }
        switch (mode) {
            case 0:
                return getNormalBytes(bufferedImage, false);
            case 1:
                return getMasterSlaveBytes(bufferedImage, false);
            case 2:
                return get74Bytes(bufferedImage, false);
            default:
                return null;
        }
    }

    public static byte[] getCompressImage(BufferedImage bufferedImage, int mode, int packLen) {
        return ZipImageUtils.getZipImage(getImageBytes(bufferedImage, mode), packLen);
    }

    private static byte[] getNormalBytes(BufferedImage bmp, boolean partial) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int size = w * h;
        byte[] imageData = new byte[size >> 2];
        int offset = size >> 3;
        int[] pixels = new int[w * h];
        bmp.getRGB(0, 0, w, h, pixels, 0, w);
        pixel2byte(w, h, imageData, offset, pixels, partial);
        return imageData;
    }

    private static void pixel2byte(int w, int h, byte[] imageData, int offset, int[] pixels, boolean partial) {
        int dataIndex = 0;
        int t = 7;
        byte bwByte = 0;
        byte rByte = 0;
        for (int i = 0; i < h; ++i) {
            for (int j = 0; j < w; ++j) {
                int pixel = pixels[i * w + j];
                int r = (pixel & 16711680) >> 16;
                int g = (pixel & '\uff00') >> 8;
                int b = pixel & 255;
                int t1 = 4 * g * g + 2 * b * b;
                int t2 = 3 * (r - 255) * (r - 255);
                int db = t1 + 3 * r * r;
                int dw = t2 + 4 * (g - 255) * (g - 255) + 2 * (b - 255) * (b - 255);
                int dr = t1 + t2;
                int m = Math.min(Math.min(dw, db), dr);
                if (partial) {
                    if (m == dr) {
                        bwByte = (byte) (1 << t | bwByte);
                    } else if (m == db) {
                        rByte = (byte) (1 << t | rByte);
                    }
                } else if (m == db) {
                    bwByte = (byte) (1 << t | bwByte);
                } else if (m == dr) {
                    rByte = (byte) (1 << t | rByte);
                }

                --t;
                if (t < 0) {
                    t = 7;
                    imageData[dataIndex] = bwByte;
                    imageData[dataIndex + offset] = rByte;
                    rByte = 0;
                    bwByte = 0;
                    ++dataIndex;
                }
            }
        }
    }

    private static byte[] getMasterSlaveBytes(BufferedImage bmp, boolean partial) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int size = w * h;
        byte[] imageData = new byte[size >> 2];
        int offset = size >> 3;
        int[] pixels = new int[w * h];
        bmp.getRGB(0, 0, w / 2, h, pixels, 0, w / 2);
        bmp.getRGB(w / 2, 0, w / 2, h, pixels, size / 2, w / 2);
        pixel2byte(w, h, imageData, offset, pixels, partial);
        offset >>= 1;
        byte[] bwSlave = Arrays.copyOfRange(imageData, offset, offset << 1);
        byte[] rMaster = Arrays.copyOfRange(imageData, offset << 1, offset * 3);
        System.arraycopy(rMaster, 0, imageData, offset, offset);
        System.arraycopy(bwSlave, 0, imageData, offset << 1, offset);
        return imageData;
    }

    private static byte[] get74Bytes(BufferedImage bmp, boolean partial) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int size = w * h;
        byte[] imageData = new byte[size >> 2];
        int offset = size >> 3;
        int[] pixels = new int[w * h];
        bmp.getRGB(0, 0, w, h, pixels, 0, w);
        int dataIndex = 0;
        int t = 7;
        byte bwByte = 0;
        byte rByte = 0;

        for (int i = w - 1; i >= 0; --i) {
            for (int j = 0; j < h; ++j) {
                int pixel = pixels[j * w + i];
                int r = (pixel & 16711680) >> 16;
                int g = (pixel & '\uff00') >> 8;
                int b = pixel & 255;
                int t1 = 4 * g * g + 2 * b * b;
                int t2 = 3 * (r - 255) * (r - 255);
                int db = t1 + 3 * r * r;
                int dw = t2 + 4 * (g - 255) * (g - 255) + 2 * (b - 255) * (b - 255);
                int dr = t1 + t2;
                int m = Math.min(Math.min(dw, db), dr);
                if (partial) {
                    if (m == dr) {
                        bwByte = (byte) (1 << t | bwByte);
                    } else if (m == db) {
                        rByte = (byte) (1 << t | rByte);
                    }
                } else if (m == db) {
                    bwByte = (byte) (1 << t | bwByte);
                } else if (m == dr) {
                    rByte = (byte) (1 << t | rByte);
                }

                --t;
                if (t < 0) {
                    t = 7;
                    imageData[dataIndex] = bwByte;
                    imageData[dataIndex + offset] = rByte;
                    rByte = 0;
                    bwByte = 0;
                    ++dataIndex;
                }
            }
        }

        return imageData;
    }
}
