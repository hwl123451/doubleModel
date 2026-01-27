package com.boe.epd.scp.application.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.application.assembler.MeetingAssembler;
import com.boe.epd.scp.application.assembler.MeetingCardsAssembler;
import com.boe.epd.scp.application.criteria.*;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.meeting.beans.Meeting;
import com.boe.epd.scp.domain.meeting.beans.MeetingCardSync;
import com.boe.epd.scp.domain.meeting.beans.MeetingCards;
import com.boe.epd.scp.domain.meeting.beans.MeetingTemplate;
import com.boe.epd.scp.domain.meeting.service.MeetingService;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.CardsSyncDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingCardsDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingDto;
import com.boe.epd.scp.repository.bo.card.CardBo;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.enums.CardRefreshStatusEnum;
import com.boe.epd.scp.repository.enums.FlushStatusEnum;
import com.boe.epd.scp.repository.enums.MeetingCardsStatusEnum;
import com.boe.epd.scp.repository.enums.StatusMapping;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.MeetingCardsQo;
import com.boe.epd.scp.repository.qo.MeetingQo;
import com.boe.epd.scp.repository.qo.MeetingTemplateQo;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/21 15:30
 */
@Service
@Slf4j
public class MeetingApplication {

    @Autowired
    private MeetingService meetingService;
    @Autowired
    private AuthorizationDomainService authorizationDomainService;
    @Autowired
    private TemplateMapper templateMapper;
    @Autowired
    private CardMapper cardMapper;
    @Autowired
    private MeetingMapper meetingMapper;
    private static final int MAX_CNT = 50;

