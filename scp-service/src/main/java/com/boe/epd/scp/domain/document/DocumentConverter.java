package com.boe.epd.scp.domain.document;

import com.boe.epd.scp.interfaces.rest.dto.DocumentDto;
import com.boe.epd.scp.repository.entity.DocumentEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/17 14:11
 */
@Mapper(componentModel = "spring")
public interface DocumentConverter {
    DocumentConverter INSTANCE = Mappers.getMapper(DocumentConverter .class);
    PageInfo<DocumentDto> convertToPageDto(PageInfo<DocumentEntity> entities);
    DocumentDto convertToDto(DocumentEntity entity);
}
