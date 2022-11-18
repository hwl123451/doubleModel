package com.boe.epd.scp.domain.doorplatetemplate.service;

import com.boe.epd.scp.application.criteria.DoorplateTemplateCriteria;
import com.boe.epd.scp.domain.doorplatetemplate.converter.DoorplateTemplateConverter;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateBo;
import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateDetailBo;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.boe.epd.scp.repository.mapper.DoorplateTemplateMapper;
import com.boe.epd.scp.repository.qo.DoorplateTemplateQo;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/18
 */
@Service
@Slf4j
public class DoorplateTemplateService {

    @Autowired
    private DoorplateTemplateMapper doorplateTemplateMapper;
    @Autowired
    private UploadConfig uploadConfig;
    @Autowired
    private FileService fileService;

    public int add(DoorplateTemplateCriteria criteria) {
        DoorplateTemplateEntity entity = DoorplateTemplateConverter.INSTANCE.criteriaConvertToEntity(criteria);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        doorplateTemplateMapper.insert(entity);
        return entity.getId();
    }

    public void update(DoorplateTemplateCriteria criteria) {
        DoorplateTemplateEntity entity = DoorplateTemplateConverter.INSTANCE.criteriaConvertToEntity(criteria);
        doorplateTemplateMapper.update(entity);
    }

    public int remove(Integer id) {
        return doorplateTemplateMapper.deleteById(id);
    }

    public DoorplateTemplateDetailDto detail(Integer id) {
        DoorplateTemplateDetailBo bo = doorplateTemplateMapper.selectDetailById(id);
        return DoorplateTemplateConverter.INSTANCE.convertToDetailDto(bo);
    }

    public PageInfo<DoorplateTemplateDto> page(DoorplateTemplateQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<DoorplateTemplateBo> bos = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> doorplateTemplateMapper.list(qo));
        return DoorplateTemplateConverter.INSTANCE.convertToPageDto(bos);
    }

    public PageInfo<DoorplateTemplateDto> pageBind(DoorplateTemplateQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<DoorplateTemplateBo> bos = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> doorplateTemplateMapper.listBind(qo));
        return DoorplateTemplateConverter.INSTANCE.convertToPageDto(bos);
    }

    public List<DoorplateTemplateDto> list(Integer roomId) {
        List<DoorplateTemplateEntity> entities = doorplateTemplateMapper.listByRoomId(roomId);
        return DoorplateTemplateConverter.INSTANCE.convertToListDto(entities);
    }

    public List<DoorplateTemplateDto> listAll(DoorplateTemplateQo qo) {
        List<DoorplateTemplateBo> list = doorplateTemplateMapper.list(qo);
        return DoorplateTemplateConverter.INSTANCE.convertBoToListDto(list);
    }

    public boolean commonTemplatesExist(String userId) {
        return doorplateTemplateMapper.countCommonByUserId(userId) > 0;
    }

    public void copyCommonTemplates(String userId) throws Exception {
        List<DoorplateTemplateEntity> commonTemplates = doorplateTemplateMapper.selectCommonsByAdminId();
        if (CollectionUtils.isNotEmpty(commonTemplates)) {
            doCopyCommonTemplates(userId, commonTemplates.get(0).getUserId(), commonTemplates);
            doorplateTemplateMapper.insertBatch(commonTemplates);
        }
    }

    private void doCopyCommonTemplates(String userId, String adminId, List<DoorplateTemplateEntity> commonTemplates) throws Exception {
        String adminTemplatePath = MessageFormat.format(uploadConfig.getTemplateBgPath(), adminId) + File.separator;
        String adminBeanPath = adminTemplatePath + "beans/";
        String userTemplatePath = MessageFormat.format(uploadConfig.getTemplateBgPath(), userId) + File.separator;
        String userBeanPath = userTemplatePath + "beans/";
        for (DoorplateTemplateEntity commonTemplate : commonTemplates) {
            commonTemplate.setCreateTime(LocalDateTime.now());
            commonTemplate.setUserId(userId);
            String finalBlocks = TemplateUtils.common2UserBlock(commonTemplate.getBlocks(), adminBeanPath, userBeanPath);
            commonTemplate.setBlocks(finalBlocks);
            String adminTemplateBg = adminTemplatePath + commonTemplate.getPath();
            String newBgPath = fileService.renameUploadFileName(commonTemplate.getPath());
            commonTemplate.setPath(newBgPath);
            String userTemplateBg = userTemplatePath + newBgPath;
            FileUtils.copyFile(new File(adminTemplateBg), new File(userTemplateBg));
        }
    }

}
