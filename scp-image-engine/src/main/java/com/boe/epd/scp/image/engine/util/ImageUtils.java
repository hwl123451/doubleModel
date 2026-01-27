package com.boe.epd.scp.image.engine.util;

import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ImageUtils {
    public static final int MODE_NORMAL = 0;
    public static final int MODE_MASTER_SLAVE = 1;
    public static final int MODE_74 = 2;

    private enum CompressType {
        /**
         * 不压缩
         */
        COMPRESS_NONE(0),
        /**
         * 旧压缩算法
         */
        COMPRESS_NAME_LZO(1),
        /**
         * 新压缩算法
         */
        COMPRESS_NAME_LZ4(2);

        private final Integer version;

        CompressType(Integer version) {
            this.version = version;
        }

        public Integer getVersion() {
            return version;
        }

        public static CompressType getInstance(Integer version) {
            for (CompressType value : values()) {
                if (value.getVersion().equals(version)) {
                    return value;
                }
            }
            return COMPRESS_NONE;
        }
    }

    private enum ColorType {
        /**
         * BWR
         */
        COLOR_BWR("BWR"),
        /**
         * BWRY
         */
        COLOR_BWRY("BWRY"),
        /**
         * 7色
         */
        COLOR_7("7-COLOR"),

        /**
         * E6
         */
        COLOR_E6("E6");

        private final String colorName;

        ColorType(String colorName) {
            this.colorName = colorName;
        }

        public String getColorName() {
            return colorName;
        }

        public static ColorType getInstance(String colorName) {
            for (ColorType value : values()) {
                if (value.getColorName().equals(colorName)) {
                    return value;
                }
            }
            return COLOR_BWR;
        }
    }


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

    public static byte[] getCompressImage(BufferedImage bufferedImage, TemplateTypeBo templateTypeBo) {
        try {
            ImageIO.write(bufferedImage, "png", new File("D:\\JaProject\\Smart-card-platform\\webApp\\file\\bin\\1.png"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Integer packLen = templateTypeBo.getPackLen();
        Integer mode = templateTypeBo.getMode();
        String colorName = templateTypeBo.getColorName();
        ColorType colorType = ColorType.getInstance(colorName);
        Integer compressVer = templateTypeBo.getCompressVer();
        CompressType compressType = CompressType.getInstance(compressVer);
        String cardType = templateTypeBo.getCardType();
        byte[] imageBytes = new byte[0];
        switch (colorType) {
            case COLOR_E6:
                imageBytes = getImageBytesE6(bufferedImage, mode);
                break;
            case COLOR_7:
                if ("CK_074".equals(cardType) || "CK_040".equals(cardType)) {
                    imageBytes = getImageBytes7Color(bufferedImage, mode);
                } else {
                    imageBytes = getImageBytesE6(bufferedImage, mode);
                }
                break;
            case COLOR_BWRY:
                imageBytes = getImageBytesE5(bufferedImage, mode);
                break;
            case COLOR_BWR:
                if("CG_74".equals(cardType)){
                    imageBytes = getImageBytes(bufferedImage, 2);
                }else
                    imageBytes = getImageBytes(bufferedImage, mode);

                break;
            default:
                imageBytes = getImageBytes(bufferedImage, mode);
                break;
        }
        switch (compressType) {
            case COMPRESS_NAME_LZO:
                return ZipImageUtils.getZipImage(imageBytes, packLen);
            case COMPRESS_NAME_LZ4:
                return ZipImageUtils.getZipImageLz4(imageBytes, packLen);
            default:
                return imageBytes;
        }
    }

    public static byte[] getImageBytesE5(BufferedImage image, Integer mode) {
        if (mode == 5) {
            rotateImage(image);
        }
        int w = image.getWidth();
        int h = image.getHeight();
        int size = w * h;
        byte[] rawData = new byte[size / 4];
        int[] pixels = new int[size];
        image.getRGB(0, 0, w, h, pixels, 0, w);

        int index = 0;
        for (int i = 0; i < size; i += 4) {
            byte rgb1 = getE5Color(pixels[i]);
            byte rgb2 = getE5Color(pixels[i + 1]);
            byte rgb3 = getE5Color(pixels[i + 2]);
            byte rgb4 = getE5Color(pixels[i + 3]);
            rawData[index] = (byte) (rgb1 << 6 | rgb2 << 4 | rgb3 << 2 | rgb4);
            index++;
        }
        return rawData;
    }

    private static byte getE5Color(int pixel) {
        int r = (pixel & 0xff0000) >> 16;
        int g = (pixel & 0xff00) >> 8;
        int b = pixel & 0xff;

        int rr = r * r;
        int gg = g * g;
        int bb = b * b;

        int rr_ = (r - 255) * (r - 255);
        int gg_ = (g - 255) * (g - 255);
        int bb_ = (b - 255) * (b - 255);

        int dWhite = rr_ + gg_ + bb_;
        int dBlack = rr + gg + bb;
        int dRed = rr_ + gg + bb;
        int dYellow = rr_ + gg_ + bb;

        int[] colors = {dWhite, dBlack, dRed, dYellow};

        int desColor = dWhite;
        for (int color : colors) {
            desColor = Math.min(desColor, color);
        }

        if (desColor == dBlack) {
            return 0;
        } else if (desColor == dWhite) {
            return 1;
        } else if (desColor == dRed) {
            return 3;
        } else if (desColor == dYellow) {
            return 2;
        }
        return 0;
    }

    private static void rotateImage(BufferedImage origin) {
        int[] pixels = origin.getRGB(0, 0, origin.getWidth(), origin.getHeight(), null, 0, origin.getWidth());
        for (int i = 0; i < pixels.length / 2; i++) {
            int pixel = pixels[i];
            pixels[i] = pixels[pixels.length - 1 - i];
            pixels[pixels.length - 1 - i] = pixel;
        }
        origin.setRGB(0, 0, origin.getWidth(), origin.getHeight(), pixels, 0, origin.getWidth());
    }


    private static byte[] getImageBytes7Color(BufferedImage image, int mode) {
        int w = image.getWidth();
        int h = image.getHeight();
        int size = w * h;
        byte[] rawData = new byte[size / 2];
        int[] pixels = new int[size];
        image.getRGB(0, 0, w, h, pixels, 0, w);

        int index = 0;
        for (int i = 0; i < size; i += 2) {
            byte rgb1 = getRGB7Color(pixels[i]);
            byte rgb2 = getRGB7Color(pixels[i + 1]);
            rawData[index] = (byte) (rgb1 << 4 | rgb2);
            index++;
        }
        return rawData;
    }

    private static byte[] getImageBytesE6(BufferedImage image, int mode) {
        int w = image.getWidth();
        int h = image.getHeight();
        int size = w * h;
        byte[] rawData = new byte[size / 2];
        int[] pixels = new int[size];
        image.getRGB(0, 0, w, h, pixels, 0, w);

        int index = 0;
        for (int i = 0; i < size; i += 2) {
            byte rgb1 = getE6Color(pixels[i]);
            byte rgb2 = getE6Color(pixels[i + 1]);
            rawData[index] = (byte) (rgb1 << 4 | rgb2);
            index++;
        }
        return rawData;
    }

    private static byte getE6Color(int pixel) {
        int r = (pixel & 0xff0000) >> 16;
        int g = (pixel & 0xff00) >> 8;
        int b = pixel & 0xff;

        int rr = r * r;
        int gg = g * g;
        int bb = b * b;

        int rr_ = (r - 255) * (r - 255);
        int gg_ = (g - 255) * (g - 255);
        int bb_ = (b - 255) * (b - 255);

        int dWhite = rr_ + gg_ + bb_;
        int dBlack = rr + gg + bb;
        int dRed = rr_ + gg + bb;
        int dGreen = rr + gg_ + bb;
        int dBlue = rr + gg + bb_;
        int dYellow = rr_ + gg_ + bb;

        int[] colors = {dWhite, dBlack, dRed, dGreen, dBlue, dYellow};

        int desColor = dWhite;
        for (int color : colors) {
            desColor = Math.min(desColor, color);
        }

        if (desColor == dBlack) {
            return 0;
        } else if (desColor == dWhite) {
            return 1;
        } else if (desColor == dGreen) {
            return 6;
        } else if (desColor == dBlue) {
            return 5;
        } else if (desColor == dRed) {
            return 3;
        } else if (desColor == dYellow) {
            return 2;
        } else {
            return 0;
        }
    }

    private static byte getRGB7Color(int pixel) {
        int r = (pixel & 0xff0000) >> 16;
        int g = (pixel & 0xff00) >> 8;
        int b = pixel & 0xff;

        int rr = r * r;
        int gg = g * g;
        int bb = b * b;

        int rr_ = (r - 255) * (r - 255);
        int gg_ = (g - 255) * (g - 255);
        int bb_ = (b - 255) * (b - 255);

        int dWhite = rr_ + gg_ + bb_;
        int dBlack = rr + gg + bb;
        int dRed = rr_ + gg + bb;
        int dGreen = rr + gg_ + bb;
        int dBlue = rr + gg + bb_;
        int dYellow = rr_ + gg_ + bb;
        int dOrange = rr_ + (g - 128) * (g - 128) + bb;

        int[] colors = {dWhite, dBlack, dRed, dGreen, dBlue, dYellow, dOrange};

        int desColor = dWhite;
        for (int color : colors) {
            desColor = Math.min(desColor, color);
        }

        if (desColor == dBlack) {
            return 0;
        } else if (desColor == dWhite) {
            return 1;
        } else if (desColor == dGreen) {
            return 2;
        } else if (desColor == dBlue) {
            return 3;
        } else if (desColor == dRed) {
            return 4;
        } else if (desColor == dYellow) {
            return 5;
        } else if (desColor == dOrange) {
            return 6;
        } else {
            return 0;
        }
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
