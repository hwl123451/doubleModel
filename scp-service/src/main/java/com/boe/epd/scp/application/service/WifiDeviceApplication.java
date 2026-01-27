package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.WifiDeviceAssembler;
import com.boe.epd.scp.application.criteria.WifiDeviceCriteria;
import com.boe.epd.scp.application.criteria.WifiDeviceListCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.wifi.device.hooks.DoorplateHookManager;
import com.boe.epd.scp.domain.wifi.device.service.DoorplateService;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.MacUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceDto;
import com.boe.epd.scp.repository.bo.conference.DoorplateBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.WifiDeviceListQo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Service
@Slf4j
public class WifiDeviceApplication {

	private static final long CG_TIMEOUT_SECONDS = 210L;
	private static final long OTHER_TIMEOUT_SECONDS = 600L;

	@Autowired
	private DoorplateService doorplateService;

	@Autowired
	private AuthorizationDomainService authorizationDomainService;

	@Autowired
	private DoorplateHookManager doorplateHookManager;

	@Autowired
	private DoorplateMapper doorplateMapper;

	@Autowired
	private ConferenceRoomDoorplatesMapper conferenceRoomDoorplatesMapper;

	@Autowired
	private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

	@Autowired
	private TemplateTypeMapper templateTypeMapper;

	@Autowired
	private CardMapper cardMapper;

	@Autowired
	private MeetingMapper meetingMapper;


	@Transactional(rollbackFor = Exception.class)
	public int add(WifiDeviceCriteria criteria) {

		//校验mac
		String mac = criteria.getMac();
		if (!MacUtils.isMac(mac)) {
			throw new BusinessException(ResultCode.DOORPLATE_MAC_ILLEGAL);
		}

		criteria.setMac(MacUtils.format(mac, false, " "));

		//存储数据
		int id = doorplateService.add(criteria);
		return id;
	}

	@Transactional(rollbackFor = Exception.class)
	public void update(WifiDeviceCriteria criteria) {
		doorplateService.update(criteria);
	}

