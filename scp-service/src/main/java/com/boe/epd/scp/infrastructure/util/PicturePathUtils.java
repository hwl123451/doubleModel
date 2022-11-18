package com.boe.epd.scp.infrastructure.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * @author: caoxuhao
 * @Date: 2022/2/10 17:27
 */
@Component
public class PicturePathUtils {

    @Value("${application.bin-path}")
    private String imagePath;

    @Value("${application.upgrade-path}")
    private String upgradePath;

    /**
     * 获取门牌图片的根路径
     *
     * @param mac
     * @return
     */
    public String getDoorplateRootPath(String mac) {
        String macTmp = mac.replaceAll(" ", "");
        return imagePath + File.separator + "doorplate" + File.separator + macTmp.toLowerCase() + File.separator;
    }

    /**
     * 获取预定会议室的门牌图片路径
     * 公共路径 + /doorplate/mac/schedule/#{conferenceRoomId}.bin
     *
     * @return
     */
    public String getDoorplatePathSchedule(String mac, int conferenceRoomId) {
        return getDoorplateRootPath(mac) + "schedule" + File.separator + conferenceRoomId + ".bin";
    }

    /**
     * 获取手动刷新的门牌图片路径
     * 公共路径 + /doorplate/mac/manual/#{doorplateFlushId}.bin
     *
     * @return
     */
    public String getDoorplatePathManual(String mac, int doorplateFlushId) {
        return getDoorplateRootPath(mac) + "manual" + File.separator + doorplateFlushId + ".bin";
    }

    public String getCardPath(String mac) {
        String macTmp = mac.replaceAll(" ", "");
        return imagePath + File.separator + macTmp.toLowerCase() + ".bin";
    }

    public String getUpgradeFileRootPath(String mac) {
        String macTmp = mac.replaceAll(" ", "");
        return upgradePath + File.separator + macTmp.toLowerCase() +File.separator;
    }
}
