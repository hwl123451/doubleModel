package com.boe.epd.scp.application.criteria;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/17 17:41
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DocumentCriteria extends PageCriteria{
    private String title;
    private String lang;
}
