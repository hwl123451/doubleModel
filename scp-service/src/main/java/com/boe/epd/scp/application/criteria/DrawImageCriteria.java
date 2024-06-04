package com.boe.epd.scp.application.criteria;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import java.util.List;

/**
 * @author 10064858
 * @date 2024/2/21 9:26
 */
@Data
public class DrawImageCriteria {
    @ApiModelProperty("背景图宽")
    @Min(value = 1, message = "分辨率值无效")
    private Integer width;
    @ApiModelProperty("背景图高")
    @Min(value = 1, message = "分辨率值无效")
    private Integer height;
    private List<Item> items;

    @Data
    public static class Item {
        @ApiModelProperty("元素类型，0：文字，1：矩形，2：圆形，3：图片")
        private Integer type;
        private Integer color;
        private Integer border;
        private Integer fillColor;
        private Integer area;
        private Integer x;
        private Integer y;
        private Integer w;
        private Integer h;
        private Integer radius;
        private String image;
        private String text;
        private Integer fontSize;
        private String fontName;
    }
}
