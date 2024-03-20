package com.boe.epd.scp.application.criteria;

import lombok.Data;

import java.util.List;

/**
 * @author 10064858
 * @date 2024/3/13 11:26
 */
@Data
public class OptimizeImageCriteria {
    private String image;
    private List<ColorItem> colors;

    @Data
    public static class ColorItem {
        private String name;
        private Integer value;
    }
}