    @Transactional(rollbackFor = Exception.class)
    public String add(MeetingTemplateCriteria criteria) {

        List<MeetingTemplateCriteria.CardTemplateCriteria> cards = criteria.getCards();

        //根据模板id获取预览图、屏幕大小
        String templateId = criteria.getTemplateId();
        TemplateEntity template = templateMapper.selectById(templateId);

        var meetingCriteria = MeetingCriteria.builder()
                .name(criteria.getName())
                .templateId(criteria.getTemplateId())
                .screenType(template.getScreenType())
                .previewPath(getPreviewPath(template.getBlocks()))
                .cards(cards.size())
                .build();
        // 新增蓝牙设备刷新
        String meetingId = meetingService.addMeeting(meetingCriteria);
        // 新增对应的蓝牙设备刷新详情信息
        meetingService.addMeetingCards(meetingId, cards);

        return meetingId;
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer remove(String meetingId) {
        // 删除蓝牙设备刷新
        int res = meetingService.removeMeeting(meetingId);
        // 删除对应的蓝牙设备刷新详情信息
        if (res > 0) {
            meetingService.removeMeetingCards(meetingId);
        }
        return res;
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer edit(MeetingTemplateCriteria criteria) {
        String meetingId = criteria.getId();
        List<MeetingTemplateCriteria.CardTemplateCriteria> cards = criteria.getCards();

        //根据模板id获取预览图、屏幕大小
        String templateId = criteria.getTemplateId();
        TemplateEntity template = templateMapper.selectById(templateId);

        List<MeetingCardsEntity> entities = meetingMapper.listCards(MeetingCardsQo.builder().meetingId(meetingId).build());
        // 删除对应的蓝牙设备刷新详情信息
        meetingService.removeMeetingCards(meetingId);

        int okCardsCount = 0;
        for (MeetingCardsEntity entity : entities) {
            String status = entity.getStatus();
            if (status != null && status.startsWith(CardRefreshStatusEnum.OK.getStatus())) {
                okCardsCount++;
            }
        }

        var meetingCriteria = MeetingCriteria.builder()
                .id(meetingId)
                .name(criteria.getName())
                .templateId(criteria.getTemplateId())
                .screenType(template.getScreenType())
                .previewPath(getPreviewPath(template.getBlocks()))
                .cards(cards.size())
                .okCards(okCardsCount)
                .build();

        // 新增蓝牙设备刷新
        int res = meetingService.editMeeting(meetingCriteria);
        if (CollectionUtils.isNotEmpty(cards)) {
            // 新增对应的蓝牙设备刷新详情信息
            meetingService.addMeetingCards(meetingId, cards, entities);
        }

        return res;
    }

    public PageResponseDto<MeetingDto> page(MeetingPageCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        //没有权限
        if (userIds != null && userIds.size() == 0) {
            return PageResponseDto.<MeetingDto>builder()
                    .total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
        }

        MeetingQo qo = MeetingQo.builder()
                .name(criteria.getName())
                .userIds(userIds)
                .build();
        PageInfo<Meeting> pageInfo = meetingService.page(qo, criteria.getPageNum(), criteria.getPageSize());
        List<Meeting> meetings = pageInfo.getList();
        meetings.forEach(m -> m.setFlushStatus(m.getOkCards() + "/" + m.getCards()));
        List<MeetingDto> dtos = MeetingAssembler.INSTANCE.convert2Dtos(meetings);
        return PageResponseDto.<MeetingDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public PageResponseDto<MeetingCardsDto> pageCards(String meetingId, PageCriteria criteria) {
        MeetingCardsQo qo = MeetingCardsQo.builder()
                .meetingId(meetingId)
                .build();
        PageInfo<MeetingCards> pageInfo = meetingService.pageCards(qo, criteria.getPageNum(), criteria.getPageSize());
        List<MeetingCards> meetingCards = pageInfo.getList();

        List<MeetingCardsDto> dtos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(meetingCards)) {
            meetingCards.forEach(m -> {

                String status1 = StringUtils.trimToEmpty(m.getStatus());
                String status = StatusMapping.convert(status1);

//                if (status.equals(CardRefreshStatusEnum.START.getStatus())) {
//                    status = MeetingCardsStatusEnum.WAIT.getType().toString();
//                } else if (status.startsWith(CardRefreshStatusEnum.NG.getStatus())) {
//                    status = String.valueOf(MeetingCardsStatusEnum.FAIL.getType());
//                } else if (status.equals(CardRefreshStatusEnum.RETRY.getStatus())
//                        || status.equals(CardRefreshStatusEnum.REFRESHING.getStatus())) {
//                    status = MeetingCardsStatusEnum.FLUSHING.getType().toString();
//                } else if (status.startsWith(CardRefreshStatusEnum.OK.getStatus())) {
//                    status = MeetingCardsStatusEnum.SUCCESS.getType() + "-" + status.split("-")[1];
//                }
                m.setStatus(status);
            });
            dtos = MeetingCardsAssembler.INSTANCE.convert2Dtos(meetingCards);
        }

        return PageResponseDto.<MeetingCardsDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public Integer flush(MeetingCardsCriteria criteria) {
        if (StringUtils.isEmpty(criteria.getId())) {
            throw new BusinessException(ResultCode.CARD_FLUSH_ID_IS_NULL);
        }
        if (CollectionUtils.isEmpty(criteria.getCardMacs())) {
            throw new BusinessException(ResultCode.PARAMS_ERROR);
        }
        MeetingTemplateQo qo = MeetingTemplateQo.builder()
                .meetingId(criteria.getId()).cardMacs(criteria.getCardMacs()).build();
        List<MeetingTemplate> list = meetingService.listMeetingTemplate(qo);
        List<MeetingCardSync> syncList = new ArrayList<>(list.size());
        for (MeetingTemplate m : list) {
            MeetingCardSync sync = MeetingCardSync.builder()
                    .meetingId(m.getId()).meetingCardId(m.getMeetingCardId())
                    .cardMac(m.getCardMac()).backgroundPath(m.getBgImgName())
                    .blocks(m.getBlocks()).stringBlocks(m.getStringBlocks())
                    .screenType(String.valueOf(m.getScreenSize()))
                    .side(FlushStatusEnum.getValue(criteria.getFlushType()))
                    .build();
            syncList.add(sync);
        }
        String sendType = "AP";
        if(criteria.getSendType()!=null&&  !criteria.getSendType().equals("AP"))
            sendType="WIFI";

        meetingService.cardsAsyncByAp(syncList,sendType);
        return syncList.size();
    }

    public MeetingDetailDto detail(String meetingId) {
        // 获取绑定的模板
        var meeting = meetingService.detailMeetingTemplate(meetingId);
        // 获取绑定的设备
        List<CardBo> bos = cardMapper.listByMeetingId(meetingId);
        // 拼接前端所需参数
        List<MeetingDetailDto.Card> cards = new ArrayList<>();
        bos.forEach(c -> {
            var card = new MeetingDetailDto.Card();
            card.setId(c.getId());
            card.setName(c.getName());
            card.setMac(c.getMac());
            card.setStatus(c.getStatus());
            card.setScreenType(c.getScreenType());
            card.setParams(TemplateUtils.convertStringBlocks2Params(c.getStringBlocks()));
            cards.add(card);
        });

        return MeetingDetailDto.builder()
                .meetingId(meetingId)
                .name(meeting.getName())
                .screenType(meeting.getScreenType())
                .templateId(meeting.getTemplateId())
                .cards(cards)
                .build();
    }

    @Autowired
    WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;
    @Autowired
    DoorplateMapper doorplateMapper;
    public void deviceOffline(List<String> mac){
        wifiAndBluetoothDeviceMapper.updateOfflineByMac(mac);
        doorplateMapper.updateOfflineByMac(mac);
    }


    public void cardsSyncByAp(List<CardsSyncDto.Content> contentList) {
        List<MeetingCardSync> syncList = MeetingCardsAssembler.INSTANCE.convertSyncDtos2Syncs(contentList);
        log.info("contentList: {}", syncList);

        // 按sendType分组：WIFI类型和AP类型分开处理
        Map<String, List<MeetingCardSync>> groupedByType = syncList.stream()
                .collect(Collectors.groupingBy(sync -> {
                    String type = sync.getSendType();
                    return (type == null || "AP".equals(type)) ? "AP" : "WIFI";
                }));

        // 分别下发WIFI设备
        if (groupedByType.containsKey("WIFI")) {
            List<MeetingCardSync> wifiDevices = groupedByType.get("WIFI");
            log.info("WIFI设备数量: {}, 开始下发", wifiDevices.size());
            meetingService.cardsAsyncByAp(wifiDevices, "WIFI");
        }

        // 分别下发AP设备
        if (groupedByType.containsKey("AP")) {
            List<MeetingCardSync> apDevices = groupedByType.get("AP");
            log.info("AP设备数量: {}, 开始下发", apDevices.size());
            meetingService.cardsAsyncByAp(apDevices, "AP");
        }
    }

    private String getPreviewPath(String blocks) {
        var jsonArray = JSON.parseArray(blocks);
        List<JSONObject> list = jsonArray.toJavaList(JSONObject.class);
        var jsonObject = list.stream().filter(l -> StringUtils.isNotBlank(l.getString("previewImage"))).findAny().orElse(null);
        if (jsonObject != null) {
            return jsonObject.getString("previewImage");
        }
        return null;
    }

    public boolean isExceed() {
        String userId = RequestHeaderContextHolder.getUserId();
        return meetingMapper.count(userId) >= MAX_CNT;
    }
}
