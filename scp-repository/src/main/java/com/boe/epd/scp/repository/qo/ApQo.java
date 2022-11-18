package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/20 14:31
 */
@Builder
@Data
public class ApQo {

    private List<String> ids;
    private String imei;
    private Integer status;
    private List<String> userIds;
    private String tips;
}
