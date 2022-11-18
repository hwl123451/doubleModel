package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.ApCriteria;
import com.boe.epd.scp.application.criteria.ApPageCriteria;
import com.boe.epd.scp.application.service.ApApplication;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.ApDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author panhong
 * @date 2022/1/19 15:23
 */
@Api(tags = "ap设备管理")
@Slf4j
@PrivilegeCheck({SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
@RestController
@RequestMapping("/ap")
public class ApController {

    @Autowired
    private ApApplication apApplication;

    @ApiOperation("添加ap设备")
    @PostMapping
    public ResultBody<Integer> add(@Valid @RequestBody ApCriteria criteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }

        if (!MacUtils.isMac(criteria.getMac())) {
            throw new BusinessException(ResultCode.AP_MAC_FORMAT_WRONG);
        }

        Integer res = apApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("删除ap设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "ap设备id", dataType = "String", required = true)
    })
    @DeleteMapping("/{id}")
    public ResultBody<Integer> remove(@PathVariable String id) {
        List<String> ids = Arrays.asList(id);
        Integer res = apApplication.remove(ids);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("批量删除ap设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "map", value = "ap设备ids", required = true, dataType = "Map")
    })
    @DeleteMapping("/batch")
    public ResultBody<Integer> batchRemove(@RequestBody Map<String, List<String>> map) {
        List<String> ids = map.get("ids");
        Integer res = apApplication.remove(ids);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("编辑ap设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "ap设备id", required = true, dataType = "String"),
            @ApiImplicitParam(name = "map", value = "备注", required = true, dataType = "Map")
    })
    @PutMapping("/{id}")
    public ResultBody<Integer> edit(@PathVariable String id,
                                    @RequestBody Map<String, String> map) {
        String tips = map.get("tips");
        Integer res = apApplication.edit(id, tips);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取ap设备(分页)")
    @AuthorizationCheck
    @PostMapping("/page")
    public ResultBody<PageResponseDto<ApDto>> page(@RequestBody ApPageCriteria criteria) {
        PageResponseDto<ApDto> pageInfo = apApplication.page(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("获取ap设备信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "ap设备id", required = true, dataType = "String")
    })
    @GetMapping("/{id}")
    public ResultBody<ApDto> get(@PathVariable String id) {
        ApDto dto = apApplication.get(id);
        return ResultBody.ok().data(dto);
    }

}
