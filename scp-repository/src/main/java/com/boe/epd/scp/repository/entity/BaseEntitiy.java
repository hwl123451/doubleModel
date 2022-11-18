package com.boe.epd.scp.repository.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/1/14 9:52
 */
@Data
public class BaseEntitiy {

    /**
     * 创建时间
     */
    protected LocalDateTime createTime;
    /**
     * 创建人名称
     */
    protected String createBy;
    /**
     * 创建人
     */
    protected String userId;

    /**
     * 更新时间
     */
    protected LocalDateTime updateTime;
    /**
     * 修改人名称
     */
    protected String updateBy;
    /**
     * 更新人id
     */
    protected String updateUserId;

}
