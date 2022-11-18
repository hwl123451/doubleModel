package com.boe.epd.scp.domain.template.converter;

import com.boe.epd.scp.application.criteria.TemplateCriteria;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.repository.bo.template.TemplateBo;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/19
 */
@Mapper(componentModel = "spring")
public interface TemplateConverter {

    TemplateConverter INSTANCE = Mappers.getMapper(TemplateConverter .class);

    TemplateEntity criteriaConvertToEntity(TemplateCriteria criteria);

    PageInfo<TemplateDto> convertToPageDto(PageInfo<TemplateBo> bos);

    List<TemplateDto> convertToListDto(List<TemplateBo> bos);

    TemplateDetailDto convertToDetailDto(TemplateBo bo);

    TemplateDto convertToDto(TemplateEntity entity);

}
