package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.*;
import com.boe.epd.scp.application.service.WifiDeviceApplication;
import com.boe.epd.scp.application.service.WifiDeviceFlushApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateflushInfoDto;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceFlushDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceFlushDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * wifi设备刷新
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 */
@PrivilegeCheck({SysRoleEnum.NORMAL_USER, SysRoleEnum.NORMAL_ADMIN})
@Api(tags = "wifi设备刷新")
@Slf4j
@RestController
@RequestMapping("/wifiDeviceFlush")
public class WifiDeviceFlushController {

    @Autowired
    private WifiDeviceFlushApplication wifiDeviceFlushApplication;

    @PostMapping
    @ApiOperation("保存任务")
    public ResultBody<Integer> save(@RequestBody WifiDeviceFlushCriteria criteria) {
        if (wifiDeviceFlushApplication.isExceed()){
            throw new BusinessException(ResultCode.EXCEED_LIMITS);
        }
        int res = wifiDeviceFlushApplication.save(criteria);
        return ResultBody.ok().data(res);
    }

    @PatchMapping
    @ApiOperation("编辑任务")
    public ResultBody<Boolean> update(@RequestBody WifiDeviceFlushCriteria criteria) {
        wifiDeviceFlushApplication.update(criteria);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("{id}")
    @ApiOperation("删除任务")
    public ResultBody<Boolean> delete(@PathVariable("id") Integer id) {
        if(id == null)
            return ResultBody.failed(ResultCode.PARAMS_ERROR);

        wifiDeviceFlushApplication.delete(id);
        return ResultBody.ok().data(true);
    }

    @AuthorizationCheck
    @GetMapping
    @ApiOperation("列表")
    public ResultBody<PageResponseDto<WifiDeviceFlushDto>> page(WifiDeviceFlushListCriteria criteria) {
        PageResponseDto<WifiDeviceFlushDto> pageResponseDto = wifiDeviceFlushApplication.page(criteria);
        return pageResponseDto != null && CollectionUtils.isNotEmpty(pageResponseDto.getList())
                ? ResultBody.ok().data(pageResponseDto) : ResultBody.ok();
    }

    @PostMapping("flush")
    @ApiOperation("刷新")
    public ResultBody<Boolean> flush(@RequestBody WifiFlushCriteria criteria) {
        //等待1s


        wifiDeviceFlushApplication.flush(criteria);
        return ResultBody.ok().data(true);
    }

    @GetMapping("flushInfo/{id}")
    @ApiOperation("实时查询任务状态")
    public ResultBody<List<DoorplateflushInfoDto>> flushInfo(@PathVariable("id") Integer id) {
        List<DoorplateflushInfoDto> list = wifiDeviceFlushApplication.flushInfo(id);
        return ResultBody.ok().data(list);
    }

    @GetMapping("detail/{id}")
    @ApiOperation("详情")
    public ResultBody<WifiDeviceFlushDetailDto> detail(@PathVariable("id") Integer id) {
        WifiDeviceFlushDetailDto dto = wifiDeviceFlushApplication.detail(id);
        return ResultBody.ok().data(dto);
    }

}
