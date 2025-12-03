package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 14:21
 */
@Builder
@Data
public class UpgradePackageQo {
    private String version;
    private String type;
    private List<String> userIds;
    private Integer isValid;
}
