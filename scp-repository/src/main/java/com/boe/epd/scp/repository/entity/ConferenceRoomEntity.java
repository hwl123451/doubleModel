package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author panhong
 * @date 2022/1/14 15:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConferenceRoomEntity extends BaseEntitiy {

    /**
     * 主键id
     */
    private Integer id;

    /**
     * 会议室名称
     */
    private String roomName;

    /**
     * 会议室类型 1-大型 2-中型 3-小型
     */
    private Integer type;

    /**
     * 容纳人数
     */
    private Integer capacity;

    /**
     * 会议室位置
     */
    private String address;

    /**
     * 会议室配置
     */
    private String roomConfig;

    /**
     * 会议室负责人
     */
    private String contact;

    /**
     * 联系电话
     */
    private String contactPhone;

    /**
     * 删除标志 0-否 1-是
     */
    private Integer isDelete;

    /**
     * 创建人
     */
    private String userId;

}
