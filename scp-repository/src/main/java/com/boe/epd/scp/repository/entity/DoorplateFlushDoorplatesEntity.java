package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * 门牌刷新与门牌关联表
 * @author: caoxuhao
 * @Date: 2022/1/14 9:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoorplateFlushDoorplatesEntity extends BaseEntitiy{

    @Id
    private Integer id;

    /**wifi门牌刷新表id*/
    private Integer doorplateFlushId;

    /**wifi门牌表id*/
    private Integer doorplateId;

    /**刷新时间*/
    private LocalDateTime flushTime;

    /**模板参数*/
    private String stringBlocks;

    /** 刷新状态 0刷新中 1成功 2失败*/
    private Integer status;




}
