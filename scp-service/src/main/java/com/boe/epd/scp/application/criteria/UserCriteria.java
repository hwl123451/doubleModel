package com.boe.epd.scp.application.criteria;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * @author panhong
 * @date 2022/1/26 10:14
 */
@Data
public class UserCriteria {

    @ApiModelProperty(value = "用户名")
    @ExcelProperty(value = "用户名", index = 0)
    @ColumnWidth(20)
    @Size(min = 4, max = 20, message = "用户名长度限制在4-20个字符")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @ApiModelProperty(value = "密码")
    @ExcelIgnore
    private String password;

    @ApiModelProperty(value = "所属角色")
    @ExcelIgnore
    private String role;

/*    @ApiModelProperty(value = "真实姓名")
    @ExcelProperty(value = "真实姓名", index = 1)
    @ColumnWidth(20)
    private String realName;

    @ApiModelProperty(value = "手机号")
    @ExcelProperty(value = "手机号", index = 2)
    @ColumnWidth(20)
    private String phone;*/

    @ApiModelProperty(value = "备注1")
    @ExcelProperty(value = "备注1", index = 1)
    @ColumnWidth(100)
    private String remark1;

    @ApiModelProperty(value = "备注2")
    @ExcelProperty(value = "备注2", index = 2)
    @ColumnWidth(100)
    private String remark2;

}
