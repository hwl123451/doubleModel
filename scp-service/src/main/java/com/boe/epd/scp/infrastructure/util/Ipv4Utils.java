package com.boe.epd.scp.infrastructure.util;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class Ipv4Utils {
    private static final String IPV4_REGEX = "((\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3})";

    public static boolean isSameSegment(String ip1, String ip2, int mask) {
        if (!isValid(ip1) || !isValid(ip2)) {
            return false;
        }
        return (mask & getIpValue(ip1)) == (mask & getIpValue(ip2));
    }

    public static boolean isValid(String addr) {
        return !StringUtils.isEmpty(addr) && Pattern.matches(IPV4_REGEX, addr.trim());
    }

    public static int getIpValue(String ipOrMask) {
        byte[] addr = getIpBytes(ipOrMask);
        int addrValue = addr[3] & 0xFF;
        addrValue |= ((addr[2] << 8) & 0xFF00);
        addrValue |= ((addr[1] << 16) & 0xFF0000);
        addrValue |= ((addr[0] << 24) & 0xFF000000);
        return addrValue;
    }

    public static byte[] getIpBytes(String ipOrMask) {
        String[] addrs = ipOrMask.split("\\.");
        int length = addrs.length;
        byte[] addr = new byte[length];
        for (int index = 0; index < length; index++) {
            addr[index] = (byte) (Integer.parseInt(addrs[index]) & 0xff);
        }
        return addr;
    }
}
