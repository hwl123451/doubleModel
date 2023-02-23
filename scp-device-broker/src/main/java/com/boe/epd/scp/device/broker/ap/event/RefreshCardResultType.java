package com.boe.epd.scp.device.broker.ap.event;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum RefreshCardResultType {
    /**
     * OK : success, NG: fail
     */
    OK, NG, RESPONSE,TIME_OUT,DOWNLOAD_ERROR;
}
