package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.CardConferenceCriteria;
import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.application.criteria.CardPageCriteria;
import com.boe.epd.scp.application.criteria.DeviceBindCriteria;
import com.boe.epd.scp.application.service.CardApplication;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.dto.*;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.ConferenceBookingMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Api(tags = "蓝牙设备")
@Slf4j
@RestController
@RequestMapping("/cards")
public class CardController {

    @Autowired
    private CardApplication cardApplication;


//    @PostMapping
//    @ApiOperation("添加蓝牙设备")
//    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
//    public ResultBody<Integer> add(@RequestBody CardCriteria criteria) {
//        int res = cardApplication.add(criteria);
//        return ResultBody.ok().data(res);
//    }

    @PatchMapping
    @ApiOperation("编辑蓝牙设备")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    public ResultBody<Boolean> update(@RequestBody CardCriteria criteria) {
        cardApplication.update(criteria);
        return ResultBody.ok().data(true);
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除蓝牙设备")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    public ResultBody<Integer> delete(@PathVariable String id) {
        Integer res = cardApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    //TODO 兼容蓝牙和WIFI设备
//    @PostMapping("/all1")
//    @ApiOperation("全部设备列表")
//    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
//    @AuthorizationCheck
//    public ResultBody<PageResponseDto<CardDto>> pageAll(@RequestBody CardPageCriteria criteria) {
//        PageResponseDto<CardDto> page = cardApplication.pageAll(criteria);
//        return ResultBody.ok().data(page);
//    }


    @PostMapping("/all")
    @ApiOperation("全部设备列表")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<PageResponseDto<CardWithDualModeDto>> pageAllNew(@RequestBody CardPageCriteria criteria) {
        PageResponseDto<CardWithDualModeDto> page = cardApplication.pageAllNew(criteria);
//        PageResponseDto<CardDto> page = cardApplication.pageAll(criteria);
        return ResultBody.ok().data(page);
    }

    @PostMapping("/all/conference")
    @ApiOperation("全部设备列表--会议预约使用")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    @AuthorizationCheck
    public ResultBody<PageResponseDto<CardConferenceDto>> pageAllConference(@RequestBody CardConferenceCriteria criteria) {
        PageResponseDto<CardConferenceDto> page = cardApplication.pageAllConference(criteria);
        return ResultBody.ok().data(page);
    }

    @PostMapping("/new")
    @ApiOperation("新设备列表")
    @AuthorizationCheck
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    public ResultBody<PageResponseDto<LabelDto>> pageNew(@RequestBody CardPageCriteria criteria) {
        PageResponseDto<LabelDto> page = cardApplication.pageNew(criteria);
        return ResultBody.ok().data(page);
    }

    @PostMapping("/bind/{id}")
    @ApiOperation("新设备绑定")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    public ResultBody<Integer> bindLabelToCard(@PathVariable Integer id) {
        return ResultBody.ok().data(cardApplication.bindLabelToCard(id));
    }

    @PostMapping("/binding")
    @ApiOperation("新设备一键绑定")
    @PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN, SysRoleEnum.PLATFORM_ADMIN, SysRoleEnum.ROOT})
    public ResultBody<CardBindAo> bindLabelToCards(@PathVariable String ids) {
        return ResultBody.ok().data(cardApplication.bindLabelToCards(ids));
    }
}
