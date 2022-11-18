package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.ConferenceRoomAssembler;
import com.boe.epd.scp.application.assembler.ConferenceRoomDeviceAssembler;
import com.boe.epd.scp.application.criteria.ConferenceRoomCriteria;
import com.boe.epd.scp.application.criteria.ConferenceRoomDevicePageCriteria;
import com.boe.epd.scp.application.criteria.ConferenceRoomPageCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.conference.service.ConferenceService;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoom;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoomDevice;
import com.boe.epd.scp.domain.conferenceroom.service.ConferenceRoomService;
import com.boe.epd.scp.domain.doorplatetemplate.service.DoorplateTemplateService;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.repository.enums.CardTypeEnum;
import com.boe.epd.scp.repository.enums.DeviceTypeEnum;
import com.boe.epd.scp.repository.qo.ConferenceRoomDeviceQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomQo;
import com.boe.epd.scp.scheduler.ConferenceCardScheduler;
import com.boe.epd.scp.scheduler.ConferenceRoomDoorplateScheduler;
import com.boe.epd.scp.scheduler.ScheduleException;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/14 15:36
 */
@Service
@Slf4j
public class ConferenceRoomApplication {

    @Autowired
    private ConferenceRoomService conferenceRoomService;
    @Autowired
    private DoorplateTemplateService doorplateTemplateService;
    @Autowired
    private ConferenceApplication conferenceApplication;
    @Autowired
    private AuthorizationDomainService authorizationDomainService;
    @Autowired
    private ConferenceService conferenceService;
    @Resource
    private ConferenceRoomDoorplateScheduler conferenceRoomDoorplateScheduler;
    @Resource
    private ConferenceCardScheduler conferenceCardScheduler;

