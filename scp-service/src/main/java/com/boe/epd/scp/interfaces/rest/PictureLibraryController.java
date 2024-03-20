package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.OptimizeImageCriteria;
import com.boe.epd.scp.application.criteria.PictureLibraryCriteria;
import com.boe.epd.scp.application.criteria.PictureLibraryPageCriteria;
import com.boe.epd.scp.application.service.PictureLibraryApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.PictureLibraryDto;
import com.boe.epd.scp.repository.enums.PictureLibrarySharedEnum;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * @author panhong
 * @date 2022/2/15 15:39
 */
@Api(tags = "图片库管理")
@Slf4j
@RestController
@RequestMapping("/picture/library")
public class PictureLibraryController {

    @Autowired
    private PictureLibraryApplication pictureLibraryApplication;

    @ApiOperation("上传图片")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "size", value = "图片大小", dataType = "String", required = true)
    })
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/upload/{size}")
    public ResultBody<Integer> upload(@RequestParam("file") MultipartFile file,
                                      @PathVariable("size") String size) {
        Integer res = pictureLibraryApplication.upload(file, size);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("共享图片")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "图片主键id", dataType = "Integer", required = true)
    })
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @PutMapping("/share/{id}")
    public ResultBody<Integer> share(@PathVariable("id") Integer id) {
        Integer res = pictureLibraryApplication.share(id);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("修改图片名称")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PutMapping
    public ResultBody<Integer> edit(@RequestBody PictureLibraryCriteria criteria) {
        Integer res = pictureLibraryApplication.edit(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("删除图片")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @DeleteMapping("/{id}")
    public ResultBody<Integer> remove(@PathVariable("id") Integer id) {
        Integer res = pictureLibraryApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("查询图片库(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/page")
    public ResultBody<PageResponseDto<PictureLibraryDto>> page(@RequestBody PictureLibraryPageCriteria criteria) {
        if (criteria == null || criteria.getIsShared() == null) {
            throw new BusinessException(ResultCode.PARAMS_ERROR);
        }
        PageResponseDto<PictureLibraryDto> pageInfo = pictureLibraryApplication.page(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("查询图片库-底库可用(分页)")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/page/available")
    public ResultBody<PageResponseDto<PictureLibraryDto>> pageAvailable(@RequestBody PictureLibraryPageCriteria criteria) {
        PageResponseDto<PictureLibraryDto> pageInfo = pictureLibraryApplication.pageAvailable(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("查询个人图片数量")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.ROOT})
    @GetMapping
    public ResultBody<Integer> count() {
        Integer num = pictureLibraryApplication.count();
        return ResultBody.ok().data(num);
    }

    @ApiOperation("图片优化处理")
    @PostMapping("/optimize")
    public void optimizeImage(@RequestBody OptimizeImageCriteria criteria, HttpServletResponse response) {
        pictureLibraryApplication.optimizeImage(criteria, response);
    }
}
