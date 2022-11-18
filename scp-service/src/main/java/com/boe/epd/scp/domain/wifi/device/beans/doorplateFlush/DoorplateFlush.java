package com.boe.epd.scp.domain.wifi.device.beans.doorplateFlush;

import lombok.Data;

/**
 * @author: caoxuhao
 * @Date: 2022/1/19 10:51
 */
@Data
public class DoorplateFlush {

    private Integer id;
    private String name;
    private String doorplateTemplateId;
    private String previewPath;
    private Integer cards;
    private Integer epdsize;
}
