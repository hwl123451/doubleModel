package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.ConferenceCriteria;
import com.boe.epd.scp.application.criteria.ConferenceListCriteria;
import com.boe.epd.scp.application.criteria.ConferenceTemplateAndCardsCriteria;
import com.boe.epd.scp.application.service.ConferenceApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceListDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferencePageDto;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.github.pagehelper.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 会议预约
 * @author: caoxuhao
 * @Date: 2022/1/13 16:59
 */
@Api(tags = "会议预约")
@Slf4j
@RestController
@RequestMapping("/conference")
@PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.NORMAL_USER})
public class ConferenceController {

    @Autowired
    private ConferenceApplication conferenceApplication;

    @PostMapping
    @ApiOperation("添加会议")
    public ResultBody<Integer> add(@RequestBody @Valid ConferenceCriteria criteria, BindingResult bindingResult) {
        if(bindingResult.hasErrors()){
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, bindingResult.getAllErrors().get(0).getDefaultMessage()));
        }
        if(criteria.getRoomId() == null) {
            return ResultBody.failed(ResultCode.PARAMS_ERROR);
        }

        synchronized (criteria.getRoomId().toString().intern()){
            int res = conferenceApplication.add(criteria);
            return ResultBody.ok().data(res);
        }
    }

    @PostMapping("templateAndCards")
    @ApiOperation("会议绑定模板和蓝牙")
    public ResultBody<Boolean> addTemplateAndCards(@RequestBody ConferenceTemplateAndCardsCriteria criteria) {
        conferenceApplication.addTemplateAndCards(criteria);
        return ResultBody.ok().data(true);
    }

    @PatchMapping("cancel/{conferenceId}")
    @ApiOperation("取消会议")
    public ResultBody<Boolean> cancel(@PathVariable("conferenceId") Integer conferenceId) {
        conferenceApplication.cancel(conferenceId);
        return ResultBody.ok().data(true);
    }

    @AuthorizationCheck
    @ApiOperation("查询时间段内的会议预约")
    @GetMapping("getMeetings")
    public ResultBody<PageResponseDto<ConferencePageDto>> getMeetings(ConferenceListCriteria criteria){
        PageResponseDto<ConferencePageDto> pageResponseDto = conferenceApplication.getMeetings(criteria);
        return pageResponseDto != null && CollectionUtils.isNotEmpty(pageResponseDto.getList())
                ? ResultBody.ok().data(pageResponseDto) : ResultBody.ok();
    }
}
