package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.service.PlatformSettingApplication;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.dto.PlatformSettingDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author JessieLzx
 * @since  2022/2/8
 */
@Api(tags = "LOGO及系统名称切换")
@Slf4j
@RestController
@RequestMapping("/platform")
public class PlatformSettingController {

    @Autowired
    private PlatformSettingApplication platformSettingApplication;

    @ApiOperation("LOGO及系统名称切换")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    @PostMapping
    public ResultBody<Integer> addOrUpdate(@RequestParam(value = "file", required = false) MultipartFile file, @RequestParam String title) {
        Integer res = platformSettingApplication.addOrUpdate(file, title);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取LOGO及系统名称")
    @PrivilegeCheck({SysRoleEnum.NORMAL_USER, SysRoleEnum.NORMAL_ADMIN})
    @GetMapping
    public ResultBody<PlatformSettingDto> getByNormalAdminId() {
        PlatformSettingDto dto = platformSettingApplication.getByNormalAdminId();
        return ResultBody.ok().data(dto);
    }

}
