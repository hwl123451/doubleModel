package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.TemplateCriteria;
import com.boe.epd.scp.application.criteria.TemplateListCriteria;
import com.boe.epd.scp.application.criteria.TemplatePageCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.template.service.TemplateService;
import com.boe.epd.scp.domain.template.service.TemplateTypeService;
import com.boe.epd.scp.domain.wifi.device.service.DoorplateService;
import com.boe.epd.scp.image.engine.block.Block;
import com.boe.epd.scp.image.engine.block.BlockParser;
import com.boe.epd.scp.image.engine.block.BlockType;
import com.boe.epd.scp.image.engine.block.BufferedImageBlock;
import com.boe.epd.scp.infrastructure.authorization.AuthorizationCheck;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.entity.ConferenceBookingEntity;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.PictureLibraryQo;
import com.boe.epd.scp.repository.qo.TemplateQo;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @author JessieLzx
 * @since 2022/1/19
 */
@Service
@Slf4j
public class TemplateApplication {

    private static final String SCREEN_PREFIX = "BLE_";
    private final static int MAX_CNT = 50;
    @Autowired
    private TemplateService templateService;
    @Autowired
    private FileService fileService;
    @Autowired
    private DoorplateService doorplateService;
    @Autowired
    private AuthorizationDomainService authorizationDomainService;
    @Autowired
    private TemplateMapper templateMapper;
    @Autowired
    private ConferenceBookingMapper conferenceBookingMapper;
    @Autowired
    private AuthorizationMapper authorizationMapper;
    @Autowired
    private BlockParser blockParser;
    @Autowired
    private PictureLibraryMapper pictureLibraryMapper;
    @Autowired
    private TemplateTypeService templateTypeService;

    public List<TemplateTypeDto> getTemplateType() {
        return templateTypeService.list();
    }

    private String getColorValue(String colorName) {
        if (colorName == null) {
            return null;
        }
        return templateTypeService.list().stream()
                .filter(type -> type.getColorName().equals(colorName))
                .map(TemplateTypeDto::getColorValue)
                .findFirst()
                .orElse(null);
    }

    @Transactional(rollbackFor = Exception.class)
    public String add(TemplateCriteria criteria) {
        //处理screenType字段
        if (!criteria.getScreenType().startsWith(SCREEN_PREFIX)) {
            criteria.setScreenType(SCREEN_PREFIX + criteria.getScreenType());
        }
        String id = templateService.add(criteria);
        String colorValue = getColorValue(criteria.getColorName());
        log.error(criteria.getPath());
        fileService.copyBgToTemplate(criteria.getPath(), criteria.getUserId(), criteria.getIsShared() == 1,
                criteria.getWidth(), criteria.getHeight(), id, colorValue);
        return id;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(TemplateCriteria criteria) {
        String templateId = criteria.getId();
        if (criteria.getIsUpdated()) {
            TemplateDetailDto detail = templateService.detail(templateId);
            String colorName = detail.getColorName();
            String colorValue = getColorValue(colorName);
            PictureLibraryQo qo = PictureLibraryQo.builder().path(criteria.getPath()).build();
            if (pictureLibraryMapper.isExist(qo) != null) {
                criteria.setPath(fileService.copyBgToTemplate(criteria.getPath(), criteria.getUserId(), criteria.getIsShared() == 1,
                        criteria.getWidth(), criteria.getHeight(), templateId, colorValue));
            }
        }
        templateService.update(criteria);
        //cxh 更新模板后，要同步更新wifi刷新的模板预览图
        String blocks = criteria.getBlocks();
        doorplateService.updatePreviewPath(templateId, blocks);
    }

    @Transactional(rollbackFor = Exception.class)
    public int remove(String id) throws Exception {
        //如果模板已经被会议预约使用 不可删除
        int validConferenceCount = conferenceBookingMapper.countValidConferenceByTemplateId(id);
        if (validConferenceCount > 0) {
            throw new BusinessException(ResultCode.TEMPLATE_DELETE_FAIL);
        }
        //删除相关背景图
        TemplateEntity entity = templateMapper.selectById(id);
        if (entity.getPath() != null) {
            fileService.deleteFilePathBg(entity.getPath());
        }
        //删除相关LOGO and preview
        if (entity.getBlocks() != null) {
            List<Block> blocks = blockParser.parseFromBlockJson(entity.getBlocks());
            for (Block block : blocks) {
                if (block.getType().equals(BlockType.LOGO)
                        || block.getType().equals(BlockType.PREVIEW)) {
                    String path = ((BufferedImageBlock) block).getPath();
                    fileService.deleteFilePathLogo(path);
                }
            }
        }
        return templateService.remove(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public TemplateDetailDto detail(String id) {
        return templateService.detail(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<TemplateDto> page(TemplatePageCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(criteria.getUserIds())) {
            List<String> finalUserIds = new ArrayList<>();
            for (String userId : criteria.getUserIds()) {
                if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(userIds)) {
                    if (userIds.contains(userId)) {
                        finalUserIds.add(userId);
                    } else {
                        finalUserIds.addAll(userIds);
                    }
                } else {
                    finalUserIds.add(userId);
                }
            }
            userIds = finalUserIds;
        }
        criteria.setUserIds(userIds);
        TemplateQo qo = TemplateQo.builder()
                .userIds(userIds)
                .screenType(criteria.getScreenType())
                .name(criteria.getName())
                .build();
        PageInfo<TemplateDto> pageInfo = templateService.page(qo, criteria.getPageNum(), criteria.getPageSize());
        return PageResponseDto.<TemplateDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<TemplateDto> list(TemplateListCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        criteria.setUserIds(userIds);
        TemplateQo qo = TemplateQo.builder()
                .userIds(userIds)
                .name(criteria.getName())
                .build();
        return templateService.list(qo);
    }

    @Transactional(rollbackFor = Exception.class)
    public String upload(MultipartFile file) {
        return fileService.uploadBg(file);
    }

    @Transactional(rollbackFor = Exception.class)
    public String uploadLogo(MultipartFile file) {
        return fileService.uploadLogo(file);
    }

    private List<String> getAllowedUserIds() {
        List<String> userIds = Lists.newArrayList();
        Integer currentUserRoleId = RequestHeaderContextHolder.getRoleId();
        //如果登录用户是普通管理员
        if (currentUserRoleId == 3) {
            //找出此普通管理员和其所有普通用户的id
            userIds = authorizationMapper.selectByParentUserId(RequestHeaderContextHolder.getUserId());
        }
        userIds.add(RequestHeaderContextHolder.getUserId());
        return userIds;
    }

    public boolean isExceed() {
        String userId = RequestHeaderContextHolder.getUserId();
        return templateMapper.count(userId) >= MAX_CNT;
    }

    public boolean share(String id) {
        return templateMapper.share(id) > 0;
    }

    public boolean unshare(String id) {
        return templateMapper.unshare(id) > 0;
    }
}
