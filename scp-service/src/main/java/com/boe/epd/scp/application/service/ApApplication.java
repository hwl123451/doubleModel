package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.ApAssembler;
import com.boe.epd.scp.application.criteria.ApCriteria;
import com.boe.epd.scp.application.criteria.ApPageCriteria;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.ApDto;
import com.boe.epd.scp.repository.bo.ap.ApBo;
import com.boe.epd.scp.repository.entity.ApEntity;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.ApMapper;
import com.boe.epd.scp.repository.qo.ApQo;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author panhong
 * @date 2022/1/19 15:38
 */
@Service
@Slf4j
public class ApApplication {

    @Autowired
    private ApMapper apMapper;

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    @Resource
    private ApBroker apBroker;

    @Transactional(rollbackFor = Exception.class)
    public Integer add(ApCriteria criteria) {
        ApEntity entity = apMapper.selectByImei(criteria.getMac());
        if (entity != null) {
            throw new BusinessException(ResultCode.AP_MAC_ALREADY_EXISTS);
        }
        entity = ApAssembler.INSTANCE.convert2Entity(criteria);
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        entity.setCreateTime(LocalDateTime.now());
        int res = apMapper.insertOrUpdate(entity);
        if (res > 0) {
            apBroker.addSharedReportListener(entity.getImei(), true);
        }
        return res;
    }

    public Integer remove(List<String> ids) {
        // 获取待删的ap设备
        var apQo = ApQo.builder()
                .ids(ids)
                .build();
        List<ApBo> aps = apMapper.list(apQo);
        // 删除操作
        int res = apMapper.deleteById(ids);
        if (res > 0) {
            aps.forEach(a ->
                    apBroker.removeSharedReportListener(a.getImei())
            );
        }
        return res;
    }

    public Integer edit(String id, String tips) {
        return apMapper.updateById(id, tips);
    }

    @SuppressWarnings("ResultOfMethodCallIgnored")
    public PageResponseDto<ApDto> page(ApPageCriteria criteria) {
        Integer roleId=RequestHeaderContextHolder.getRoleId();
        List<String> userIds = authorizationDomainService.getAuthorization();
        //没有权限
        if (userIds != null && userIds.size() == 0) {
            return PageResponseDto.<ApDto>builder()
                    .total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
        }
        //user name filter
        if (StringUtils.isNotEmpty(criteria.getUserName())) {
            userIds = authorizationDomainService.getAuthUserIdsByUsername(criteria.getUserName());
            if (CollectionUtils.isEmpty(userIds)) {
                return PageResponseDto.<ApDto>builder()
                        .total(0L).list(com.google.common.collect.Lists.newArrayListWithCapacity(0)).current(0).build();
            }
        }
        ApQo qo = ApQo.builder()
                .imei(criteria.getMac())
                .status(criteria.getStatus())
                .tips(criteria.getTips())
                .userIds(userIds)
                .build();
        PageInfo<ApBo> pageInfo;
        if(criteria.getMac()!=null&&criteria.getMac().length()==17&&roleId==SysRoleEnum.PLATFORM_ADMIN){
            qo.setUserIds(Collections.emptyList());
            pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                    doSelectPageInfo(() -> apMapper.listPlatform(qo));
        }else {
            pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                    doSelectPageInfo(() -> apMapper.list(qo));
        }
        // 状态判断：10分钟内为在线，反之为离线
        List<ApBo> entities = pageInfo.getList();
        List<ApDto> dtos = new ArrayList<>();
        if (!CollectionUtils.isEmpty(entities)) {
            dtos = ApAssembler.INSTANCE.convert2Dtos(entities);
            dtos.stream().peek(a -> {
                Integer status = criteria.getStatus();
                if (status == null) {
                    LocalDateTime reportTime = a.getReportTime();
                    if (reportTime == null) {
                        status = 0;
                    } else {
                        LocalDateTime time = LocalDateTime.now().minusMinutes(10);
                        status = reportTime.compareTo(time) < 0 ? 0 : 1;
                    }
                }
                a.setStatus(status);
            }).collect(Collectors.toList());
        }

        return PageResponseDto.<ApDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    public ApDto get(String id) {
        ApEntity entity = apMapper.select(id);
        return ApAssembler.INSTANCE.convert2Dto(entity);
    }

}
