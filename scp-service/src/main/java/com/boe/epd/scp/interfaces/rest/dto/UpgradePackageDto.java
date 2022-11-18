package com.boe.epd.scp.interfaces.rest.dto;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 11:47
 */
@ApiModel("UpgradePackageDto")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpgradePackageDto {
    @ApiModelProperty(value = "id")
    private Integer id;

    @ApiModelProperty(value = "版本号")
    @ColumnWidth(20)
    @Size(max = 20, message = "版本号长度不能超过20个字符")
    @NotBlank(message = "版本号不能为空")
    private String version;

    @ApiModelProperty(value = "类型 A-A类 B-B类 C-C类 D-D类")
    @NotBlank(message = "类型不能为空")
    private String type;

    @ApiModelProperty(value = "文件名称")
    private String fileName;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "是否可用")
    private Integer isValid;

    @ApiModelProperty(value = "上传时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private LocalDateTime createTime;
}
