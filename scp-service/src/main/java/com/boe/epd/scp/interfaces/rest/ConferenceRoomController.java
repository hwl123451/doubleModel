package com.boe.epd.scp.interfaces.rest;

import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.criteria.ConferenceRoomCriteria;
import com.boe.epd.scp.application.criteria.ConferenceRoomDevicePageCriteria;
import com.boe.epd.scp.application.criteria.ConferenceRoomPageCriteria;
import com.boe.epd.scp.application.service.ConferenceRoomApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author panhong
 * @date 2022/1/14 14:58
 */
@Api(tags = "会议室管理")
@Slf4j
@PrivilegeCheck({SysRoleEnum.NORMAL_ADMIN})
@RestController
@RequestMapping("/conference/room")
public class ConferenceRoomController {

    @Autowired
    private ConferenceRoomApplication conferenceRoomApplication;

    @ApiOperation("添加会议室")
    @PostMapping
    public ResultBody<Integer> add(@Valid @RequestBody ConferenceRoomCriteria criteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));
        }

        Integer res = conferenceRoomApplication.add(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("删除会议室")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "会议室id", dataType = "Integer", required = true)
    })
    @DeleteMapping("/{id}")
    public ResultBody<Integer> remove(@PathVariable Integer id) {
        int res = conferenceRoomApplication.remove(id);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取会议室(根据id)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "会议室id", dataType = "Integer", required = true)
    })
    @GetMapping("/{id}")
    public ResultBody<ConferenceRoomDto> get(@PathVariable Integer id) {
        ConferenceRoomDto dto = conferenceRoomApplication.get(id);
        return ResultBody.ok().data(dto);
    }

    @ApiOperation("获取会议室(分页)")
    @AuthorizationCheck
    @PostMapping("/page")
    public ResultBody<PageResponseDto<ConferenceRoomDto>> page(@RequestBody ConferenceRoomPageCriteria criteria) {
        PageResponseDto<ConferenceRoomDto> pageInfo = conferenceRoomApplication.page(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("修改会议室基本信息")
    @PatchMapping
    public ResultBody<Integer> edit(@Valid @RequestBody ConferenceRoomCriteria criteria, BindingResult results) {
        //进行信息校验
        if (results.hasErrors()) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.PARAMS_ERROR, results.getAllErrors().get(0).getDefaultMessage()));

        }
        if (criteria.getId() == null) {
            throw new BusinessException(ResultCode.CONFERENCE_ROOM_ID_IS_NULL);
        }
        Integer res = conferenceRoomApplication.edit(criteria);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取会议室绑定的门牌模板")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true)
    })
    @GetMapping("/list/doorplate/template/{roomId}")
    public ResultBody<List<DoorplateTemplateDto>> listTemplate(@PathVariable("roomId") Integer conferenceRoomId) {
        List<DoorplateTemplateDto> list = conferenceRoomApplication.listTemplate(conferenceRoomId);
        return ResultBody.ok().data(list);
    }

    @ApiOperation("解绑会议室门牌模板")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "templateId", value = "门牌模板id", dataType = "Integer", required = true)
    })
    @DeleteMapping("/unbind/doorplate/template/{roomId}/{templateId}")
    public ResultBody<Integer> unbindTemplate(@PathVariable("roomId") Integer conferenceRoomId,
                                              @PathVariable("templateId") Integer doorplateTemplateId) {
        Integer res = conferenceRoomApplication.unbindTemplate(conferenceRoomId, doorplateTemplateId);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("更换会议室门牌模板")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "map", value = "门牌模板ids", dataType = "Map", required = true)
    })
    @PatchMapping("/replace/doorplate/template/{roomId}")
    public ResultBody<Integer> replaceTemplate(@PathVariable("roomId") Integer conferenceRoomId,
                                               @RequestBody Map<String, List<Integer>> map) {
        List<Integer> templateIds = map.get("templateIds");
        Integer res = conferenceRoomApplication.replaceTemplate(conferenceRoomId, templateIds);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("绑定会议室门牌设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "map", value = "wifi门牌id", dataType = "Map", required = true)
    })
    @PostMapping("/bind/device/{roomId}")
    public ResultBody<Integer> bindDoorplates(@PathVariable("roomId") Integer conferenceRoomId,
                                              @RequestBody Map<String, List<ConferenceRoomCriteria.Device>> map) {
        List<ConferenceRoomCriteria.Device> devices = map.get("devices");
        Integer res = conferenceRoomApplication.bindDevice(conferenceRoomId, devices);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("解绑会议室门牌设备")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true),
            @ApiImplicitParam(name = "deviceId", value = "设备id", dataType = "String", required = true),
            @ApiImplicitParam(name = "deviceType", value = "设备类型 1-wifi 2-蓝牙", dataType = "Integer", required = true)
    })
    @DeleteMapping("/unbind/doorplates/{roomId}/{deviceId}/{deviceType}")
    public ResultBody<Integer> unbindDoorplate(@PathVariable("roomId") Integer conferenceRoomId,
                                               @PathVariable("deviceId") String deviceId,
                                               @PathVariable("deviceType") Integer deviceType) {
        Integer res = conferenceRoomApplication.unbindDevices(conferenceRoomId, deviceId, deviceType);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("修改会议室配置")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roomId", value = "会议室id", dataType = "Integer", required = true)
            , @ApiImplicitParam(name = "map", value = "会议室配置", dataType = "Map", example = "{\"devices\":[\"电视\",\"投影仪\"]}")
    })
    @PatchMapping("/config/{roomId}")
    public ResultBody<Integer> editRoomConfig(@PathVariable("roomId") Integer conferenceRoomId,
                                              @RequestBody Map<String, List<String>> map) {
        var roomConfig = JSON.toJSONString(map);
        Integer res = conferenceRoomApplication.editRoomConfig(conferenceRoomId, roomConfig);
        return ResultBody.ok().data(res);
    }

    @ApiOperation("获取设备(分页)")
    @PostMapping("/page/device")
    public ResultBody<PageResponseDto<ConferenceRoomDeviceDto>> pageDevices(@RequestBody ConferenceRoomDevicePageCriteria criteria) {
        PageResponseDto<ConferenceRoomDeviceDto> pageInfo = conferenceRoomApplication.pageDevice(criteria);
        return ResultBody.ok().data(pageInfo);
    }

    @ApiOperation("获取已绑定的设备")
    @GetMapping("/list/boundDevice/{roomId}")
    public ResultBody<List<ConferenceRoomDeviceDto>> listDevice(@PathVariable("roomId") Integer roomId) {
        List<ConferenceRoomDeviceDto> list = conferenceRoomApplication.listBoundDevice(Arrays.asList(roomId));
        return ResultBody.ok().data(list);
    }

}
