package com.boe.epd.scp.repository.qo;

import lombok.Data;

import java.util.List;

/**
 * @author caoxuhao
 */
@Data
public class WifiDeviceFlushListQo {

    private String name;

    private List<String> userIds;
}
