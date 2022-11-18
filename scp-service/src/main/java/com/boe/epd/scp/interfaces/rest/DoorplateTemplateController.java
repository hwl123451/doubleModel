package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.DoorplateTemplateCriteria;
import com.boe.epd.scp.application.criteria.DoorplateTemplateListCriteria;
import com.boe.epd.scp.application.criteria.DoorplateTemplatePageCriteria;
import com.boe.epd.scp.application.service.DoorplateTemplateApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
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
 * @since  2022/1/18
 */
@Api(tags = "会议门牌模板")
@Slf4j
@RestController
@RequestMapping("/doorplate/template")
public class DoorplateTemplateController {

    @Autowired
    private DoorplateTemplateApplication doorplateTemplateApplication;

    @PostMapping
    @ApiOperation("添加会议门牌模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<Integer> add(@RequestBody DoorplateTemplateCriteria criteria) {
        if (doorplateTemplateApplication.isExceed()){
            throw new BusinessException(ResultCode.EXCEED_LIMITS);
        }
        int res = doorplateTemplateApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @PatchMapping
    @ApiOperation("编辑会议门牌模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<Boolean> update(@RequestBody DoorplateTemplateCriteria criteria) {
        doorplateTemplateApplication.update(criteria);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除会议门牌模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<Integer> delete(@PathVariable Integer id) throws Exception {
        int res = doorplateTemplateApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    @GetMapping("/{id}")
    @ApiOperation("获取会议门牌模板详情")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<DoorplateTemplateDetailDto> getDetailById(@PathVariable Integer id) {
        DoorplateTemplateDetailDto detail = doorplateTemplateApplication.detail(id);
        return ResultBody.ok().data(detail);
    }

    @PostMapping("/page")
    @ApiOperation("获取会议门牌模板(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
    @AuthorizationCheck
    public ResultBody<PageResponseDto<DoorplateTemplateDto>> page(@RequestBody DoorplateTemplatePageCriteria criteria) {
        PageResponseDto<DoorplateTemplateDto> page = doorplateTemplateApplication.page(criteria);
        return ResultBody.ok().data(page);
    }


    @PostMapping("/page/bind")
    @ApiOperation("获取会议门牌模板(分页)--用于绑定会议室")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
    @AuthorizationCheck
    public ResultBody<PageResponseDto<DoorplateTemplateDto>> pageBind(@RequestBody DoorplateTemplatePageCriteria criteria) {
        PageResponseDto<DoorplateTemplateDto> page = doorplateTemplateApplication.pageBind(criteria);
        return ResultBody.ok().data(page);
    }


    @PostMapping("/list")
    @ApiOperation("获取会议门牌模板")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
    @AuthorizationCheck
    public ResultBody<List<DoorplateTemplateDto>> list(@RequestBody DoorplateTemplateListCriteria criteria) {
        List<DoorplateTemplateDto> list = doorplateTemplateApplication.list(criteria);
        return ResultBody.ok().data(list);
    }

    @PostMapping("/upload/bean")
    @ApiOperation("上传模板中的小图标或是头像，缩略图")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
    public ResultBody<String> uploadLogo(@RequestParam("file") MultipartFile file) {
        String res = doorplateTemplateApplication.uploadLogo(file);
        return ResultBody.ok().data(res);
    }

    @GetMapping("/share")
    @ApiOperation("共享门牌模板")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<Void> share(@RequestParam String templateId) {
        if(doorplateTemplateApplication.share(templateId)) {
            return ResultBody.ok();
        }else {
            return ResultBody.failed();
        }
    }

    @GetMapping("/unshare")
    @ApiOperation("取消共享门牌模板")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<Void> unshare(@RequestParam String templateId) {
        if(doorplateTemplateApplication.unshare(templateId)) {
            return ResultBody.ok();
        }else {
            return ResultBody.failed();
        }
    }

}
