package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.ConferenceAssembler;
import com.boe.epd.scp.application.criteria.ConferenceCriteria;
import com.boe.epd.scp.application.criteria.ConferenceListCriteria;
import com.boe.epd.scp.application.criteria.ConferenceTemplateAndCardsCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.conference.beans.MyBookingBo;
import com.boe.epd.scp.domain.conference.service.ConferenceService;
import com.boe.epd.scp.domain.conferenceroom.service.ConferenceRoomService;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.infrastructure.util.TimeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.BookingDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceListDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferencePageDto;
import com.boe.epd.scp.interfaces.rest.dto.MyBookingDto;
import com.boe.epd.scp.repository.bo.card.DeviceInfoBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceListBo;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.enums.DeviceTypeEnum;
import com.boe.epd.scp.repository.enums.FlushStateEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.ConferenceListQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomBookingQo;
import com.boe.epd.scp.repository.qo.MyBookingConferenceQo;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Service
@Slf4j
public class ConferenceApplication {

    @Autowired
    private ConferenceService conferenceService;

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    @Autowired
    private ConferenceRoomService conferenceRoomService;

    @Autowired
    private ConferenceRoomMapper conferenceRoomMapper;

    @Autowired
    private AuthorizationMapper authorizationMapper;

    @Autowired
    private ConferenceBookingMapper conferenceBookingMapper;

    @Autowired
    private ConferenceMapper conferenceMapper;

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private ConferenceRoomCardsMapper conferenceRoomCardsMapper;

    private final static String OK="ok";

    @Transactional(rollbackFor = Exception.class)
    public int add(ConferenceCriteria criteria) {
        boolean exist = conferenceService.checkExistConference(criteria.getStartTime(),
                criteria.getEndTime(), criteria.getRoomId());
        if (exist) {
            throw new BusinessException(ResultCode.CONFERENCE_ALREADY_EXSIT);
        }
        ConferenceRoomEntity entity = conferenceRoomMapper.selectById(criteria.getRoomId());
        String currentUser = RequestHeaderContextHolder.getUserId();
        if (!entity.getUserId().equals(currentUser)&&!authorizationMapper.selectByParentUserId(entity.getUserId()).contains(currentUser)) {
            throw new BusinessException(ResultCode.NO_RIGHTS);
        }
        int conferenceId = conferenceService.addConference(criteria);
        conferenceService.addConferenceBooking(conferenceId);

        //刷新门牌
        conferenceService.refreshDoorplateImmediately(criteria.getRoomId());
        conferenceService.scheduleRefreshDoorplate(conferenceId, criteria.getRoomId(),
                criteria.getStartTime(), criteria.getEndTime());

        return conferenceId;
    }

    @Transactional(rollbackFor = Exception.class)
    public void addTemplateAndCards(ConferenceTemplateAndCardsCriteria criteria) {
        Integer conferenceId = criteria.getConferenceId();
        //绑定模板
        conferenceService.bindTemplate(conferenceId, criteria.getTemplateId(), criteria.getPreFlushTime());
        //绑定蓝牙桌牌
        conferenceService.bindCards(conferenceId, criteria.getCards());
        //刷门牌和蓝牙
        conferenceService.scheduleRefreshCardsPicture(criteria, conferenceId);
    }

