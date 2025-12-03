package com.boe.epd.scp.application.criteria;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.File;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 11:41
 */
@Data
public class UpgradePackageCriteria {
    @ApiModelProperty(value = "版本号")
    @ColumnWidth(20)
    @Size(max = 20, message = "版本号长度不能超过20个字符")
    @NotBlank(message = "版本号不能为空")
    private String version;

    @ApiModelProperty(value = "类型")
    @NotBlank(message = "类型不能为空")
    private String type;

    @ApiModelProperty(value = "芯片类型")
    private String fwType;
    @ApiModelProperty(value = "设备类型，是双模还是普通，双模填double，其余不填，默认不填")
    private String deviceType;

    @ApiModelProperty(value = "文件名称,如果是双模设备，wifi文件")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;


    @ApiModelProperty(value = "文件名称,如果是双模设备，蓝牙文件")
    private String bluetoothFileName;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "是否覆盖 0-不覆盖 1-覆盖")
    private Integer cover;

    @ApiModelProperty(value = "是否可用 0-不可用 1-可用")
    private Integer isValid;



}
