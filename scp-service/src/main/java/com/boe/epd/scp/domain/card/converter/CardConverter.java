package com.boe.epd.scp.domain.card.converter;

import com.boe.epd.scp.application.criteria.CardCriteria;
import com.boe.epd.scp.domain.doorplatetemplate.converter.DoorplateTemplateConverter;
import com.boe.epd.scp.interfaces.rest.dto.CardConferenceDto;
import com.boe.epd.scp.interfaces.rest.dto.CardDto;
import com.boe.epd.scp.interfaces.rest.dto.LabelDto;
import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/1/24
 */
@Mapper(componentModel = "spring")
public interface CardConverter {

    CardConverter INSTANCE = Mappers.getMapper(CardConverter.class);

    CardEntity convertToEntity(CardCriteria criteria);

    PageInfo<CardDto> convertCardToPageDto(PageInfo<CardAllBo> bos);

    PageInfo<CardConferenceDto> convertCardToPageConferenceDto(PageInfo<CardAllBo> bos);

    PageInfo<LabelDto> convertLabelToPageDto(PageInfo<LabelEntity> entities);

}
