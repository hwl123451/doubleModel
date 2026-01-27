package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.MeetingCardsCriteria;
import com.boe.epd.scp.application.criteria.MeetingPageCriteria;
import com.boe.epd.scp.application.criteria.MeetingTemplateCriteria;
import com.boe.epd.scp.application.criteria.PageCriteria;
import com.boe.epd.scp.application.service.MeetingApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.Ipv4Utils;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.CardsSyncDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingCardsDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * @author panhong
 * @date 2022/1/21 9:42
 */
@Api(tags = "蓝牙设备刷新")
@Slf4j
@PrivilegeCheck({SysRoleEnum.NORMAL_USER, SysRoleEnum.NORMAL_ADMIN})
@RestController
public class MeetingController {

    @Autowired
    private MeetingApplication meetingApplication;
    @Value("${application.local-addr}")
    private String localAddr;

    @ApiOperation("添加刷新任务")
    @PostMapping("/card/flush")
    public ResultBody<String> add(@Valid @RequestBody MeetingTemplateCriteria criteria, BindingResult results) {
        //进行信息校验
        log.info("走1");
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }
        if (meetingApplication.isExceed()){
            throw new BusinessException(ResultCode.EXCEED_LIMITS);
        }
        String res = meetingApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("删除刷新任务")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "meetingId", value = "刷新任务id", dataType = "String", required = true)
    })
    @DeleteMapping("/card/flush/{meetingId}")
    public ResultBody<Integer> remove(@PathVariable("meetingId") String id) {
        int res = meetingApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("编辑刷新任务")
    @PutMapping("/card/flush")

    public ResultBody<Integer> edit(@Valid @RequestBody MeetingTemplateCriteria criteria, BindingResult results) {
        log.info("走2");
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }
        if (criteria.getId() == null) {
            throw new BusinessException(ResultCode.CARD_FLUSH_ID_IS_NULL);
        }

        int res = meetingApplication.edit(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取刷新任务(分页)")
    @AuthorizationCheck
    @PostMapping("/card/flush/page")
    public ResultBody<PageResponseDto<MeetingDto>> page(@RequestBody MeetingPageCriteria criteria) {
        PageResponseDto<MeetingDto> pageInfo = meetingApplication.page(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("获取刷新任务详情(分页)")
    @PostMapping("/card/flush/page/{meetingId}")
    public ResultBody<PageResponseDto<MeetingCardsDto>> page(@PathVariable("meetingId") String meetingId,
                                                             @RequestBody PageCriteria criteria) {
        PageResponseDto<MeetingCardsDto> pageInfo = meetingApplication.pageCards(meetingId, criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("手动刷新")
    @PostMapping("/card/flush/flush")
    public ResultBody<Integer> flush(@RequestBody MeetingCardsCriteria criteria) {
        int res = meetingApplication.flush(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取绑定的模板详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "meetingId", value = "刷新任务id", dataType = "String", required = true)
    })
    @GetMapping("/card/flush/detail/{meetingId}")
    public ResultBody<MeetingDetailDto> detailTemplate(@PathVariable("meetingId") String meetingId) {
        MeetingDetailDto dto = meetingApplication.detail(meetingId);
        return ResultBody.ok().data(dto);
    }

    //todo wifi刷新走这里
    @ApiOperation("ap刷新")
    @PostMapping("/meeting/cards/sync")
    public ResultBody cardsSyncByAp(@RequestBody CardsSyncDto dto, HttpServletRequest request) throws Exception {

        String remoteAddr = request.getRemoteAddr();
        String[] localAddrMask = localAddr.split("/");
//        if (!Ipv4Utils.isSameSegment(localAddrMask[0], remoteAddr, Ipv4Utils.getIpValue(localAddrMask[1]))) {
//            log.warn("Remote[" + remoteAddr + "] and local[" + localAddr + "] are not same ip segment ");
//            return ResultBody.failed(ResultCode.INVALID_AUTHORIZATION);
//        }


        meetingApplication.cardsSyncByAp(dto.getContents());
        return ResultBody.ok();
    }


    @ApiOperation("device下线")
    @PostMapping("/device/off")
    public ResultBody deviceOffline(@RequestBody List<String> mac, HttpServletRequest request) throws Exception {

        String remoteAddr = request.getRemoteAddr();
        String[] localAddrMask = localAddr.split("/");
//        if (!Ipv4Utils.isSameSegment(localAddrMask[0], remoteAddr, Ipv4Utils.getIpValue(localAddrMask[1]))) {
//            log.warn("Remote[" + remoteAddr + "] and local[" + localAddr + "] are not same ip segment ");
//            return ResultBody.failed(ResultCode.INVALID_AUTHORIZATION);
//        }


        meetingApplication.deviceOffline(mac);
        return ResultBody.ok();
    }

}
