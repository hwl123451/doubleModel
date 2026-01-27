package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.CardConferenceCriteria;
import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.application.criteria.CardPageCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.card.converter.CardConverter;
import com.boe.epd.scp.domain.card.service.CardService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.wifi.device.hooks.DoorplateHookManager;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.*;
import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.bo.card.CardWithDualModeBO;
import com.boe.epd.scp.repository.entity.*;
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

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author JessieLzx
 * @since 2022/1/24
 */
@Service
@Slf4j
public class CardApplication {

	private static final Long BLE_REPORT_GAP = 900L;
	private static final Long WIFI_REPORT_GAP = 210L;
	private static final String SCREEN_PREFIX = "BLE_";
	private final String originalSize74 = "074";
	private final String originalSize42 = "042";
	private final String originalSize122 = "122";
	private final String bleSize74 = "BLE_74";
	private final String bleSize42 = "BLE_42";
	private final String bleSize122 = "BLE_122";

	private static final String ONLINE = "online";
	private static final String OFFLINE = "offline";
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

	@Autowired
	private DoorplateMapper doorplateMapper;

	@Autowired
	private DoorplateHookManager doorplateHookManager;

	@Autowired
	private ConferenceRoomDoorplatesMapper conferenceRoomDoorplatesMapper;

	@Autowired
	private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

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
		String mac = cardMapper.selectMacById(id);
		DoorplateEntity entity = doorplateMapper.selectByMac(mac);
		if (entity != null) {
			deleteDoorTemplate(entity.getId());
		}
		cardMapper.updateCardExtra(id);
		meetingMapper.deleteMeetingCardsByCardId(id);
		cardMapper.deleteById(id);
		cardMapper.deleteCardLocationByCardId(id);
		doorplateMapper.deleteByMac(mac);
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
	public PageResponseDto<CardWithDualModeDto> pageAllNew(CardPageCriteria criteria) {
		Integer roleId = RequestHeaderContextHolder.getRoleId();
		List<String> userIds = authorizationDomainService.getAuthorization();
		//user name filter
		if (StringUtils.isNotEmpty(criteria.getUserName())) {
			userIds = authorizationDomainService.getAuthUserIdsByUsername(criteria.getUserName());
			if (CollectionUtils.isEmpty(userIds)) {
				return PageResponseDto.<CardWithDualModeDto>builder()
						.total(0L).list(com.google.common.collect.Lists.newArrayListWithCapacity(0)).current(0).build();
			}
		}
		LocalDateTime now = LocalDateTime.now();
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

		List<CardWithDualModeBO> cardWithDualModeBOList;
		if (criteria.getMac() != null && criteria.getMac().length() == 17 && roleId == SysRoleEnum.PLATFORM_ADMIN) {
			qo.setUserIds(Collections.emptyList());
			cardWithDualModeBOList = cardMapper.listPlatformNew(qo);
		} else {
			cardWithDualModeBOList = cardMapper.listNew(qo);
		}

		if (cardWithDualModeBOList.isEmpty()) {
			return PageResponseDto.<CardWithDualModeDto>builder()
					.total(0L).list(new ArrayList<>()).current(criteria.getPageNum()).build();
		}
		String wifiStatus;
		String bleStatus;
		String battery;
		String signal;
		LocalDateTime reportTime;
		List<CardWithDualModeDto> cardWithDualModeDtoList = new ArrayList<>();
		for (CardWithDualModeBO cardWithDualModeBO : cardWithDualModeBOList) {
			Integer offline = cardWithDualModeBO.getOffline();
			//双模
			if ("CN".equals(cardWithDualModeBO.getFwType()) || "CT".equals(cardWithDualModeBO.getFwType())) {
				if (cardWithDualModeBO.getBleReportTime() == null && cardWithDualModeBO.getWifiReportTime() != null) {
					bleStatus = OFFLINE;
					long wifiSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
					wifiStatus = wifiSeconds > WIFI_REPORT_GAP ? OFFLINE : ONLINE;
					battery = cardWithDualModeBO.getWifiBattery();
					signal = cardWithDualModeBO.getWifiSignal();
					reportTime = cardWithDualModeBO.getWifiReportTime();
				} else if (cardWithDualModeBO.getWifiReportTime() == null && cardWithDualModeBO.getBleReportTime() != null) {
					wifiStatus = OFFLINE;
					long bleSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
					bleStatus = bleSeconds > BLE_REPORT_GAP ? OFFLINE : ONLINE;
					battery = cardWithDualModeBO.getBleBattery();
					signal = cardWithDualModeBO.getBleSignal();
					reportTime = cardWithDualModeBO.getBleReportTime();
				} else if (cardWithDualModeBO.getWifiReportTime() != null && cardWithDualModeBO.getBleReportTime() != null) {
					long wifiSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
					long bleSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
					if (wifiSeconds > bleSeconds) {
						wifiStatus = OFFLINE;
						long bleSecondsAll = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
						bleStatus = bleSecondsAll > BLE_REPORT_GAP ? OFFLINE : ONLINE;
						battery = cardWithDualModeBO.getBleBattery();
						signal = cardWithDualModeBO.getBleSignal();
						reportTime = cardWithDualModeBO.getBleReportTime();
					} else {
						bleStatus = OFFLINE;
						long wifiSecondsAll = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
						wifiStatus = wifiSecondsAll > WIFI_REPORT_GAP ? OFFLINE : ONLINE;
						battery = cardWithDualModeBO.getWifiBattery();
						signal = cardWithDualModeBO.getWifiSignal();
						reportTime = cardWithDualModeBO.getWifiReportTime();
					}
				} else {
					bleStatus = cardWithDualModeBO.getStatus();
					wifiStatus = null;
					battery = cardWithDualModeBO.getBattery();
					signal = cardWithDualModeBO.getBleSignal();
					reportTime = cardWithDualModeBO.getBleReportTime();
				}
				if (offline != null && offline == 1) wifiStatus = OFFLINE;
				cardWithDualModeDtoList.add(CardWithDualModeDto.builder()
						.id(cardWithDualModeBO.getId())
						.apMac(cardWithDualModeBO.getApMac())
						.fwType(cardWithDualModeBO.getFwType())
						.mac(cardWithDualModeBO.getMac())
						.screenType(cardWithDualModeBO.getScreenType())
						.version(cardWithDualModeBO.getVersion())
						.createBy(cardWithDualModeBO.getCreateBy())
						.wifiStatus(wifiStatus)
						.status(bleStatus)
						.signal(signal)
						.battery(battery)
						.name(cardWithDualModeBO.getName())
						.mac(cardWithDualModeBO.getMac())
						.reportTime(reportTime)
						.build());

			} else {
				battery = cardWithDualModeBO.getBleBattery();
				signal = cardWithDualModeBO.getBleSignal();
				reportTime = cardWithDualModeBO.getBleReportTime();
				if (reportTime != null) {
					long bleSeconds = ChronoUnit.SECONDS.between(reportTime, now);
					bleStatus = bleSeconds > BLE_REPORT_GAP ? OFFLINE : ONLINE;
					cardWithDualModeDtoList.add(CardWithDualModeDto.builder()
							.id(cardWithDualModeBO.getId())
							.apMac(cardWithDualModeBO.getApMac())
							.fwType(cardWithDualModeBO.getFwType())
							.mac(cardWithDualModeBO.getMac())
							.screenType(cardWithDualModeBO.getScreenType())
							.version(cardWithDualModeBO.getVersion())
							.createBy(cardWithDualModeBO.getCreateBy())
							.wifiStatus(null)
							.status(bleStatus)
							.signal(signal)
							.battery(battery)
							.name(cardWithDualModeBO.getName())
							.reportTime(reportTime)
							.build());
				} else {
					cardWithDualModeDtoList.add(CardWithDualModeDto.builder()
							.id(cardWithDualModeBO.getId())
							.apMac(cardWithDualModeBO.getApMac())
							.fwType(cardWithDualModeBO.getFwType())
							.mac(cardWithDualModeBO.getMac())
							.screenType(cardWithDualModeBO.getScreenType())
							.version(cardWithDualModeBO.getVersion())
							.createBy(cardWithDualModeBO.getCreateBy())
							.wifiStatus(null)
							.status(cardWithDualModeBO.getStatus())
							.signal(signal)
							.battery(battery)
							.name(cardWithDualModeBO.getName())
							.reportTime(reportTime)
							.build());
				}
			}
		}

		List<CardWithDualModeDto> resList = cardWithDualModeDtoList.stream()
				.filter(dto -> {
					String status = criteria.getStatus();
					String wifiStatusCriteria = criteria.getWifiStatus();

					// 1. 如果指定了 wifiStatusCriteria, 返回双模设备
					if (wifiStatusCriteria != null) {
						return dto.getWifiStatus() != null;
					}

					// 2. 否则按 status 过滤
					if (ONLINE.equals(status)) {
						// 只要任一状态在线即可
						return ONLINE.equals(dto.getStatus()) || ONLINE.equals(dto.getWifiStatus());
					} else if (OFFLINE.equals(status)) {
						// 双模设备：必须两个都离线
						if ("CT".equals(dto.getFwType()) || "CN".equals(dto.getFwType())) {
							return OFFLINE.equals(dto.getStatus()) && OFFLINE.equals(dto.getWifiStatus());
						} else {
							// 单模设备：只需 status 离线
							return OFFLINE.equals(dto.getStatus());
						}
					} else {
						// status 为 null：全部保留
						return true;
					}
				})
				.collect(Collectors.toList());
		int total = resList.size();
		int pageNum = criteria.getPageNum(); // 1-based
		int pageSize = criteria.getPageSize();
		if (total == 0) {
			return PageResponseDto.<CardWithDualModeDto>builder()
					.total(0L)
					.list(Collections.emptyList())
					.current(pageNum)
					.build();
		}
		// 计算起始索引（0-based）
		int fromIndex = (pageNum - 1) * pageSize;
		int toIndex = Math.min(fromIndex + pageSize, total);
		List<CardWithDualModeDto> pageList = resList.subList(fromIndex, toIndex);

		return PageResponseDto.<CardWithDualModeDto>builder()
				.total((long) total).list(pageList).current(pageNum).build();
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
	public int bindLabelToCard(Integer id) {
		LabelEntity label = labelMapper.selectById(id);
		String screenType = label.getScreenType();
		String fwType = screenType.split("_")[0];
		if ("CN".equals(fwType) || "CT".equals(fwType)) {
			insertIntoDoorplate(label);
			insertIntoCard(label);
			return 1;
		} else {
			return insertIntoCard(label);
		}
	}

	public int insertIntoCard(LabelEntity label) {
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
		String version = String.valueOf(Integer.parseInt(label.getVersion().replaceAll("[^0-9]", "")));
		card.setVersion(version);
		card.setStatus("online");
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

	public int insertIntoDoorplate(LabelEntity label) {
		DoorplateEntity entity = new DoorplateEntity();
		entity.setMac(label.getImei());
		entity.setUserId(RequestHeaderContextHolder.getUserId());
		entity.setCreateBy(RequestHeaderContextHolder.getUserName());
		entity.setCreateTime(LocalDateTime.now());
		entity.setBattery(Integer.valueOf(label.getBattery()));
		entity.setCreateTime(LocalDateTime.now());
		entity.setName(label.getImei());
		String version = String.valueOf(Integer.parseInt(label.getVersion().replaceAll("[^0-9]", "")));
		entity.setVersion(version);
		entity.setEpdsize(label.getScreenType());


		return doorplateMapper.insert(entity);

	}

	public CardBindAo bindLabelToCards(String labelIds) {
		List<String> ids = Arrays.asList(labelIds.split(","));
		int total, success;
		total = ids.size();
		success = (int) ids.stream().filter(o -> cardApplication.bindLabelToCard(Integer.valueOf(o)) > 0).count();
		return CardBindAo.builder().total(total).success(success).build();
	}

	public void deleteDoorTemplate(int id) {

		//如果门牌绑定了会议室，或者门牌有正在进行的任务。不能删。
		Integer count = conferenceRoomDoorplatesMapper.countByDoorplateId(id);
		if (count > 0) {
			throw new BusinessException(ResultCode.DOORPLATE_DELETE_ERROR_ALREADY_BIND_ROOM);
		}

		count = doorplateflushDoorplatesMapper.countFlushingByDoorplateId(id);
		if (count > 0) {
			throw new BusinessException(ResultCode.DOORPLATE_DELETE_ERROR_ALREADY_IN_TASK);
		}

		//调用所有门牌删除前回调
		doorplateHookManager.getHooks().forEach(hook -> hook.beforeDeleteDoorplateCallback(id));

		//删除门牌
		doorplateMapper.delete(id);

		//调用所有门牌删除后回调
		doorplateHookManager.getHooks().forEach(hook -> hook.afterDeleteDoorplateCallback(id));//调用所有门牌删除前回调
	}

}
