package com.boe.epd.scp.interfaces.rest;

import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.read.listener.PageReadListener;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.criteria.*;
import com.boe.epd.scp.application.service.UserApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.UserBindingDto;
import com.boe.epd.scp.interfaces.rest.dto.UserDto;
import com.boe.epd.scp.interfaces.rest.dto.UserLoginDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import jodd.util.StringPool;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolation;
import javax.validation.Valid;
import javax.validation.Validation;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/26 9:27
 */
@Api(tags = "用户设置")
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    private static final String DEFAULT_PASSWORD = "123456";
    @Autowired
    private UserApplication userApplication;

    @ApiOperation("新建用户")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PostMapping
    public ResultBody<Integer> addUser(@Valid @RequestBody UserCriteria criteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));

        }

        var userDto = userApplication.getByUsername(criteria.getUsername());
        if (userDto != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST);
        }

        if (StringUtils.isBlank(criteria.getPassword())) {
            criteria.setPassword(DEFAULT_PASSWORD);
        }
        Integer res = userApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("删除用户")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @DeleteMapping("/{id}")
    public ResultBody<Integer> removeUser(@PathVariable String id) {
        if (userApplication.remove(id)) {
            return ResultBody.ok().data(id);
        }
        return ResultBody.failed();
    }

    @ApiOperation("编辑用户")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PutMapping
    public ResultBody<Integer> editUser(@Valid @RequestBody UserCriteria criteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }

        var userDto = userApplication.getByUsername(criteria.getUsername());
        if (userDto == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        Integer res = userApplication.edit(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取用户信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "用户id", required = true, dataType = "String")
    })
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @GetMapping("/{id}")
    public ResultBody<UserDto> get(@PathVariable String id) {
        UserDto dto = userApplication.getById(id);
        return ResultBody.ok().data(dto);
    }

    @ApiOperation("获取用户信息(分页)")
    @AuthorizationCheck
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PostMapping("/page")
    public ResultBody<PageResponseDto<UserDto>> page(@RequestBody UserPageCriteria criteria) {
        PageResponseDto<UserDto> pageInfo = userApplication.page(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("重置用户密码")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PutMapping("/{id}/password/default")
    public ResultBody<Integer> resetPassword(@PathVariable(name = "id") String id) {
        Integer res = userApplication.resetPassword(id, DEFAULT_PASSWORD);
        return ResultBody.ok().data(res);
    }

    @ApiOperation(value = "下载模版")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @GetMapping(value = "/download", produces = "application/octet-stream")
    public void downloadUserExcelTemplate(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StringPool.UTF_8);
        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode("批量添加用户模版", StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcelFactory.write(response.getOutputStream(), UserCriteria.class).sheet("excel").doWrite(new ArrayList<>());
    }

    @ApiOperation(value = "上传填写好的模版")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @PostMapping(value = "/upload")
    public ResultBody<Integer> uploadUserExcelTemplate(@RequestParam("file") MultipartFile file) throws IOException {
        // 验证上传文件的格式
        String filename = file.getOriginalFilename();
        String excelType = null;
        if (StringUtils.isNotEmpty(filename)) {
            excelType = filename.substring(filename.lastIndexOf(StringPool.DOT));
        }
        // 读取数据
        if (ExcelTypeEnum.XLSX.getValue().equals(excelType) || ExcelTypeEnum.XLS.getValue().equals(excelType)) {
            EasyExcelFactory.read(file.getInputStream(), UserCriteria.class, new PageReadListener<UserCriteria>(dataList -> {

                if (CollectionUtils.isNotEmpty(dataList)) {
                    // 验证数据完整性
                    List<String> errList = new ArrayList<>();
                    var validator = Validation.buildDefaultValidatorFactory().getValidator();
                    for (var i = 0; i < dataList.size(); i++) {
                        Set<ConstraintViolation<Object>> constraintViolations = validator.validate(dataList.get(i));
                        if (CollectionUtils.isNotEmpty(constraintViolations)) {
                            for (ConstraintViolation<Object> constraintViolation : constraintViolations) {
                                var errMsg = String.format("第%d行:%s", i + 1, constraintViolation.getMessage());
                                errList.add(errMsg);
                            }
                        }
                    }
                    if (CollectionUtils.isNotEmpty(errList)) {
                        throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.USER_DATA_ERROR, errList.toString()));
                    }

                    // 验证用户名是否存在
                    List<String> usernameList = dataList.stream().map(UserCriteria::getUsername).collect(Collectors.toList());
                    List<String> exist = userApplication.checkExist(usernameList);
                    if (CollectionUtils.isNotEmpty(exist)) {
                        throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.USER_ALREADY_EXIST, JSON.toJSONString(exist)));
                    }
                    dataList = dataList.stream().peek(l -> l.setPassword(DEFAULT_PASSWORD)).collect(Collectors.collectingAndThen(
                            Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(UserCriteria::getUsername))), ArrayList::new));

                    if (CollectionUtils.isNotEmpty(dataList)) {
                        userApplication.addBatch(dataList);
                    }
                }

            })).excelType(ExcelTypeEnum.valueOf(excelType.substring(1).toUpperCase())).sheet().doRead();
        } else {
            throw new BusinessException(ResultCode.USER_FILE_FORMAT_ERROR);
        }

        return ResultBody.ok();
    }

    @ApiOperation(value = "登录")
    @PostMapping(value = "login")
    public ResultBody<UserLoginDto> login(@RequestBody LoginCriteria bean, HttpServletRequest request) {
        if (StringUtils.isBlank(bean.getUserName()) || StringUtils.isBlank(bean.getPassword())) {
            return ResultBody.failed(ResultCode.PARAMS_ERROR);
        }

        UserLoginDto dto = userApplication.login(bean, request);
        return ResultBody.ok().data(dto);
    }

    @ApiOperation(value = "获取图形验证码")
    @GetMapping(value = "validateCode")
    public ResultBody<String> validateCode(HttpServletRequest request) {
        String code = userApplication.validateCode(request);
        return ResultBody.ok().data(code);
    }

    @ApiOperation(value = "绑定平台管理员")
    @PrivilegeCheck({SysRoleEnum.PLATFORM_ADMIN})
    @GetMapping(value = "bind/{id}")
    public ResultBody<Void> bindUser(@PathVariable("id") String id) {
        userApplication.bindUser(id);
        return ResultBody.ok();
    }

    @ApiOperation(value = " 解绑平台管理员")
    @PrivilegeCheck({SysRoleEnum.PLATFORM_ADMIN})
    @GetMapping(value = "unbind/{id}")
    public ResultBody<Void> unBindUser(@PathVariable("id") String id) {
        userApplication.unBindUser(id);
        return ResultBody.ok();
    }

    @ApiOperation("搜索普通管理员")
    @PrivilegeCheck({SysRoleEnum.PLATFORM_ADMIN})
    @PostMapping("/search")
    public ResultBody<UserBindingDto> search(@RequestBody SearchCriteria criteria) {
        UserBindingDto user = userApplication.search(criteria.getUsername(), criteria.getMac());
        return ResultBody.ok().data(user);
    }

    @ApiOperation(value = "H5登录")
    @PostMapping(value = "h5Login")
    public ResultBody<UserLoginDto> h5Login(@RequestBody H5LoginCriteria bean, HttpServletRequest request) {
        if (StringUtils.isBlank(bean.getUserName()) || StringUtils.isBlank(bean.getPassword())) {
            return ResultBody.failed(ResultCode.PARAMS_ERROR);
        }
        UserLoginDto dto = userApplication.login(bean, request);
        if (!userApplication.check(bean.getConferenceRoomId(), dto.getId())) {
            return ResultBody.failed(ResultCode.NO_RIGHTS);
        }
        return ResultBody.ok().data(dto);
    }

    @ApiOperation("获取下级用户信息")
    @AuthorizationCheck
    @PrivilegeCheck({SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @GetMapping("/tree")
    public ResultBody<List<UserDto>> tree(@RequestParam String userId) {
        List<UserDto> list = userApplication.tree(userId);
        return ResultBody.ok().data(list);
    }


}
