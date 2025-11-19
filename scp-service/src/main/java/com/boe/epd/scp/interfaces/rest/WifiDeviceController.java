package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.WifiDeviceCriteria;
import com.boe.epd.scp.application.criteria.WifiDeviceListCriteria;
import com.boe.epd.scp.application.service.WifiDeviceApplication;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * wifi设备
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 */
@PrivilegeCheck({SysRoleEnum.ROOT, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.NORMAL_ADMIN})
@Api(tags = "wifi设备")
@Slf4j
@RestController
@RequestMapping("/wifiDevice")
public class WifiDeviceController {

    @Autowired
    private WifiDeviceApplication wifiDeviceApplication;

    @PostMapping
    @ApiOperation("添加设备")
    public ResultBody<Integer> add(@RequestBody WifiDeviceCriteria criteria) {
        int res = wifiDeviceApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @PatchMapping
    @ApiOperation("编辑设备")
    public ResultBody<Boolean> update(@RequestBody WifiDeviceCriteria criteria) {
        wifiDeviceApplication.update(criteria);
        return ResultBody.ok().data(true);
    }

    @AuthorizationCheck
    @PostMapping("/all")
    @ApiOperation("设备列表")
    public ResultBody<PageResponseDto<WifiDeviceDto>> page(@RequestBody WifiDeviceListCriteria criteria) {
        System.out.println(criteria);
        PageResponseDto<WifiDeviceDto> pageResponseDto = wifiDeviceApplication.page(criteria);
        return pageResponseDto != null && CollectionUtils.isNotEmpty(pageResponseDto.getList())
                ? ResultBody.ok().data(pageResponseDto) : ResultBody.ok();
    }

    @DeleteMapping("{id}")
    @ApiOperation("删除设备")
    public ResultBody<Boolean> delete(@PathVariable("id") Integer id) {
        if(id == null)
            return ResultBody.failed(ResultCode.PARAMS_ERROR);

        wifiDeviceApplication.delete(id);
        return ResultBody.ok().data(true);
    }


}
