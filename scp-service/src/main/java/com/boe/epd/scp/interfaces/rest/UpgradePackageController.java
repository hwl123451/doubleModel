package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.*;
import com.boe.epd.scp.application.service.TemplateApplication;
import com.boe.epd.scp.application.service.UpgradePackageApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.UpgradePackageDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.qo.UpgradePackageQo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 11:36
 */
@Api(tags = "升级包管理")
@Slf4j
@RestController
@RequestMapping("/package")
public class UpgradePackageController {
    @Autowired
    private UpgradePackageApplication upgradePackageApplication;

    @ApiOperation("上传文件")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/upload")
    public ResultBody<String> upload(@RequestParam("file") MultipartFile file) {
        String path = upgradePackageApplication.upload(file);
        return ResultBody.ok().data(path);
    }

    @ApiOperation("新增升级文件")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/add")
    public ResultBody<Integer> add(@Valid @RequestBody UpgradePackageCriteria upgradePackageCriteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }
        Integer res = upgradePackageApplication.add(upgradePackageCriteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("升级文件列表")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/list")
    public ResultBody<List<UpgradePackageDto>> list(@RequestBody UpgradePackageQo qo) {
        List<UpgradePackageDto> list = upgradePackageApplication.list(qo);
        return ResultBody.ok().data(list);
    }

    @ApiOperation("升级文件列表(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/page")
    public ResultBody<PageResponseDto<UpgradePackageDto>> page(@RequestBody UpgradeListCriteria criteria) {
        PageResponseDto<UpgradePackageDto> page = upgradePackageApplication.page(criteria);
        return ResultBody.ok().data(page);
    }

    @ApiOperation("双模升级文件列表(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/doubleModel/page")
    public ResultBody<PageResponseDto<UpgradePackageDto>> page1(@RequestBody UpgradeListCriteria criteria) {
        PageResponseDto<UpgradePackageDto> page = upgradePackageApplication.page1(criteria);
        return ResultBody.ok().data(page);
    }



    @ApiOperation("设置是否可用")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/valid")
    public ResultBody<Void> valid(@RequestBody UpgradeValidCriteria criteria) {
        upgradePackageApplication.valid(criteria);
        return ResultBody.ok();
    }

    @ApiOperation("单个设备升级")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @GetMapping("/upgrade")
    public ResultBody<Void> upgrade(@RequestParam Integer id, @RequestParam String mac) {
        upgradePackageApplication.upgrade(id, mac);
        return ResultBody.ok();
    }

    @ApiOperation("设备批量升级")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/upgrade/batch")
    public ResultBody<Void> upgradeBatch(@RequestBody UpgradeBatchCriteria criteria) {
        upgradePackageApplication.upgradeBatch(criteria);
        return ResultBody.ok();
    }

    @ApiOperation("AP设备升级")
    @GetMapping("/upgrade/ap")
    public ResultBody<Void> upgradeAp(@RequestParam String mac) {
        upgradePackageApplication.upgradeAp(mac);
        return ResultBody.ok();
    }

    @ApiOperation("双模设备整体升级")
    @PostMapping("/upgrade/doubleModel")
    public ResultBody<Void> upgradeDoubleModel(@Validated @RequestBody DoubleModelOTATaskCriteria doubleModelOTATaskCriteria){

        upgradePackageApplication.otaDoubleModelDevice(doubleModelOTATaskCriteria);

        return ResultBody.ok();
    }
}
