package com.boe.epd.scp.device.broker.tcp;

/**
 * @author 10064858
 * @date 2024/11/13 9:31
 */
public interface NettySendCallback {
    void finish(boolean success);

    Boolean getState();
}
