package com.boe.epd.scp.repository.bo.meeting;

import lombok.Data;

/**
 * @author panhong
 * @date 2022/1/24 15:16
 */
@Data
public class MeetingTemplateBo {

    /**
     * 刷新任务主键id
     */
    private String id;

    private String cardMac;

    private String meetingCardId;

    private String stringBlocks;

    private String blocks;

    private Integer screenSize;

    private String bgImgName;

    private String userId;

}
