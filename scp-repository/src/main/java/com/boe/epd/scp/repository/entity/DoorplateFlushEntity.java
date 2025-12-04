package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * 门牌刷新
 * @author: caoxuhao
 * @Date: 2022/1/14 9:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoorplateFlushEntity extends BaseEntitiy{

    @Id
    private Integer id;

    /**wifi门牌模板id*/
    private String doorplateTemplateId;

    /**任务名称*/
    private String name;

    /**预览图地址*/
    private String previewPath;

    /** 设备尺寸 0:9.7寸 1:12.2寸 2: 7.4寸*/
    private String epdsize;

    /**wifi门牌总数量*/
    private Integer cards;

    /**成功刷新的门牌数*/
    private Integer okCards;



    private String reportId;

    private LocalDateTime updateTime1;

}
