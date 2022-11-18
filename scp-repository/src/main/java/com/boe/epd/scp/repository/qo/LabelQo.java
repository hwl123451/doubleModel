package com.boe.epd.scp.repository.qo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Builder
@Data
public class LabelQo {

    private String name;

    private String imei;

    private String screenType;

    private String status;

    private List<String> apMacs;

}
