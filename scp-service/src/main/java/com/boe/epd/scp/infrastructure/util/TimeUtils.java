package com.boe.epd.scp.infrastructure.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Date;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class TimeUtils {
    public static String formatLocalDateTime(LocalDateTime localDateTime, String format) {
        return localDateTime.format(new DateTimeFormatterBuilder().appendPattern(format).toFormatter());
    }

    public static LocalDateTime date2LocalDateTime(Date date){
        if(date == null)
            return null;

        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    public static Date localDateTime2date(LocalDateTime time){
        if(time == null)
            return null;

        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }

}
