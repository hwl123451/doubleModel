package com.boe.epd.scp.scheduler.util;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class CardUtil {
    public static String refreshStatus2Side(int status) {
        return status == 2 ? "ab" : status == 1 ? "b" : "a";
    }
}
