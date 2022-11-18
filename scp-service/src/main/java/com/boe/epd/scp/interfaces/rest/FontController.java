package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.service.FontApplication;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/2/16
 */
@Api(tags = "模板字体库查询")
@Slf4j
@RestController
@RequestMapping("/font")
public class FontController {

    @Autowired
    private FontApplication fontApplication;

    @ApiOperation("模板字体库查询")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    @GetMapping
    public ResultBody<List<String>> getFonts() {
        List<String> list = fontApplication.getFonts();
        return ResultBody.ok().data(list);
    }

}