    public void cancel(int conferenceId) {

        LocalDateTime now = LocalDateTime.now();
        ConferenceEntity conferenceEntity = conferenceMapper.selectById(conferenceId);
        if (now.isAfter(conferenceEntity.getEndTime())) {
            throw new BusinessException(ResultCode.CONFERENCE_CANCEL_ERROR_ALREADY_END);
        } else if (now.isAfter(conferenceEntity.getStartTime())) {
            throw new BusinessException(ResultCode.CONFERENCE_CANCEL_ERROR_ALREADY_START);
        }

        boolean res;

        try {
            res = conferenceBookingMapper.cancel(conferenceId) > 0;
        } catch (Exception e) {
            log.error("会议取消错误:{}", e);
            throw new BusinessException(ResultCode.CONFERENCE_CANCEL_ERROR);
        }

        if (!res) {
            log.error("会议不存在:{}", conferenceId);
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.CONFERENCE_NOT_EXSIT, String.valueOf(conferenceId)));
        }

        //取消任务
        conferenceService.refreshDoorplateImmediately(conferenceEntity.getRoomId());
        conferenceService.unscheduleConference(conferenceId);
    }

    /**
     * 删除会议室下所有会议（会级联删除相关表）
     *
     * @param roomId
     */
    public List<Integer> deleteByRoomId(int roomId) {
        List<Integer> conferenceIds = conferenceBookingMapper.selectByRoomId(roomId);
        try {
            if (!CollectionUtils.isEmpty(conferenceIds)) {
                conferenceBookingMapper.cancelByRoomId(roomId);
            }
        } catch (Exception e) {
            log.error("会议删除错误:{}", e);
            throw new BusinessException(ResultCode.CONFERENCE_DELETE_ERROR);
        }
        return conferenceIds;
    }

    public Map<String, List<MyBookingDto>> list(MyBookingConferenceQo qo) {
        String userId = RequestHeaderContextHolder.getUserId();

        List<ConferenceBo> conferences = conferenceService.getConferences(userId, qo.getStartTime(), qo.getEndTime());
        if (CollectionUtils.isEmpty(conferences)) {
            return new HashMap<>();
        }

        List<Integer> conferenceIds = conferences.stream().map(ConferenceBo::getConferenceId).collect(Collectors.toList());

        List<MyBookingBo> boList = ConferenceAssembler.INSTANCE.convert2MyBookingBoList(conferences);

        //补预约信息
        conferenceService.dualWithStatus(boList, conferenceIds);

        //补会议室信息
        Map<String, List<MyBookingBo>> boMap = new HashMap<>();
        for (MyBookingBo bo : boList) {
//            if(bo.getEndTime().getMinute()<30){
//                bo.setEndTime(bo.getEndTime().plusMinutes(30-bo.getEndTime().getMinute()));
//            }else {
//                bo.setEndTime(bo.getEndTime().plusMinutes(60-bo.getEndTime().getMinute()));
//            }
            String day = TimeUtils.formatLocalDateTime(bo.getStartTime(), "yyyy-MM-dd");
            List<MyBookingBo> list = boMap.computeIfAbsent(day, k -> new ArrayList<>());
            list.add(bo);
        }
        Map<String, List<MyBookingDto>> dtoMap = new TreeMap<>();
        boMap.forEach((day, bos) -> {
            bos.sort(Comparator.comparing(MyBookingBo::getStartTime));
            dtoMap.put(day, ConferenceAssembler.INSTANCE.convert2MyBookingDtoList(bos));
        });
        return dtoMap;
    }

    public PageResponseDto<ConferencePageDto> getMeetings(ConferenceListCriteria criteria) {

        List<ConferencePageDto> list = Lists.newArrayList();

        //1、分页查询，获取该用户能看见的所有会议室
        List<String> userIds = authorizationDomainService.getAuthorization();
        ConferenceRoomBookingQo qo = ConferenceRoomBookingQo.builder().userIds(userIds).build();
        BeanUtils.copyProperties(criteria, qo);
        PageInfo<ConferenceRoomEntity> pageInfo = conferenceRoomService.getRoomsByBooking(qo, criteria.getPageNum(), criteria.getPageSize());
        List<ConferenceRoomEntity> rooms = pageInfo.getList();
        if (CollectionUtils.isEmpty(rooms)) {
            //没有会议室权限
            return PageResponseDto.<ConferencePageDto>builder()
                    .total(0L).current(0).list(list).build();
        }

        List<Integer> roomIds = Lists.newArrayListWithCapacity(rooms.size());

        rooms.forEach(room -> {

            Integer id = room.getId();
            String roomConfig = room.getRoomConfig();
            roomIds.add(id);

            //添加会议室id 和 名称
            ConferencePageDto dto = ConferencePageDto.builder().roomId(id)
                    .roomName(room.getRoomName()).roomConfig(roomConfig).list(Lists.newArrayListWithCapacity(0)).build();

            list.add(dto);
        });

        //2、根据会议室，获取这些会议室下，指定时间段内的所有会议
        ConferenceListQo conferenceQo = ConferenceAssembler.INSTANCE.convertConferenceListCriteria2Qo(criteria);
        conferenceQo.setRoomIds(roomIds);
        List<ConferenceListBo> bos = conferenceService.getByTime(conferenceQo);
        if (CollectionUtils.isEmpty(bos)) {
            //有会议室权限，没有会议
            return PageResponseDto.<ConferencePageDto>builder()
                    .total(pageInfo.getTotal()).list(list).current(criteria.getPageNum()).build();
        }

        List<ConferenceListDto> dtoList = ConferenceAssembler.INSTANCE.convert2ConferenceListDtos(bos);

        //添加会议室具体的会议
        Map<Integer, ConferencePageDto> pageDtoMap = list.stream().collect(Collectors.toMap(ConferencePageDto::getRoomId, t -> t));
        dtoList.forEach(dto -> {
            Integer roomId = dto.getRoomId();
            ConferencePageDto conferencePageDto = pageDtoMap.get(roomId);
            if (conferencePageDto != null) {
                List<ConferenceListDto> conferenceListDtos = conferencePageDto.getList();
                conferenceListDtos.add(dto);
            }
        });

        return PageResponseDto.<ConferencePageDto>builder()
                .total(pageInfo.getTotal()).list(list).current(criteria.getPageNum()).build();
    }

    public List<BookingDeviceDto> devices(Integer id) {
        List<BookingDeviceDto> devices=new ArrayList<>();
        List<DeviceInfoBo> cards=cardMapper.selectCardInfoByConferenceId(id);
        List<DeviceInfoBo> wifiDoorplates=conferenceRoomCardsMapper.selectWifiDoorplateInfoByConferenceId(id);
        List<DeviceInfoBo> cardDoorplates=conferenceRoomCardsMapper.selectCardDoorplateInfoByConferenceId(id);
        wifiDoorplates.addAll(cardDoorplates);
        if(!CollectionUtils.isEmpty(cards)){
            cards.forEach(card->{
                Integer state;
                if(StringUtils.isEmpty(card.getStatus())){
                    state= FlushStateEnum.UN_FLUSHED.getType();
                }else {
                    if(card.getStatus().contains(OK)){
                        state=FlushStateEnum.FLUSHED.getType();
                    }else {
                        state= FlushStateEnum.UN_FLUSHED.getType();
                    }
                }
                card.setMac(card.getMac().replace(" ",""));
                devices.add(BookingDeviceDto.builder().type(DeviceTypeEnum.CARD.getType()).name(StringUtils.isBlank(card.getName())?card.getMac().substring(card.getMac().length()-4):card.getName()).status(state).build());
            });
        }
        if(!CollectionUtils.isEmpty(wifiDoorplates)){
            wifiDoorplates.forEach(doorplate->{
                Integer state;
                if(StringUtils.isEmpty(doorplate.getStatus())){
                    state= FlushStateEnum.UN_FLUSHED.getType();
                }else {
                    if(doorplate.getStatus().contains(OK)){
                        state=FlushStateEnum.FLUSHED.getType();
                    }else {
                        state= FlushStateEnum.UN_FLUSHED.getType();
                    }
                }
                doorplate.setMac(doorplate.getMac().replace(" ",""));
                devices.add(BookingDeviceDto.builder().type(DeviceTypeEnum.WIFI.getType()).name(StringUtils.isBlank(doorplate.getName())?doorplate.getMac().substring(doorplate.getMac().length()-4):doorplate.getName()).status(state).build());
            });
        }
        return devices;
    }

    public void finish(Integer id) {
        LocalDateTime endTime =  LocalDateTime.now();
        /*if(endTime.getMinute()<=30){
            endTime=endTime.plusMinutes(30-endTime.getMinute());
        }else {
            endTime=endTime.plusMinutes(60-endTime.getMinute());
        }*/

        ConferenceEntity entity=conferenceMapper.selectById(id);
        if(entity!=null) {
            conferenceMapper.finishConference(id,endTime);
            //取消任务
            conferenceService.refreshDoorplateImmediately(entity.getRoomId());
            conferenceService.unscheduleConference(id);
        }

    }

}
