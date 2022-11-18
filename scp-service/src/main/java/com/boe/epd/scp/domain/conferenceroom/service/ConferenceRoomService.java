package com.boe.epd.scp.domain.conferenceroom.service;

import com.boe.epd.scp.application.criteria.ConferenceRoomCriteria;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoom;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoomDevice;
import com.boe.epd.scp.domain.conferenceroom.converter.ConferenceRoomConverter;
import com.boe.epd.scp.domain.conferenceroom.converter.ConferenceRoomDeviceConverter;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.repository.bo.conferenceroom.ConferenceRoomDeviceBo;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomDoorplatesEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomTemplateEntity;
import com.boe.epd.scp.repository.mapper.ConferenceRoomCardsMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomDoorplatesMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomTemplateMapper;
import com.boe.epd.scp.repository.qo.ConferenceRoomBookingQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomDeviceQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomQo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/14 15:38
 */
@Service
@Slf4j
public class ConferenceRoomService {

    @Resource
    private ConferenceRoomMapper conferenceRoomMapper;
    @Resource
    private ConferenceRoomTemplateMapper conferenceRoomTemplateMapper;
    @Resource
    private ConferenceRoomDoorplatesMapper conferenceRoomDoorplatesMapper;
    @Resource
    private ConferenceRoomCardsMapper conferenceRoomCardsMapper;

    /**
     * 新增会议室
     *
     * @param criteria
     * @return
     */
    public Integer add(ConferenceRoomCriteria criteria) {
        ConferenceRoomEntity entity = ConferenceRoomConverter.INSTANCE.convert2Entity(criteria);
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        entity.setCreateBy(RequestHeaderContextHolder.getUserName());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateTime(LocalDateTime.now());
        conferenceRoomMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 删除会议室
     *
     * @param id
     * @return
     */
    public int remove(Integer id) {
        return conferenceRoomMapper.deleteById(id);
    }

    /**
     * 根据id查询会议室详情
     *
     * @param id
     * @return
     */
    public ConferenceRoom get(Integer id) {
        ConferenceRoomEntity entity = conferenceRoomMapper.selectById(id);
        return ConferenceRoomConverter.INSTANCE.convert2Domain(entity);
    }

    /**
     * 分页查询
     *
     * @param qo
     * @return
     */
    public PageInfo<ConferenceRoom> page(ConferenceRoomQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<ConferenceRoomEntity> pageInfo = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> conferenceRoomMapper.list(qo));
        return ConferenceRoomConverter.INSTANCE.convert2Domains(pageInfo);
    }

    /**
     * 根据id修改会议室基本信息
     *
     * @param criteria
     * @return
     */
    public Integer edit(ConferenceRoomCriteria criteria) {
        ConferenceRoomEntity entity = ConferenceRoomConverter.INSTANCE.convert2Entity(criteria);
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateTime(LocalDateTime.now());
        return conferenceRoomMapper.updateById(entity);
    }

    /**
     * 解绑wifi门牌模板
     *
     * @param conferenceRoomId
     * @param doorplateTemplateId
     * @return
     */
    public int unbindTemplate(Integer conferenceRoomId, Integer doorplateTemplateId) {
        return conferenceRoomTemplateMapper.deleteByRoomId(conferenceRoomId, doorplateTemplateId);
    }

    /**
     * 绑定wifi门牌模板
     *
     * @param conferenceRoomId
     * @param doorplateTemplateIds
     * @return
     */
    public int bindTemplates(Integer conferenceRoomId, List<Integer> doorplateTemplateIds) {
        var createTime = LocalDateTime.now();
        List<ConferenceRoomTemplateEntity> entities = doorplateTemplateIds.stream().map(d -> {
            ConferenceRoomTemplateEntity entity = ConferenceRoomTemplateEntity.builder()
                    .conferenceRoomId(conferenceRoomId)
                    .doorplateTemplateId(d)
                    .createTime(createTime)
                    .build();
            return entity;
        }).collect(Collectors.toList());
        return conferenceRoomTemplateMapper.insert(entities);
    }

