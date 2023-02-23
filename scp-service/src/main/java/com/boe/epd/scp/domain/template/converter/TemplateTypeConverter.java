package com.boe.epd.scp.domain.template.converter;

import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 10064858
 * @date 2022/11/21 14:14
 */
@Mapper(componentModel = "spring")
public interface TemplateTypeConverter {

    TemplateTypeConverter INSTANCE = Mappers.getMapper(TemplateTypeConverter.class);

    TemplateTypeDto convert2Dto(TemplateTypeBo bo);
}
