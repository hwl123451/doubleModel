package com.boe.epd.scp.infrastructure.util;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class MacUtils {
    public static final String PATTERN1 = "^([0-9a-fA-F]{2})(([0-9a-fA-F]{2}){5})$";
    public static final String PATTERN2 = "^([0-9a-fA-F]{2})(([/\\s:-][0-9a-fA-F]{2}){5})$";
    private static final String MAC_STRING = "0123456789ABCDEFabcdef";

    public static boolean isMac(String mac) {
        return mac.matches(PATTERN1) || mac.matches(PATTERN2);
    }

    public static String format(String mac, boolean lowerCase, String separator) {
        if (!isMac(mac)) {
            throw new IllegalArgumentException("MAC is illegal : " + mac);
        }
        StringBuilder builder = new StringBuilder();
        int j = 0;
        for (int i = 0; i < mac.length(); i++) {
            if (MAC_STRING.indexOf(mac.charAt(i)) >= 0) {
                builder.append(mac.charAt(i));
                if (j % 2 == 1 && i < mac.length() - 1 && separator != null) {
                    builder.append(separator);
                }
                j++;
            }
        }
        return lowerCase ? builder.toString().toLowerCase() : builder.toString().toUpperCase();
    }

}
