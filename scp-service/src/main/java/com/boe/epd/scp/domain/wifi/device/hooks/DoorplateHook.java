package com.boe.epd.scp.domain.wifi.device.hooks;

/**
 * @author: caoxuhao
 * @Date: 2022/3/16 16:30
 */
public interface DoorplateHook {

    /**
     * 删除门牌前的回调
     * @param doorplateId
     */
    default void beforeDeleteDoorplateCallback(int doorplateId){};

    /**
     * 删除门牌后的回调
     * @param doorplateId
     */
    default void afterDeleteDoorplateCallback(int doorplateId){};
}
