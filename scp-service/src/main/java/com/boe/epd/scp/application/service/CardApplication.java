package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.CardConferenceCriteria;
import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.application.criteria.CardPageCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.card.converter.CardConverter;
import com.boe.epd.scp.domain.card.service.CardService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.CardBindAo;
import com.boe.epd.scp.interfaces.rest.dto.CardConferenceDto;
import com.boe.epd.scp.interfaces.rest.dto.CardDto;
import com.boe.epd.scp.interfaces.rest.dto.LabelDto;
import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.entity.ApEntity;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.CardQo;
import com.boe.epd.scp.repository.qo.LabelQo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author JessieLzx
 * @since 2022/1/24
 */
@Service
@Slf4j
public class CardApplication {

    private static final Long REPORT_GAP = 900L;
    private static final String SCREEN_PREFIX = "BLE_";
    private final String originalSize74 = "074";
    private final String originalSize42 = "042";
    private final String originalSize122 = "122";
    private final String bleSize74 = "BLE_74";
    private final String bleSize42 = "BLE_42";
    private final String bleSize122 = "BLE_122";
    @Autowired
    private CardService cardService;
    @Autowired
    private AuthorizationDomainService authorizationDomainService;
    @Autowired
    private CardMapper cardMapper;
    @Autowired
    private LabelMapper labelMapper;
    @Autowired
    private AuthorizationMapper authorizationMapper;
    @Autowired
    private ApMapper apMapper;
    @Autowired
    private MeetingMapper meetingMapper;
    @Autowired
    private ConferenceBookingMapper conferenceBookingMapper;
    @Autowired
    private ConferenceMapper conferenceMapper;
    @Autowired
    private ConferenceRoomCardsMapper conferenceRoomCardsMapper;
    @Autowired
    private ConferenceCardsMapper conferenceCardsMapper;
    @Autowired
    private Sequence sequence;
    @Autowired
    private CardApplication cardApplication;