    @Transactional(rollbackFor = Exception.class)
    public Integer add(ConferenceRoomCriteria criteria) {
        // 保存基本信息
        Integer roomId = conferenceRoomService.add(criteria);
        // 绑定模板&设备
        List<Integer> doorplateTemplateIds = criteria.getDoorplateTemplateIds();
        if (CollectionUtils.isNotEmpty(doorplateTemplateIds)) {
            // 绑定模板
            if (doorplateTemplateIds.size() > 2) {
                throw new BusinessException(ResultCode.CONFERENCE_ROOM_TEMPLATE_MAX_2);
            }
            conferenceRoomService.bindTemplates(roomId, doorplateTemplateIds);
            // 绑定门牌
            List<ConferenceRoomCriteria.Device> devices = criteria.getDevices();
            if (CollectionUtils.isNotEmpty(devices)) {
                // wifi门牌
                List<Integer> doorplateIds = devices.stream().filter(d -> d.getType().equals(DeviceTypeEnum.WIFI.getType()))
                        .map(ConferenceRoomCriteria.Device::getId).map(Integer::parseInt).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(doorplateIds)) {
                    conferenceRoomService.bindDoorplates(roomId, doorplateIds);
                }
                // 蓝牙门牌
                List<String> cardIds = devices.stream().filter(d -> d.getType().equals(DeviceTypeEnum.CARD.getType()))
                        .map(ConferenceRoomCriteria.Device::getId).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(cardIds)) {
                    conferenceRoomService.bindCards(roomId, cardIds);
                }
            }
        }
        return roomId;
    }

    @Transactional(rollbackFor = Exception.class)
    public int remove(Integer id) {
        if (conferenceService.hasRunningConference(id)) {
            throw new BusinessException(ResultCode.CONFERENCE_ROOM_EXIST_RUNNING_CONFERENCE);
        }
        int res = conferenceRoomService.remove(id);
        if (res > 0) {
            // 解绑模板
            conferenceRoomService.unbindTemplate(id, null);
            // 解绑wifi门牌
            conferenceRoomService.unbindDoorplates(id, null);
            // 解绑蓝牙门牌
            conferenceRoomService.unbindCards(id, null);
            // 取消会议
            List<Integer> conferenceIds = conferenceApplication.deleteByRoomId(id);
            // 取消任务
            try {
                conferenceRoomDoorplateScheduler.removeConferenceRoom(id);
                for (Integer conferenceId : conferenceIds) {
                    conferenceRoomDoorplateScheduler.cancelConference(id, conferenceId);
                    conferenceCardScheduler.cancelConference(conferenceId);
                }
            } catch (ScheduleException e) {
                throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.FAIL, e.toString()));
            }
        }
        return res;
    }

    public ConferenceRoomDto get(Integer id) {
        var conferenceRoom = conferenceRoomService.get(id);
        return ConferenceRoomAssembler.INSTANCE.convert2Dto(conferenceRoom);
    }

    public PageResponseDto<ConferenceRoomDto> page(ConferenceRoomPageCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        //没有权限
        if (userIds != null && userIds.isEmpty()) {
            return PageResponseDto.<ConferenceRoomDto>builder()
                    .total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
        }

        ConferenceRoomQo qo = ConferenceRoomQo.builder()
                .roomName(criteria.getRoomName())
                .type(criteria.getType())
                .userIds(userIds)
                .mac(criteria.getMac())
                .build();
        PageInfo<ConferenceRoom> pageInfo = conferenceRoomService.page(qo, criteria.getPageNum(), criteria.getPageSize());
        List<ConferenceRoom> conferenceRooms = pageInfo.getList();
        List<ConferenceRoomDto> dtos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(conferenceRooms)) {
            dtos = ConferenceRoomAssembler.INSTANCE.convert2Dtos(conferenceRooms);
            // 获取绑定的设备
            List<Integer> roomIds = dtos.stream().map(ConferenceRoomDto::getId).collect(Collectors.toList());
            List<ConferenceRoomDeviceDto> devices = this.listBoundDevice(roomIds).stream().filter(r -> r.getRoomId() != null).collect(Collectors.toList());
            dtos.stream().forEach(r -> {
                List<String> deviceMacs = devices.stream().filter(d -> d.getRoomId().intValue() == r.getId().intValue())
                        .map(ConferenceRoomDeviceDto::getMac).collect(Collectors.toList());
                r.setDeviceMacs(deviceMacs);
            });
        }
        return PageResponseDto.<ConferenceRoomDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public Integer edit(ConferenceRoomCriteria criteria) {
        var conferenceRoom = conferenceRoomService.get(criteria.getId());
        if (conferenceRoom == null) {
            throw new BusinessException(ResultCode.CONFERENCE_ROOM_NON_EXISTENT);
        }
        return conferenceRoomService.edit(criteria);
    }

    public List<DoorplateTemplateDto> listTemplate(Integer conferenceRoomId) {
        return doorplateTemplateService.list(conferenceRoomId);
    }

    public Integer unbindTemplate(Integer conferenceRoomId, Integer doorplateTemplateId) {
        return conferenceRoomService.unbindTemplate(conferenceRoomId, doorplateTemplateId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer replaceTemplate(Integer conferenceRoomId, List<Integer> templateIds) {
        var conferenceRoom = conferenceRoomService.get(conferenceRoomId);
        if (conferenceRoom == null) {
            throw new BusinessException(ResultCode.CONFERENCE_ROOM_NON_EXISTENT);
        }
        // 解绑模板
        int res = conferenceRoomService.unbindTemplate(conferenceRoomId, null);
        if (CollectionUtils.isNotEmpty(templateIds)) {
            // 绑定模板
            conferenceRoomService.bindTemplates(conferenceRoomId, templateIds);
            //刷新门牌
            conferenceService.refreshDoorplateImmediately(conferenceRoomId);
        }
        return res;
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer bindDevice(Integer conferenceRoomId, List<ConferenceRoomCriteria.Device> devices) {
        // 解绑wifi门牌
        conferenceRoomService.unbindDoorplates(conferenceRoomId, null);
        // 解绑蓝牙门牌
        conferenceRoomService.unbindCards(conferenceRoomId, null);
        var res = 0;
        // wifi设备相关操作
        List<Integer> doorplateIds = devices.stream().filter(d -> d.getType().equals(DeviceTypeEnum.WIFI.getType()))
                .map(ConferenceRoomCriteria.Device::getId).map(Integer::parseInt).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(doorplateIds)) {
            // 绑定wifi门牌
            res += conferenceRoomService.bindDoorplates(conferenceRoomId, doorplateIds);
        }
        // 蓝牙设备相关操作
        List<String> cardIds = devices.stream().filter(d -> d.getType().equals(DeviceTypeEnum.CARD.getType()))
                .map(ConferenceRoomCriteria.Device::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(cardIds)) {
            // 绑定蓝牙门牌
            res += conferenceRoomService.bindCards(conferenceRoomId, cardIds);
        }
        if (res > 0) {
            //刷新门牌
            conferenceService.refreshDoorplateImmediately(conferenceRoomId);
        }
        return res;
    }

    public Integer unbindDevices(Integer conferenceRoomId, String deviceId, Integer deviceType) {
        if (deviceType.equals(DeviceTypeEnum.WIFI.getType())) {
            return conferenceRoomService.unbindDoorplates(conferenceRoomId, Integer.parseInt(deviceId));
        }
        return conferenceRoomService.unbindCards(conferenceRoomId, deviceId);
    }

    public Integer editRoomConfig(Integer conferenceRoomId, String roomConfig) {
        return conferenceRoomService.editRoomConfig(conferenceRoomId, roomConfig);
    }

    public PageResponseDto<ConferenceRoomDeviceDto> pageDevice(ConferenceRoomDevicePageCriteria criteria) {
        ConferenceRoomDeviceQo qo = ConferenceRoomDeviceQo.builder()
                .name(criteria.getName())
                .epdsize(criteria.getEpdsize())
                .screenType(CardTypeEnum.getValue(criteria.getEpdsize()))
                .userId(RequestHeaderContextHolder.getUserId())
                .roomId(criteria.getRoomId())
                .build();
        PageInfo<ConferenceRoomDevice> pageInfo = conferenceRoomService.pageDevice(qo, criteria.getPageNum(), criteria.getPageSize());
        List<ConferenceRoomDevice> conferenceRoomDevices = pageInfo.getList();
        List<ConferenceRoomDeviceDto> dtos = ConferenceRoomDeviceAssembler.INSTANCE.convert2Dtos(conferenceRoomDevices);
        return PageResponseDto.<ConferenceRoomDeviceDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public List<ConferenceRoomDeviceDto> listBoundDevice(List<Integer> roomIds) {
        List<ConferenceRoomDevice> conferenceRoomDevices = conferenceRoomService.listBoundDevice(roomIds);
        return ConferenceRoomDeviceAssembler.INSTANCE.convert2Dtos(conferenceRoomDevices);
    }

}
