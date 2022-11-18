package com.boe.epd.scp.image.engine.util;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ZipImageUtils {

    public static byte[] getZipImage(byte[] imageBytes, int packLen) {
        int imgLen = imageBytes.length;
        byte[] zipBytes = new byte[imgLen + imgLen / 10];
        if (imageBytes.length < packLen) {
            return zipBytes;
        }
        int pos = 0;
        int pos1 = 0;
        int packNum = (imgLen - 1) / packLen + 1;
        for (int i = 0; i < packNum; ++i) {
            packLen = i == packNum - 1 ? imgLen - i * packLen : packLen;
            byte[] t1 = new byte[packLen];
            System.arraycopy(imageBytes, pos1, t1, 0, packLen);
            pos1 += packLen;
            t1 = compress(t1);
            System.arraycopy(t1, 0, zipBytes, pos, t1.length);
            pos += t1.length;
        }
        byte[] zipImage = new byte[pos + 5];
        zipImage[0] = (byte) ((imgLen & 16711680) >> 16);
        zipImage[1] = (byte) ((imgLen & '\uff00') >> 8);
        zipImage[2] = (byte) (imgLen & 255);
        System.arraycopy(zipBytes, 0, zipImage, 3, pos);
        return zipImage;
    }

    private static byte[] compress(byte[] data) {
        int packLen = data.length;
        MiniLzoUtils.MInt compDataLen = new MiniLzoUtils.MInt();
        byte[] compData = new byte[packLen + 512];
        int[] dir = new int[packLen + '\uf000'];
        MiniLzoUtils.compress(data, packLen, compData, compDataLen, dir);
        byte[] zipData = new byte[compDataLen.v + 2];
        zipData[0] = (byte)(compDataLen.v >> 8 & 255);
        zipData[1] = (byte)(compDataLen.v & 255);
        System.arraycopy(compData, 0, zipData, 2, compDataLen.v);
        return zipData;
    }
}
