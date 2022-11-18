package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.PersonalSettingCriteria;
import com.boe.epd.scp.application.service.PersonalSettingApplication;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author JessieLzx
 * @since  2022/2/8
 */
@Api(tags = "个人设置")
@Slf4j
@RestController
@RequestMapping("/personal")
public class PersonalSettingController {

    @Autowired
    private PersonalSettingApplication personalSettingApplication;

    @ApiOperation("个人设置")
    @PrivilegeCheck({SysRoleEnum.NORMAL_USER, SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PutMapping
    public ResultBody<Integer> resetPersonalSetting(@RequestBody PersonalSettingCriteria criteria) {
        Integer res = personalSettingApplication.resetPersonalSetting(criteria);
        return ResultBody.ok().data(res);
    }
}
