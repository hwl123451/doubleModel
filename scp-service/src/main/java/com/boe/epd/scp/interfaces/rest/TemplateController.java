package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.TemplateCriteria;
import com.boe.epd.scp.application.criteria.TemplateListCriteria;
import com.boe.epd.scp.application.criteria.TemplatePageCriteria;
import com.boe.epd.scp.application.service.TemplateApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Api(tags = "模板管理")
@Slf4j
@RestController
@RequestMapping("/template")
public class TemplateController {

    @Autowired
    private TemplateApplication templateApplication;

    @GetMapping("/type")
    @ApiOperation("获取模板类型")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN,SysRoleEnum.ROOT})
    public ResultBody<List<TemplateTypeDto>> getTemplateType() {
        List<TemplateTypeDto> res = templateApplication.getTemplateType();
        return ResultBody.ok().data(res);
    }

    @PostMapping
    @ApiOperation("添加模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN,SysRoleEnum.ROOT})
    public ResultBody<String> add(@RequestBody TemplateCriteria criteria) {
        if (templateApplication.isExceed()){
            throw new BusinessException(ResultCode.EXCEED_LIMITS);
        }
        String res = templateApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @PatchMapping
    @ApiOperation("编辑模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<Boolean> update(@RequestBody TemplateCriteria criteria) {
        templateApplication.update(criteria);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<Integer> delete(@PathVariable String id) throws Exception {
        int res = templateApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    @GetMapping("/{id}")
    @ApiOperation("获取模板详情")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<TemplateDetailDto> getDetailById(@PathVariable String id) {
        TemplateDetailDto detail = templateApplication.detail(id);
        return ResultBody.ok().data(detail);
    }


    @PostMapping("/page")
    @ApiOperation("获取模板(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
    @AuthorizationCheck
    public ResultBody<PageResponseDto<TemplateDto>> page(@RequestBody TemplatePageCriteria criteria) {
        PageResponseDto<TemplateDto> page = templateApplication.page(criteria);
        return ResultBody.ok().data(page);
    }

    @PostMapping("/list")
    @ApiOperation("获取模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
    @AuthorizationCheck
    public ResultBody<List<TemplateDto>> list(@RequestBody TemplateListCriteria criteria) {
        List<TemplateDto> list = templateApplication.list(criteria);
        return ResultBody.ok().data(list);
    }

    @PostMapping("/upload/bean")
    @ApiOperation("上传模板中的小图标或是头像，缩略图")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<String> uploadLogo(@RequestParam("file") MultipartFile file) {
        String res = templateApplication.uploadLogo(file);
        return ResultBody.ok().data(res);
    }

    @GetMapping("/share")
    @ApiOperation("共享模板")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<Void> share(@RequestParam String templateId) {
        if(templateApplication.share(templateId)) {
            return ResultBody.ok();
        }else {
            return ResultBody.failed();
        }
    }

    @GetMapping("/unshare")
    @ApiOperation("取消共享模板")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<Void> unshare(@RequestParam String templateId) {
        if(templateApplication.unshare(templateId)) {
            return ResultBody.ok();
        }else {
            return ResultBody.failed();
        }
    }

}
