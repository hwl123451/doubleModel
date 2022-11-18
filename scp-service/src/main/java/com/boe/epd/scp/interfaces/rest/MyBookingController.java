package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.ConferenceCriteria;
import com.boe.epd.scp.application.criteria.ConferenceTemplateAndCardsCriteria;
import com.boe.epd.scp.application.service.ConferenceApplication;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.dto.BookingDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.MyBookingDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.qo.MyBookingConferenceQo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会议预约
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 */
@PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
@Api(tags = "我的预约")
@Slf4j
@RestController
@RequestMapping("/myBooking")
public class MyBookingController {

    @Autowired
    private ConferenceApplication conferenceApplication;

    @GetMapping
    @ApiOperation("查询我的会议列表")
    public ResultBody<Map<String, List<MyBookingDto>>> list(MyBookingConferenceQo qo) {
        Map<String, List<MyBookingDto>> map = conferenceApplication.list(qo);
        return ResultBody.ok().data(map);
    }

    @GetMapping("/devices")
    @ApiOperation("查询会议设备信息")
    public ResultBody<List<BookingDeviceDto>> devices(@RequestParam Integer id) {
        List<BookingDeviceDto> devices = conferenceApplication.devices(id);
        return ResultBody.ok().data(devices);
    }

    @GetMapping("/finish")
    @ApiOperation("结束会议")
    public ResultBody<Void> finish(@RequestParam Integer id) {
        conferenceApplication.finish(id);
        return ResultBody.ok();
    }

}