    /**
     * 解绑wifi门牌
     *
     * @param conferenceRoomId
     * @param doorplateId
     * @return
     */
    public int unbindDoorplates(Integer conferenceRoomId, Integer doorplateId) {
        return conferenceRoomDoorplatesMapper.deleteByRoomId(conferenceRoomId, doorplateId);
    }

    /**
     * 解绑蓝牙门牌
     *
     * @param conferenceRoomId
     * @param cardId
     * @return
     */
    public int unbindCards(Integer conferenceRoomId, String cardId) {
        return conferenceRoomCardsMapper.deleteByRoomId(conferenceRoomId, cardId);
    }

    /**
     * 绑定wifi门牌
     *
     * @param conferenceRoomId
     * @param doorplateIds
     * @return
     */
    public int bindDoorplates(Integer conferenceRoomId, List<Integer> doorplateIds) {
        var createTime = LocalDateTime.now();
        List<ConferenceRoomDoorplatesEntity> entities = doorplateIds.stream().map(d ->
                ConferenceRoomDoorplatesEntity.builder()
                        .conferenceRoomId(conferenceRoomId)
                        .doorplateId(d)
                        .createTime(createTime)
                        .build()
        ).collect(Collectors.toList());
        return conferenceRoomDoorplatesMapper.insert(entities);
    }

    /**
     * 绑定蓝牙门牌
     *
     * @param conferenceRoomId
     * @param cardIds
     * @return
     */
    public int bindCards(Integer conferenceRoomId, List<String> cardIds) {
        var createTime = LocalDateTime.now();
        List<ConferenceRoomCardsEntity> entities = cardIds.stream().map(c ->
                ConferenceRoomCardsEntity.builder()
                        .conferenceRoomId(conferenceRoomId)
                        .cardId(c)
                        .createTime(createTime)
                        .build()
        ).collect(Collectors.toList());
        return conferenceRoomCardsMapper.insert(entities);
    }

    public int editRoomConfig(Integer conferenceRoomId, String roomConfig) {
        ConferenceRoomEntity entity = ConferenceRoomEntity.builder()
                .id(conferenceRoomId)
                .roomConfig(roomConfig)
                .build();
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateTime(LocalDateTime.now());
        return conferenceRoomMapper.updateRoomConfigById(entity);
    }

    public List<ConferenceRoomEntity> getRoomByIds(List<Integer> ids) {
        return conferenceRoomMapper.selectByIds(ids);
    }

    public List<ConferenceRoomEntity> getRooms(List<Integer> ids) {
        return conferenceRoomMapper.selectByIds(ids);
    }

    public PageInfo<ConferenceRoomEntity> getRoomsByBooking(ConferenceRoomBookingQo qo, int pageNum, int pageSize) {

        //没有权限
        List<String> userIds = qo.getUserIds();
        if (userIds != null && userIds.size() == 0) {
            return new PageInfo<>(Lists.newArrayListWithCapacity(0));
        }

        PageInfo<ConferenceRoomEntity> pageInfo = PageHelper.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> conferenceRoomMapper.selectByBooking(qo));

        return pageInfo;
    }

    /**
     * 分页查询设备
     *
     * @param qo
     * @return
     */
    public PageInfo<ConferenceRoomDevice> pageDevice(ConferenceRoomDeviceQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<ConferenceRoomDeviceBo> pageInfo = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> conferenceRoomMapper.listDevice(qo));
        return ConferenceRoomDeviceConverter.INSTANCE.convert2Domains(pageInfo);
    }

    /**
     * 分页查询已绑定设备
     *
     * @param roomIds
     * @return
     */
    public List<ConferenceRoomDevice> listBoundDevice(List<Integer> roomIds) {
        List<ConferenceRoomDeviceBo> list = conferenceRoomMapper.listBoundDevice(roomIds);
        return ConferenceRoomDeviceConverter.INSTANCE.convert2Domains(list);
    }
}