    @Transactional(rollbackFor = Exception.class)
    public int add(CardCriteria criteria) {
        return cardService.add(criteria);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(CardCriteria criteria) {
        cardService.update(criteria);
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer remove(String id) {
        ResultCode result = ResultCode.OK;
        //如果蓝牙设备被预约会议
/*        List<Integer> conferenceIds = conferenceCardsMapper.countByCardId(id);
        //拿到会议id后 -- 先看会议是否被取消 后看会议是否结束
        if (conferenceIds != null && conferenceIds.size() != 0) {
            List<Integer> ids = conferenceBookingMapper.selectByConferenceIds(conferenceIds);
            if (ids != null && ids.size() != 0) {
                List<ConferenceEntity> conferences = conferenceMapper.selectByIds(ids, new Date());
                if (conferences != null && conferences.size() != 0) {
                    throw new BusinessException(ResultCode.CARD_DELETE_FAIL_BOOKED);
                }
            }
        }
        //如果蓝牙设备有正在刷新的任务
        Integer count = meetingMapper.countByCardId(id);
        if (count > 0) {
            throw new BusinessException(ResultCode.CARD_DELETE_FAIL_FLUSH);
        }

        //如果有会议室绑定该蓝牙设备
        Integer card = conferenceRoomCardsMapper.selectByCardId(id);
        if (card > 0) {
            result = ResultCode.CARD_DELETE_BANDED;
        }*/
        //conferenceCardsMapper.
//        conferenceRoomCardsMapper.deleteByCardId(id);
        cardMapper.updateCardExtra(id);
        meetingMapper.deleteMeetingCardsByCardId(id);
        cardMapper.deleteById(id);
        cardMapper.deleteCardLocationByCardId(id);
        return result.getCode();
    }

    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<CardDto> pageAll(CardPageCriteria criteria) {
        Integer roleId = RequestHeaderContextHolder.getRoleId();
        List<String> userIds = authorizationDomainService.getAuthorization();
        //user name filter
        if (StringUtils.isNotEmpty(criteria.getUserName())) {
            userIds = authorizationDomainService.getAuthUserIdsByUsername(criteria.getUserName());
            if (CollectionUtils.isEmpty(userIds)) {
                return PageResponseDto.<CardDto>builder()
                        .total(0L).list(com.google.common.collect.Lists.newArrayListWithCapacity(0)).current(0).build();
            }
        }
        criteria.setUserIds(userIds);
        //显示全部设备
        CardQo qo = CardQo.builder()
                .name(criteria.getName())
                .mac(criteria.getMac())
                .screenType(criteria.getScreenType())
                .status(criteria.getStatus())
                .userIds(criteria.getUserIds())
                .build();
        List<String> cardTypes = criteria.getCardTypes();
        if (cardTypes != null && cardTypes.size() > 0) {
            List<String> fwTypes = new ArrayList<>();
            for (String cardType : cardTypes) {
                fwTypes.add(cardType.split("_")[0]);
            }
            qo.setFwTypes(fwTypes);
        }

        PageInfo<CardAllBo> bos;
        if (criteria.getMac() != null && criteria.getMac().length() == 17 && roleId == SysRoleEnum.PLATFORM_ADMIN) {
            qo.setUserIds(Collections.emptyList());
            bos = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                    doSelectPageInfo(() -> cardMapper.listPlatform(qo));
        } else {
            bos = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                    doSelectPageInfo(() -> cardMapper.list(qo));
        }
        PageInfo<CardDto> pageInfo = CardConverter.INSTANCE.convertCardToPageDto(bos);
        return PageResponseDto.<CardDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }

    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<CardConferenceDto> pageAllConference(CardConferenceCriteria criteria) {
        //1.拿到可以被使用的userIds
        List<String> userIds = authorizationDomainService.getAuthorization();
        //2.根据起止时间找到会议时间重合的会议 拿到conferenceIds
        List<Integer> conferenceIds = conferenceMapper.getConferenceIdsInThisPeriod(criteria.getStartTime(), criteria.getEndTime(), userIds);
        //3.到conference_cards表里找到这些cardIds
        List<String> cardIds = null;
        if (CollectionUtils.isNotEmpty(conferenceIds)) {
            cardIds = conferenceCardsMapper.selectCardIdsByConferenceIds(conferenceIds);
        }
        //显示全部设备
        CardQo qo = CardQo.builder()
                .name(criteria.getName())
                .mac(criteria.getMac())
                .screenType(criteria.getScreenType())
                .userIds(userIds)
                .cardIds(cardIds)
                .build();
        PageInfo<CardAllBo> bos = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> cardMapper.listConference(qo));
        PageInfo<CardConferenceDto> pageInfo = CardConverter.INSTANCE.convertCardToPageConferenceDto(bos);
        return PageResponseDto.<CardConferenceDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }


    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<LabelDto> pageNew(CardPageCriteria criteria) {
        List<String> apMacs = getAllowedApMacs();
        if (CollectionUtils.isEmpty(apMacs)) {
            return PageResponseDto.<LabelDto>builder().total(0L).list(Collections.emptyList()).current(criteria.getPageNum()).build();
        }
        criteria.setApMacs(apMacs);
        //显示新设备
        if (criteria.getScreenType() != null && criteria.getScreenType().startsWith(SCREEN_PREFIX)) {
            String size = criteria.getScreenType().split("_")[1];
            criteria.setScreenType(size);
        }
        LabelQo qo = LabelQo.builder()
                .name(criteria.getName())
                .imei(criteria.getMac())
                .screenType(criteria.getScreenType())
                .status(criteria.getStatus())
                .apMacs(criteria.getApMacs())
                .build();
        PageInfo<LabelEntity> entities = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> labelMapper.list(qo));
        PageInfo<LabelDto> pageInfo = CardConverter.INSTANCE.convertLabelToPageDto(entities);
        //分别在线离线状态
        for (LabelDto dto : pageInfo.getList()) {
            //处理screenType字段
//            String[] screenInfo = dto.getScreenType().split("_");
//            if (screenInfo[1].equals(originalSize74)) {
//                dto.setScreenType(bleSize74);
//            }
//            if (screenInfo[1].equals(originalSize122)) {
//                dto.setScreenType(bleSize122);
//            }
//            if (screenInfo[1].equals(originalSize42)) {
//                dto.setScreenType(bleSize42);
//            }
            dto.setStatus("online");
            //上报时间相距现在时间差 大于15分钟则为离线 小于等于15分钟为在线
           /*LocalDateTime reportTime = dto.getReportTime();
            long duration = Duration.between(reportTime, LocalDateTime.now()).toSeconds();
            if (duration > REPORT_GAP) {
                dto.setStatus("offline");
            }
            if (duration <= REPORT_GAP) {
                dto.setStatus("online");
            }*/
        }
        return PageResponseDto.<LabelDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }

