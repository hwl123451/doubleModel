package com.boe.epd.scp.interfaces.rest;

import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.criteria.WifiDeviceReportCriteria;
import com.boe.epd.scp.application.service.WifiDeviceBrokerApplication;
import com.boe.epd.scp.repository.enums.WifiDeviceReportTypeEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * wifi设备
 *
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 * wifi下发图片路径
 * 会议预约产生的图：公共路径 + /doorplate/mac/schedule/#{conferenceRoomId}_{conferenceId}.bin
 * 手动刷新产生的图：公共路径 + /doorplate/mac/manual/#{doorplateFlushId}.bin
 */
@Api(tags = "wifi设备上报")
@Slf4j
@RestController
@RequestMapping("/wifi")
public class WifiDeviceBrokerController {

    @Autowired
    private WifiDeviceBrokerApplication wifiDeviceBrokerApplication;

    @PostMapping("/report")
    @ApiOperation("上报")
    public void report(@RequestBody WifiDeviceReportCriteria criteria, HttpServletResponse response) {
        log.info("Received wifi device report : " + JSON.toJSONString(criteria));
        if (criteria.getDownload() != null) {
            log.info("Received wifi device [{}] download response : {}", criteria.getMac(), criteria.getDownload());
            if (WifiDeviceReportTypeEnum.RESPONSE_OK.getName().equalsIgnoreCase(criteria.getDownload())) {
                wifiDeviceBrokerApplication.responseOk(criteria.getMac());
                wifiDeviceBrokerApplication.cleanFileCache(criteria.getMac());
            }
            return;
        }
        if (WifiDeviceReportTypeEnum.getInstance(criteria.getIntent())
                == WifiDeviceReportTypeEnum.NETWORK_SUCCESS) {
            wifiDeviceBrokerApplication.networkSuccess(criteria, response);
        } else if (WifiDeviceReportTypeEnum.getInstance(criteria.getIntent())
                == WifiDeviceReportTypeEnum.SEARCH_IMAGE) {
            wifiDeviceBrokerApplication.reportAndFetch(criteria, response);
        }
    }

}
