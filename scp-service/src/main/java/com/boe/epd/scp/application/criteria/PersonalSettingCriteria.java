package com.boe.epd.scp.application.criteria;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author JessieLzx
 * @since 2022/2/8
 */
@Data
public class PersonalSettingCriteria {

    @ApiModelProperty(value = "用户名")
    private String username;

    @ApiModelProperty(value = "原密码")
    private String formerPassword;

    @ApiModelProperty(value = "现密码")
    private String currentPassword;

    /*   @ApiModelProperty(value = "真实姓名")
       private String realName;

       @ApiModelProperty(value = "手机号")
       private String phone;*/
    @ApiModelProperty(value = "备注1")
    private String remark1;

    @ApiModelProperty(value = "备注2")
    private String remark2;

}
