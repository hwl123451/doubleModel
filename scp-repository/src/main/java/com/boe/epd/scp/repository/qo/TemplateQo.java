package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Builder
@Data
public class TemplateQo {

    private String screenType;

    private String name;

    private String path;

    private List<String> userIds;

}
