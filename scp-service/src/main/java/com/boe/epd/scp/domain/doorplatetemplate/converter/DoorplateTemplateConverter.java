package com.boe.epd.scp.domain.doorplatetemplate.converter;
import com.boe.epd.scp.application.criteria.DoorplateTemplateCriteria;
import com.boe.epd.scp.domain.conference.convert.ConferenceConverter;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDetailDto;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateTemplateDto;
import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateBo;
import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateDetailBo;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/18
 */
@Mapper(componentModel = "spring")
public interface DoorplateTemplateConverter {

    DoorplateTemplateConverter INSTANCE = Mappers.getMapper(DoorplateTemplateConverter .class);

    DoorplateTemplateEntity criteriaConvertToEntity(DoorplateTemplateCriteria doorplateTemplateCriteria);

    PageInfo<DoorplateTemplateDto> convertToPageDto(PageInfo<DoorplateTemplateBo> bos);

    List<DoorplateTemplateDto> convertToListDto(List<DoorplateTemplateEntity> entities);

    List<DoorplateTemplateDto> convertBoToListDto(List<DoorplateTemplateBo> bos);

    DoorplateTemplateDetailDto convertToDetailDto(DoorplateTemplateDetailBo bo);

}
