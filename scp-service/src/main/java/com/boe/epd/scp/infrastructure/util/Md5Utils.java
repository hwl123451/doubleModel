package com.boe.epd.scp.infrastructure.util;

import org.bouncycastle.crypto.digests.MD5Digest;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class Md5Utils {
    public static String digestHexString(String str) {
        MD5Digest md5Digest = new MD5Digest();
        byte[] inputBytes = str.getBytes(StandardCharsets.UTF_8);
        md5Digest.update(inputBytes, 0, inputBytes.length);
        byte[] digestBytes = new byte[md5Digest.getDigestSize()];
        md5Digest.doFinal(digestBytes, 0);
        return Hex.toHexString(digestBytes);
    }
}
