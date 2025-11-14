package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.CardConferenceCriteria;
import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.application.criteria.CardPageCriteria;
import com.boe.epd.scp.application.criteria.DeviceBindCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.card.converter.CardConverter;
import com.boe.epd.scp.domain.card.service.CardService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.*;
import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.bo.card.CardWithDualModeBO;
import com.boe.epd.scp.repository.bo.card.DualModeBO;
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

	private static final Long REPORT_GAP = 900L;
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

		PageInfo<CardWithDualModeBO> bos;
		if (criteria.getMac() != null && criteria.getMac().length() == 17 && roleId == SysRoleEnum.PLATFORM_ADMIN) {
			qo.setUserIds(Collections.emptyList());
			bos = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
					doSelectPageInfo(() -> cardMapper.listPlatformNew(qo));
		} else {
			bos = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
					doSelectPageInfo(() -> cardMapper.listNew(qo));
		}
		List<CardWithDualModeBO> cardWithDualModeBOList = bos.getList();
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
			//双模
			if ("CB".equals(cardWithDualModeBO.getFwType())) {
				if (cardWithDualModeBO.getBleReportTime() == null) {
					bleStatus = OFFLINE;
					long wifiSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
					wifiStatus = wifiSeconds > 300 ? OFFLINE : ONLINE;
					battery = cardWithDualModeBO.getWifiBattery();
					signal = cardWithDualModeBO.getWifiSignal();
					reportTime = cardWithDualModeBO.getWifiReportTime();
				} else if (cardWithDualModeBO.getWifiReportTime() == null) {
					wifiStatus = OFFLINE;
					long bleSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
					bleStatus = bleSeconds > 900 ? OFFLINE : ONLINE;
					battery = cardWithDualModeBO.getBleBattery();
					signal = cardWithDualModeBO.getBleSignal();
					reportTime = cardWithDualModeBO.getBleReportTime();
				} else {
					long wifiSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
					long bleSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
					if (wifiSeconds > bleSeconds) {
						wifiStatus = OFFLINE;
						long bleSecondsAll = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
						bleStatus = bleSecondsAll > 900 ? OFFLINE : ONLINE;
						battery = cardWithDualModeBO.getBleBattery();
						signal = cardWithDualModeBO.getBleSignal();
						reportTime = cardWithDualModeBO.getBleReportTime();
					} else {
						bleStatus = OFFLINE;
						long wifiSecondsAll = ChronoUnit.SECONDS.between(cardWithDualModeBO.getWifiReportTime(), now);
						wifiStatus = wifiSecondsAll > 300 ? OFFLINE : ONLINE;
						battery = cardWithDualModeBO.getWifiBattery();
						signal = cardWithDualModeBO.getWifiSignal();
						reportTime = cardWithDualModeBO.getWifiReportTime();
					}
				}
				cardWithDualModeDtoList.add(CardWithDualModeDto.builder()
						.id(cardWithDualModeBO.getId())
						.apMac(cardWithDualModeBO.getApMac())
						.fwType(cardWithDualModeBO.getFwType())
						.mac(cardWithDualModeBO.getMac())
						.screenType(cardWithDualModeBO.getScreenType())
						.version(cardWithDualModeBO.getVersion())
						.createBy(cardWithDualModeBO.getCreateBy())
						.wifiStatus(wifiStatus)
						.bleStatus(bleStatus)
						.signal(signal)
						.battery(battery)
						.name(cardWithDualModeBO.getName())
						.mac(cardWithDualModeBO.getMac())
						.reportTime(reportTime)
						.build());

			} else {
				long bleSeconds = ChronoUnit.SECONDS.between(cardWithDualModeBO.getBleReportTime(), now);
				bleStatus = bleSeconds > 900 ? OFFLINE : ONLINE;
				battery = cardWithDualModeBO.getBleBattery();
				signal = cardWithDualModeBO.getBleSignal();
				reportTime = cardWithDualModeBO.getBleReportTime();

				cardWithDualModeDtoList.add(CardWithDualModeDto.builder()
						.id(cardWithDualModeBO.getId())
						.apMac(cardWithDualModeBO.getApMac())
						.fwType(cardWithDualModeBO.getFwType())
						.bleStatus(cardWithDualModeBO.getStatus())
						.mac(cardWithDualModeBO.getMac())
						.screenType(cardWithDualModeBO.getScreenType())
						.version(cardWithDualModeBO.getVersion())
						.createBy(cardWithDualModeBO.getCreateBy())
						.wifiStatus(null)
						.bleStatus(bleStatus)
						.signal(signal)
						.battery(battery)
						.name(cardWithDualModeBO.getName())
						.mac(cardWithDualModeBO.getMac())
						.reportTime(reportTime)
						.build());
			}
		}

		List<CardWithDualModeDto> resList = new ArrayList<>();
		for (CardWithDualModeDto cardWithDualModeDto : cardWithDualModeDtoList) {
			if (ONLINE.equals(criteria.getStatus())) {
				if (ONLINE.equals(cardWithDualModeDto.getBleStatus()) || ONLINE.equals(cardWithDualModeDto.getWifiStatus())) {
					resList.add(cardWithDualModeDto);
				}
			} else if (OFFLINE.equals(criteria.getStatus())) {
				//双模
				if ("CB".equals(cardWithDualModeDto.getFwType())) {
					if (OFFLINE.equals(cardWithDualModeDto.getWifiStatus())
							&& OFFLINE.equals(cardWithDualModeDto.getBleStatus())) {
						resList.add(cardWithDualModeDto);
					}
				} else {
					if (OFFLINE.equals(cardWithDualModeDto.getBleStatus())) {
						resList.add(cardWithDualModeDto);
					}
				}
			} else {
				resList.add(cardWithDualModeDto);
			}
		}
		return PageResponseDto.<CardWithDualModeDto>builder()
				.total((long) resList.size()).list(resList).current(criteria.getPageNum()).build();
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
	public PageResponseDto<NewDeviceDto> pageNew(CardPageCriteria criteria) {
		List<String> apMacs = getAllowedApMacs();
		if (CollectionUtils.isEmpty(apMacs)) {
			return PageResponseDto.<NewDeviceDto>builder().total(0L).list(Collections.emptyList()).current(criteria.getPageNum()).build();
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
		PageInfo<LabelEntity> bleEntities = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
				doSelectPageInfo(() -> labelMapper.list(qo));
		PageInfo<DualModeBO> dualEntities = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
				doSelectPageInfo(() -> labelMapper.listDual(qo));

		List<NewDeviceDto> newDeviceDtos = new ArrayList<>();
		for (LabelEntity label : bleEntities.getList()) {
			newDeviceDtos.add(NewDeviceDto.builder()
							.id(label.getId())
							.rssi(label.getRssi())
							.apMac(label.getApMac())
							.screenType(label.getScreenType())
							.battery(label.getBattery())
							.reportTime(label.getReportTime())
							.mac(label.getImei())
							.status("online")
					.build());
		}

		for (DualModeBO dualModeBO : dualEntities.getList()) {
			newDeviceDtos.add(NewDeviceDto.builder()
							.id(dualModeBO.getId())
							.mac(dualModeBO.getMac())
							.rssi(dualModeBO.getRssi())
							.screenType(dualModeBO.getScreenType())
							.battery(dualModeBO.getBattery())
							.reportTime(dualModeBO.getReportTime())
							.status("online")
					.build());
		}
		LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
		Map<LabelEntity, DualModeBO> matchingPairs = findMatchingPairs(bleEntities, dualEntities);
		if (!matchingPairs.isEmpty()) {
			List<LabelEntity> bleList = new ArrayList<>();
			List<DualModeBO> dualList = new ArrayList<>();
			matchingPairs.entrySet().forEach(entry -> {
				bleList.add(entry.getKey());
				dualList.add(entry.getValue());
			});
			for (int i = 0; i < bleList.size(); i++) {
				LocalDateTime bleReportTime = bleList.get(i).getReportTime();
				LocalDateTime dualReportTime = dualList.get(i).getReportTime();
				long bleTime = ChronoUnit.SECONDS.between(bleReportTime, now);
				long dualTime = ChronoUnit.SECONDS.between(dualReportTime, now);
				if (bleTime < dualTime) {
					for (int j = 0; j < newDeviceDtos.size(); j++) {
						if (newDeviceDtos.get(j).getReportTime().equals(dualReportTime)) {
							newDeviceDtos.remove(j);
						}
					}
				} else {
					for (int j = 0; j < newDeviceDtos.size(); j++) {
						if (newDeviceDtos.get(j).getReportTime().equals(bleReportTime)) {
							newDeviceDtos.remove(j);
						}
					}
				}
			}

		}

//		//分别在线离线状态
//		for (LabelDto dto : pageInfo.getList()) {
//			//处理screenType字段
////            String[] screenInfo = dto.getScreenType().split("_");
////            if (screenInfo[1].equals(originalSize74)) {
////                dto.setScreenType(bleSize74);
////            }
////            if (screenInfo[1].equals(originalSize122)) {
////                dto.setScreenType(bleSize122);
////            }
////            if (screenInfo[1].equals(originalSize42)) {
////                dto.setScreenType(bleSize42);
////            }
//			dto.setStatus("online");
//			//上报时间相距现在时间差 大于15分钟则为离线 小于等于15分钟为在线
//           /*LocalDateTime reportTime = dto.getReportTime();
//            long duration = Duration.between(reportTime, LocalDateTime.now()).toSeconds();
//            if (duration > REPORT_GAP) {
//                dto.setStatus("offline");
//            }
//            if (duration <= REPORT_GAP) {
//                dto.setStatus("online");
//            }*/
//		}
		return PageResponseDto.<NewDeviceDto>builder()
				.total((long) newDeviceDtos.size()).list(newDeviceDtos).current(criteria.getPageNum()).build();
	}

//	public static Map<LabelEntity, DualModeBO> findMatchingPairs(
//			PageInfo<LabelEntity> bleEntities,
//			PageInfo<DualModeBO> dualEntities) {
//		// 安全检查：防止 null
//		if (bleEntities == null || bleEntities.getList() == null ||
//				dualEntities == null || dualEntities.getList() == null) {
//			return Collections.emptyMap();
//		}
//		List<LabelEntity> bleList = bleEntities.getList();
//		List<DualModeBO> dualList = dualEntities.getList();
//		// 构建 dualList 的 mac -> List<DualModeBO> 映射（支持一个 mac 对应多个设备）
//		Map<String, List<DualModeBO>> dualByMac = dualList.stream()
//				.filter(Objects::nonNull)
//				.filter(db -> db.getMac() != null)
//				.collect(Collectors.groupingBy(DualModeBO::getMac));
//		// 构建匹配结果：每个 LabelEntity 与所有 mac 相同的 DualModeBO 配对
//		Map<LabelEntity, DualModeBO> result = new HashMap<>();
//		for (LabelEntity ble : bleList) {
//			if (ble == null || ble.getImei() == null) continue;
//			String mac = ble.getImei();
//			List<DualModeBO> matches = dualByMac.get(mac);
//			if (matches != null && !matches.isEmpty()) {
//				// 一个 ble 可能匹配多个 dual（一对多）
//				for (DualModeBO dual : matches) {
//					result.put(ble, dual);
//				}
//			}
//		}
//		return result;
//	}



	public static Map<LabelEntity, DualModeBO> findMatchingPairs(
			PageInfo<LabelEntity> bleEntities,
			PageInfo<DualModeBO> dualEntities) {

		// 安全检查：防止 null
		if (bleEntities == null || bleEntities.getList() == null ||
				dualEntities == null || dualEntities.getList() == null) {
			return Collections.emptyMap();
		}

		List<LabelEntity> bleList = bleEntities.getList();
		List<DualModeBO> dualList = dualEntities.getList();

		// 构建 dualList 的 mac -> List<DualModeBO> 映射（支持一个 mac 对应多个设备）
		Map<String, List<DualModeBO>> dualByMac = dualList.stream()
				.filter(Objects::nonNull)
				.filter(db -> db.getMac() != null)
				.collect(Collectors.groupingBy(DualModeBO::getMac));

		// ✅ 关键修改：使用 LinkedHashMap 保持插入顺序
		Map<LabelEntity, DualModeBO> result = new LinkedHashMap<>(); // ← 改这里！

		for (LabelEntity ble : bleList) {
			if (ble == null || ble.getImei() == null) continue;
			String mac = ble.getImei();
			List<DualModeBO> matches = dualByMac.get(mac);
			if (matches != null && !matches.isEmpty()) {
				// 一个 ble 可能匹配多个 dual（一对多）
				for (DualModeBO dual : matches) {
					result.put(ble, dual); // 按遍历顺序插入，顺序可预测
				}
			}
		}

		return result; // 现在返回的是 LinkedHashMap，顺序稳定！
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
	public int bindLabelToCard(DeviceBindCriteria criteria) {
		String type = criteria.getType();
		if ("BLE".equals(type)) {
			Integer labelId = criteria.getId();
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
		} else  {
			Integer labelId = criteria.getId();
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
	}

//	public CardBindAo bindLabelToCards(String labelIds) {
//		List<String> ids = Arrays.asList(labelIds.split(","));
//		int total, success;
//		total = ids.size();
//		success = (int) ids.stream().filter(o -> cardApplication.bindLabelToCard(Integer.valueOf(o)) > 0).count();
//		return CardBindAo.builder().total(total).success(success).build();
//	}

}