	@Transactional(rollbackFor = Exception.class)
	public void delete(int id) {
		DoorplateEntity entity = doorplateMapper.selectById(id);
		String mac = entity.getMac();
		String cardId = cardMapper.selectIdByMac(mac);
		if (cardId != null) {
			removeCard(cardId);
		}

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


	public PageResponseDto<WifiDeviceDto> page(WifiDeviceListCriteria criteria) {
		Integer roleId = RequestHeaderContextHolder.getRoleId();
		List<String> userIds = authorizationDomainService.getAuthorization();
		Integer deviceStatusCriteria = criteria.getDevStatus();
		if (userIds != null && userIds.size() == 0) {
			//没有权限
			return PageResponseDto.<WifiDeviceDto>builder()
					.total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
		}
		//user name filter
		if (StringUtils.isNotEmpty(criteria.getUserName())) {
			userIds = authorizationDomainService.getAuthUserIdsByUsername(criteria.getUserName());
			if (CollectionUtils.isEmpty(userIds)) {
				return PageResponseDto.<WifiDeviceDto>builder()
						.total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
			}
		}
		WifiDeviceListQo qo = new WifiDeviceListQo();
		BeanUtils.copyProperties(criteria, qo);
		qo.setUserIds(userIds);
		List<String> epdSizeList = qo.getEpdsize();
		System.out.println(epdSizeList);
		if (epdSizeList != null && !epdSizeList.isEmpty()) {
			for (int i = 0; i < epdSizeList.size(); i++) {
				switch (epdSizeList.get(i)) {
					case "WIFI_97":
						epdSizeList.set(i, "0");
						break;
					case "WIFI_122":
						epdSizeList.set(i, "1");
						break;
					case "WIFI_74":
						epdSizeList.set(i, "2");
						break;
				}
			}
		}
		List<DoorplateBo> entities;
		if (criteria.getMac() != null && criteria.getMac().length() == 17 && roleId == SysRoleEnum.PLATFORM_ADMIN) {
			qo.setUserIds(Collections.emptyList());
			entities = doorplateMapper.selectListPlatform(qo);
		} else {
			entities = doorplateMapper.selectListNew(qo);
		}


		List<WifiDeviceDto> dtos = new ArrayList<>();
		if (CollectionUtils.isNotEmpty(entities)) {
			dtos = WifiDeviceAssembler.INSTANCE.convertBo2Dtos(entities);
		}
		for (int i = 0; i < entities.size(); i++) {
			DoorplateBo doorplateBo = entities.get(i);
			if (doorplateBo.getEpdsize() != null) {
				if ("0".equals(doorplateBo.getEpdsize())) {
					dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("0")));
					dtos.get(i).setScreenResolutions(WifiDeviceEpdSizeEnum.getScreenResolutionsByCode(Integer.valueOf("0")));
				} else if ("1".equals(doorplateBo.getEpdsize())) {
					dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("1")));
					dtos.get(i).setScreenResolutions(WifiDeviceEpdSizeEnum.getScreenResolutionsByCode(Integer.valueOf("1")));
				} else if ("2".equals(doorplateBo.getEpdsize())) {
					dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("2")));
					dtos.get(i).setScreenResolutions(WifiDeviceEpdSizeEnum.getScreenResolutionsByCode(Integer.valueOf("2")));
				} else {
					System.out.println(doorplateBo.getEpdsize());
					TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(doorplateBo.getEpdsize());
					dtos.get(i).setEpdSizeName(templateTypeBo.getSizeName());
					dtos.get(i).setEpdSize(doorplateBo.getEpdsize());
					dtos.get(i).setScreenResolutions(templateTypeBo.getWidth() + "x" + templateTypeBo.getHeight());
				}
			}
		}

		// 主逻辑
		for (WifiDeviceDto wifiDeviceDto : dtos) {
			LocalDateTime reportTime = wifiDeviceDto.getReportTime();
			String epdSize = wifiDeviceDto.getEpdSize();
			String fwType = extractFwType(epdSize);
			boolean isOnline = isDeviceOnline(fwType, reportTime, wifiDeviceDto.getOffline());
			wifiDeviceDto.setDevStatus(isOnline ? "1" : "0");
		}
		// 过滤
		List<WifiDeviceDto> resDtos;
		if (deviceStatusCriteria == null) {
			resDtos = new ArrayList<>(dtos);
		} else if (deviceStatusCriteria == 0 || deviceStatusCriteria == 1) {
			String targetStatus = String.valueOf(deviceStatusCriteria);
			resDtos = dtos.stream()
					.filter(dto -> targetStatus.equals(dto.getDevStatus()))
					.collect(Collectors.toList());
		} else {
			throw new IllegalArgumentException("deviceStatusCriteria must be 0, 1, or null");
		}

		int total = resDtos.size();
		int pageNum = criteria.getPageNum(); // 1-based
		int pageSize = criteria.getPageSize();
		if (total == 0) {
			return PageResponseDto.<WifiDeviceDto>builder()
					.total(0L)
					.list(Collections.emptyList())
					.current(pageNum)
					.build();
		}
		// 计算起止索引（0-based）
		int fromIndex = (pageNum - 1) * pageSize;
		int toIndex = Math.min(fromIndex + pageSize, total);
		List<WifiDeviceDto> pageList = resDtos.subList(fromIndex, toIndex);
		return PageResponseDto.<WifiDeviceDto>builder()
				.total((long) total).list(pageList).current(pageNum).build();

	}


	private boolean isDeviceOnline(String fwType, LocalDateTime reportTime, Integer offline) {
		LocalDateTime now = LocalDateTime.now();
		if ("CN".equals(fwType) || "CT".equals(fwType)) {
			// CG 设备：若明确 offline=1，则离线
			if (offline != null && offline == 1) {
				return false;
			}
			// 否则根据上报时间判断
			return reportTime != null && !reportTime.isBefore(now.minusSeconds(CG_TIMEOUT_SECONDS));
		} else if (fwType == null) {
			return false;
		} else {
			// 其他设备：仅根据上报时间
			return reportTime != null && !reportTime.isBefore(now.minusSeconds(OTHER_TIMEOUT_SECONDS));
		}
	}


	// 工具方法：安全提取 fwType
	private static String extractFwType(String epdSize) {
		if (epdSize == null) return null;
		String[] parts = epdSize.split("_", 2);
		return parts.length > 0 ? parts[0] : null;
	}


	public Integer removeCard(String id) {
		ResultCode result = ResultCode.OK;
		cardMapper.updateCardExtra(id);
		meetingMapper.deleteMeetingCardsByCardId(id);
		cardMapper.deleteById(id);
		cardMapper.deleteCardLocationByCardId(id);
		String mac = cardMapper.selectMacById(id);
		doorplateMapper.deleteByMac(mac);
		return result.getCode();
	}

}
