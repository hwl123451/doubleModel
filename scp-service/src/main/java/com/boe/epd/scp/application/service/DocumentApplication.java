package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.DocumentCriteria;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.document.DocumentConverter;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.DocumentDto;
import com.boe.epd.scp.repository.entity.DocumentEntity;
import com.boe.epd.scp.repository.mapper.DocumentMapper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/16 17:29
 */
@Service
@Slf4j
public class DocumentApplication {
    @Autowired
    private FileService fileService;

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private UploadConfig uploadConfig;

    @Transactional(rollbackFor = Exception.class)
    public void upload(MultipartFile file,String title,String lang) {
        if (StringUtils.isEmpty(file.getOriginalFilename())) {
            throw new BusinessException(ResultCode.UPLOAD_FILE_TYPE_ERROR);
        }
        String fileName = fileService.uploadDocument(file,lang);
        String url=uploadConfig.getDocumentUrl()+lang+ File.separator+fileName;
        DocumentEntity entity=DocumentEntity.builder().title(title).fileName(fileName).url(url).lang(lang).createTime(LocalDateTime.now()).build();
        documentMapper.insert(entity);
    }

    public PageResponseDto<DocumentDto> page(DocumentCriteria criteria) {
        PageInfo<DocumentEntity> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> documentMapper.page(criteria.getTitle(),criteria.getLang()));
        PageInfo<DocumentDto> dtoPageInfo= DocumentConverter.INSTANCE.convertToPageDto(pageInfo);
        return PageResponseDto.<DocumentDto>builder()
                .total(dtoPageInfo.getTotal()).list(dtoPageInfo.getList()).current(criteria.getPageNum()).build();
    }
    public String getDownloadFileName(Integer id) {
        DocumentEntity entity=documentMapper.selectById(id);
        return entity.getFileName();
    }
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id) {
        DocumentEntity entity=documentMapper.selectById(id);
        documentMapper.deleteById(id);
        fileService.deleteDocument(entity.getFileName(),entity.getLang());
    }
}
