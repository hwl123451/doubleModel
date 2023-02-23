package com.boe.epd.scp.image.engine.util;

import net.jpountz.lz4.LZ4Compressor;
import net.jpountz.lz4.LZ4Factory;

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

    public static byte[] getZipImageLz4(byte[] source, int packLen) {
        int index = 0;
        int srcLen = source.length;
        int comIndex = 3;
        byte[] tempData = new byte[srcLen + srcLen / 2];

        tempData[0] = (byte) ((srcLen & 0xff0000) >> 16);
        tempData[1] = (byte) ((srcLen & 0xff00) >> 8);
        tempData[2] = (byte) (srcLen & 0xff);

        while (index < srcLen) {
            int len = Math.min(packLen, srcLen - index);
            byte[] vs = new byte[len];
            System.arraycopy(source, index, vs, 0, len);
            byte[] comData = compressData(vs);
            int comLen = comData.length;
            tempData[comIndex] = (byte) ((comLen & 0xff00) >> 8);
            tempData[comIndex + 1] = (byte) (comLen & 0xff);
            System.arraycopy(comData, 0, tempData, comIndex + 2, comLen);
            comIndex += comLen + 2;
            index += len;
        }
        byte[] target = new byte[comIndex];
        System.arraycopy(tempData, 0, target, 0, comIndex);
        return target;
    }

    private static byte[] compressData(byte[] data) {
        LZ4Factory factory = LZ4Factory.safeInstance();
        final int decompressedLength = data.length;
        LZ4Compressor compressor = factory.highCompressor();
        int maxCompressedLength = compressor.maxCompressedLength(decompressedLength);
        byte[] compressed = new byte[maxCompressedLength];
        int compressedLength = compressor.compress(data, 0, decompressedLength, compressed, 0, maxCompressedLength);
        byte[] compressedData = new byte[compressedLength];
        System.arraycopy(compressed, 0, compressedData, 0, compressedLength);
        return compressedData;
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
