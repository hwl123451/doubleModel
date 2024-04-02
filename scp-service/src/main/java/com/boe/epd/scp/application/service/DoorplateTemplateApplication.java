package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.DoorplateTemplateCriteria;
import com.boe.epd.scp.application.criteria.DoorplateTemplateListCriteria;
import com.boe.epd.scp.application.criteria.DoorplateTemplatePageCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.doorplatetemplate.service.DoorplateTemplateService;
import com.boe.epd.scp.domain.template.service.TemplateTypeService;
import com.boe.epd.scp.image.engine.block.Block;
import com.boe.epd.scp.image.engine.block.BlockParser;
import com.boe.epd.scp.image.engine.block.BlockType;
import com.boe.epd.scp.image.engine.block.BufferedImageBlock;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.entity.ConferenceRoomTemplateEntity;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.boe.epd.scp.repository.mapper.AuthorizationMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomTemplateMapper;
import com.boe.epd.scp.repository.mapper.DoorplateTemplateMapper;
import com.boe.epd.scp.repository.mapper.PictureLibraryMapper;
import com.boe.epd.scp.repository.qo.DoorplateTemplateQo;
import com.boe.epd.scp.repository.qo.PictureLibraryQo;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DoorplateTemplateApplication {

    @Autowired
    private DoorplateTemplateService doorplateTemplateService;

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    @Autowired
    private FileService fileService;

    @Autowired
    private ConferenceRoomTemplateMapper conferenceRoomTemplateMapper;

    @Autowired
    private AuthorizationMapper authorizationMapper;
    @Autowired
    private DoorplateTemplateMapper doorplateTemplateMapper;

    @Autowired
    private BlockParser blockParser;
    @Autowired
    private PictureLibraryMapper pictureLibraryMapper;
    @Autowired
    private TemplateTypeService templateTypeService;

    private static final int MAX_CNT = 50;
    private static final String DOORPLATE_COLOR_NAME = "BWR";

    @Transactional(rollbackFor = Exception.class)
    public int add(DoorplateTemplateCriteria criteria) {
        int id = doorplateTemplateService.add(criteria);
        doorplateTemplateMapper.updatePathById(id, id + "-" + criteria.getPath());
        String colorValue = getColorValue();
        fileService.copyBgToTemplate(criteria.getPath(), criteria.getUserId(), criteria.getIsShared() == 1,
                criteria.getWidth(), criteria.getHeight(), String.valueOf(id), colorValue);
        return id;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(DoorplateTemplateCriteria criteria) {
        if (Boolean.TRUE.equals(criteria.getIsUpdated())) {
            PictureLibraryQo qo = PictureLibraryQo.builder().path(criteria.getPath()).build();
            if (pictureLibraryMapper.isExist(qo) != null) {
                String colorValue = getColorValue();
                criteria.setPath(fileService.copyBgToTemplate(criteria.getPath(), criteria.getUserId(), criteria.getIsShared() == 1,
                        criteria.getWidth(), criteria.getHeight(), String.valueOf(criteria.getId()), colorValue));
            }
        }
        doorplateTemplateService.update(criteria);
    }

    @Transactional(rollbackFor = Exception.class)
    public int remove(Integer id) throws Exception {
        //如果门牌模板被绑定过 则不能删除
        List<ConferenceRoomTemplateEntity> list = conferenceRoomTemplateMapper.selectByDoorplateTemplateId(id);
        if (!CollectionUtils.isEmpty(list)) {
            throw new BusinessException(ResultCode.DOORPLATE_TEMPLATE_DELETE_FAIL);
        }
        DoorplateTemplateEntity entity = doorplateTemplateMapper.selectById(id);
        if (entity.getPath() != null) {
            fileService.deleteFilePathBg(entity.getPath());
        }
        if (entity.getBlocks() != null) {
            List<Block> blocks = blockParser.parseFromBlockJson(entity.getBlocks());
            for (Block block : blocks) {
                if (block.getType().equals(BlockType.LOGO)) {
                    String path = ((BufferedImageBlock) block).getPath();
                    fileService.deleteFilePathLogo(path);
                }
            }
        }
        return doorplateTemplateService.remove(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public DoorplateTemplateDetailDto detail(Integer id) {
        return doorplateTemplateService.detail(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<DoorplateTemplateDto> page(DoorplateTemplatePageCriteria criteria) {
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
        DoorplateTemplateQo qo = DoorplateTemplateQo.builder()
                .userIds(userIds)
                .screenType(criteria.getScreenType())
                .name(criteria.getName())
                .build();
        PageInfo<DoorplateTemplateDto> pageInfo = doorplateTemplateService.page(qo, criteria.getPageNum(), criteria.getPageSize());
        return PageResponseDto.<DoorplateTemplateDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }

    @Transactional(rollbackFor = Exception.class)
    public PageResponseDto<DoorplateTemplateDto> pageBind(DoorplateTemplatePageCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        criteria.setUserIds(userIds);
        DoorplateTemplateQo qo = DoorplateTemplateQo.builder()
                .userIds(userIds)
                .screenType(criteria.getScreenType())
                .name(criteria.getName())
                .build();
        PageInfo<DoorplateTemplateDto> pageInfo = doorplateTemplateService.pageBind(qo, criteria.getPageNum(), criteria.getPageSize());
        return PageResponseDto.<DoorplateTemplateDto>builder()
                .total(pageInfo.getTotal()).list(pageInfo.getList()).current(criteria.getPageNum()).build();
    }

    @Transactional(rollbackFor = Exception.class)
    public List<DoorplateTemplateDto> list(DoorplateTemplateListCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        criteria.setUserIds(userIds);
        DoorplateTemplateQo qo = DoorplateTemplateQo.builder()
                .userIds(userIds)
                .name(criteria.getName())
                .screenType(criteria.getScreenType())
                .build();
        return doorplateTemplateService.listAll(qo);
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

    private String getColorValue() {
        return templateTypeService.list().stream()
                .filter(type -> type.getColorName().equals(DoorplateTemplateApplication.DOORPLATE_COLOR_NAME))
                .map(TemplateTypeDto::getColorValue)
                .findFirst()
                .orElse(null);
    }

    public boolean isExceed() {
        String userId = RequestHeaderContextHolder.getUserId();
        return doorplateTemplateMapper.count(userId) >= MAX_CNT;
    }

    public boolean share(String id) {
        return doorplateTemplateMapper.share(id) > 0;
    }

    public boolean unshare(String id) {
        return doorplateTemplateMapper.unshare(id) > 0;
    }

}
