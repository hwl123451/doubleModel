package com.boe.epd.scp.application.criteria;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/16 10:23
 */
@Data
@Builder
public class UpgradeListCriteria extends PageCriteria{
    private String version;
    private String type;
    private List<String> userIds;
}
