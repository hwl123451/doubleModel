package com.boe.epd.scp.repository.qo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WifiDeviceListQo {

    private String name;

    private String mac;

    private List<String> epdsize;

    private Integer devStatus;

    private List<String> userIds;

}