    private List<String> getAllowedUserIds() {
        List<String> userIds = Lists.newArrayList();
        Integer currentUserRoleId = RequestHeaderContextHolder.getRoleId();
        //如果登录用户是普通管理员
        if (currentUserRoleId == 3) {
            //找出此普通管理员和其所有普通用户的id
            userIds = currentUserIsNormalAdmin();
        }
        //如果登录用户是平台管理员
        if (currentUserRoleId == 2) {
            //找出此平台管理员下的所有普通管理员和所有普通用户的id
            userIds = currentUserIsPlatformAdmin();
        }
        //如果登录用户是超级管理员
        if (currentUserRoleId == 1) {
            //找出此超级管理员下的所有平台管理员，所有普通管理员和所有普通用户的id
            userIds = currentUserIsSuperAdmin();
        }
        userIds.add(RequestHeaderContextHolder.getUserId());
        return userIds;
    }

    private List<String> getAllowedApMacs() {
        List<String> userIds = authorizationDomainService.getAuthorization();
        List<String> apMacs = Lists.newArrayList();
        if (userIds != null) {
            apMacs = apMapper.selectAllApMacsByUserIds(userIds);
        }
        if (apMacs.size() == 0) {
            return null;
        }
        return apMacs;
    }

    private List<String> currentUserIsNormalAdmin() {
        return authorizationMapper.selectByParentUserId(RequestHeaderContextHolder.getUserId());
    }

    private List<String> currentUserIsPlatformAdmin() {
        List<String> normalAdminIds = authorizationMapper.selectByParentUserId(RequestHeaderContextHolder.getUserId());
        List<String> userIds = authorizationMapper.selectByParentUserIds(normalAdminIds);
        userIds.addAll(normalAdminIds);
        return userIds;
    }

    private List<String> currentUserIsSuperAdmin() {
        List<String> platformAdminIds = authorizationMapper.selectByParentUserId(RequestHeaderContextHolder.getUserId());
        List<String> normalAdminIds = authorizationMapper.selectByParentUserIds(platformAdminIds);
        List<String> userIds = authorizationMapper.selectByParentUserIds(normalAdminIds);
        userIds.addAll(platformAdminIds);
        userIds.addAll(normalAdminIds);
        return userIds;
    }

    @Transactional(rollbackFor = Exception.class)
    public int bindLabelToCard(Integer labelId) {
        LabelEntity label = labelMapper.selectById(labelId);
        CardEntity card = new CardEntity();
        card.setId("h" + sequence.nextId());
        card.setBattery(label.getBattery());
        card.setMac(label.getImei());
        card.setName(label.getImei());
        String[] screenInfo = label.getScreenType().split("_");
        String sizeInfo = screenInfo[1];
        int size = Integer.parseInt(sizeInfo);
        card.setScreenType("BLE_" + size);
        card.setFwType(screenInfo[0]);
        String version = label.getVersion().substring(6);
        card.setVersion(version);
        //上报时间相距现在时间差 大于15分钟则为离线 小于等于15分钟为在线
        LocalDateTime reportTime = label.getReportTime();
        long duration = Duration.between(LocalDateTime.now(), reportTime).toSeconds();
        if (duration > REPORT_GAP) {
            card.setStatus("offline");
        }
        if (duration <= REPORT_GAP) {
            card.setStatus("online");
        }
        card.setCreateTime(LocalDateTime.now());
        //绑定的时候先找到label对应的ap 把设备绑到ap对应的用户上 找不到绑定到当前登录用户上
        ApEntity ap = apMapper.selectByImei(label.getApMac());
        if (ap != null && ap.getUserId() != null) {
            card.setUserId(ap.getUserId());
        }
        if (ap == null || ap.getUserId() == null) {
            card.setUserId(RequestHeaderContextHolder.getUserId());
        }
        return cardMapper.insert(card);
    }

    public CardBindAo bindLabelToCards(String labelIds) {
        List<String> ids = Arrays.asList(labelIds.split(","));
        int total, success;
        total = ids.size();
        success = (int) ids.stream().filter(o -> cardApplication.bindLabelToCard(Integer.valueOf(o)) > 0).count();
        return CardBindAo.builder().total(total).success(success).build();
    }

}
