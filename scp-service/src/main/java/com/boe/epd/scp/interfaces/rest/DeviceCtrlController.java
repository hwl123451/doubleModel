package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.service.ApApplication;
import com.boe.epd.scp.application.service.DeviceCtrlApplication;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * wifi设备
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 */
@PrivilegeCheck({SysRoleEnum.ROOT, SysRoleEnum.PLATFORM_ADMIN})
@Api(tags = "设备管理")
@Slf4j
@RestController
@RequestMapping("/deviceCtrl")
public class DeviceCtrlController {

    @Autowired
    private DeviceCtrlApplication deviceCtrlApplication;

    @Autowired
    private ApApplication apApplication;


    @DeleteMapping("deleteCards")
    @ApiOperation("批量删除桌牌")
    public ResultBody<Boolean> deleteCards(@RequestBody List<String> ids) {
        if(CollectionUtils.isEmpty(ids))
            return ResultBody.failed(ResultCode.PARAMS_ERROR);

        deviceCtrlApplication.deleteCards(ids);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("deleteAps")
    @ApiOperation("批量删除ap")
    public ResultBody<Boolean> deleteAps(@RequestBody List<String> ids) {
        if(CollectionUtils.isEmpty(ids))
            return ResultBody.failed(ResultCode.PARAMS_ERROR);

        apApplication.remove(ids);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("deleteWifiDevices")
    @ApiOperation("批量删除门牌")
    public ResultBody<Boolean> deleteWifiDevices(@RequestBody List<Integer> ids) {
        if(CollectionUtils.isEmpty(ids))
            return ResultBody.failed(ResultCode.PARAMS_ERROR);

        deviceCtrlApplication.deleteWifiDevices(ids);
        return ResultBody.ok().data(true);
    }




}
