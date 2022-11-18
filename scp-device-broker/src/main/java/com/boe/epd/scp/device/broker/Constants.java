package com.boe.epd.scp.device.broker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
public class Constants {
    public static final String EMPTY_MAC = "00 00 00 00 00 00";
    public static final String R_SER_ID_PREFIX = "r";
    public static final String SC_SER_ID_PREFIX = "sc";
    public static final String SD_SER_ID_PREFIX = "sd";
}
