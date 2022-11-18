package com.boe.epd.scp.domain.template.service;

import com.boe.epd.scp.application.criteria.TemplateCriteria;
import com.boe.epd.scp.domain.template.converter.TemplateConverter;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.infrastructure.util.Sequence;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.repository.bo.template.TemplateBo;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.mapper.TemplateMapper;
import com.boe.epd.scp.repository.qo.TemplateQo;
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
import java.util.ArrayList;
import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/19
 */
@Service
@Slf4j
public class TemplateService {

    @Autowired
    private Sequence sequence;

    @Autowired
    private TemplateMapper templateMapper;
    @Autowired
    private UploadConfig uploadConfig;
    @Autowired
    private FileService fileService;

    public String add(TemplateCriteria criteria) {
        TemplateEntity entity = TemplateConverter.INSTANCE.criteriaConvertToEntity(criteria);
        entity.setId("h" + sequence.nextId());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        entity.setPath(entity.getId() + "-" + entity.getPath());
        templateMapper.insert(entity);
        return entity.getId();
    }

    public void update(TemplateCriteria criteria) {
        TemplateEntity entity = TemplateConverter.INSTANCE.criteriaConvertToEntity(criteria);
        templateMapper.update(entity);
    }

    public int remove(String id) {
        return templateMapper.deleteById(id);
    }

    public TemplateDetailDto detail(String id) {
        TemplateBo bo = templateMapper.selectDetailById(id);
        if (bo != null) {
            String screenType = bo.getScreenType().split("_")[1];
            bo.setScreenType(screenType);
        }
        return TemplateConverter.INSTANCE.convertToDetailDto(bo);
    }


    public PageInfo<TemplateDto> page(TemplateQo qo, Integer pageNum, Integer pageSize) {
        PageInfo<TemplateBo> bos = PageMethod.startPage(pageNum, pageSize, true).
                doSelectPageInfo(() -> templateMapper.list(qo));
        return TemplateConverter.INSTANCE.convertToPageDto(bos);
    }

    public List<TemplateDto> list(TemplateQo qo) {
        List<TemplateBo> bos = templateMapper.list(qo);
        return TemplateConverter.INSTANCE.convertToListDto(bos);
    }

    public void copyCommonTemplates(List<String> userIds) throws Exception {
        List<TemplateEntity> commonTemplates = templateMapper.selectCommonsByAdminId();
        if (CollectionUtils.isNotEmpty(commonTemplates)) {
            for (String userId : userIds) {
                doCopyCommonTemplates(userId, commonTemplates.get(0).getUserId(), commonTemplates);
                templateMapper.insertBatch(commonTemplates);
            }
        }
    }

    public boolean commonTemplatesExist(String userId) {
        return templateMapper.countCommonByUserId(userId) > 0;
    }

    public void copyCommonTemplates(String userId) throws Exception {
        List<String> userIds = new ArrayList<>(1);
        userIds.add(userId);
        copyCommonTemplates(userIds);
    }

    private void doCopyCommonTemplates(String userId, String adminId, List<TemplateEntity> commonTemplates) throws Exception {
        String adminTemplatePath = MessageFormat.format(uploadConfig.getTemplateBgPath(), adminId) + File.separator;
        String adminBeanPath = adminTemplatePath + "beans/";
        String userTemplatePath = MessageFormat.format(uploadConfig.getTemplateBgPath(), userId) + File.separator;
        String userBeanPath = userTemplatePath + "beans/";
        for (TemplateEntity commonTemplate : commonTemplates) {
            commonTemplate.setCreateTime(LocalDateTime.now());
            commonTemplate.setId("h" + sequence.nextId());
            commonTemplate.setUserId(userId);
            String finalBlocks = TemplateUtils.common2UserBlock(commonTemplate.getBlocks(), adminBeanPath, userBeanPath);
            commonTemplate.setBlocks(finalBlocks);
            String adminTemplateBg = adminTemplatePath + commonTemplate.getPath();
            String newBgPath = commonTemplate.getId() + "-" + fileService.renameUploadFileName(commonTemplate.getPath());
            commonTemplate.setPath(newBgPath);
            String userTemplateBg = userTemplatePath + newBgPath;
            FileUtils.copyFile(new File(adminTemplateBg), new File(userTemplateBg));
        }
    }

}
