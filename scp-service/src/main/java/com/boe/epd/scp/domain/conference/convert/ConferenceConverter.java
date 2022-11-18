package com.boe.epd.scp.domain.conference.convert;

import com.boe.epd.scp.application.criteria.ConferenceCardCriteria;
import com.boe.epd.scp.repository.entity.ConferenceCardsEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface ConferenceConverter {

    ConferenceConverter INSTANCE = Mappers.getMapper(ConferenceConverter.class);

    @Mappings({
            @Mapping(target = "stringBlocks",
                    expression = "java(com.boe.epd.scp.infrastructure.util.TemplateUtils.convertParams2StringBlocks(criteria.getTemplateParams()))"),
    })
    ConferenceCardsEntity convertConferenceCards(ConferenceCardCriteria criteria);

    List<ConferenceCardsEntity> convertConferenceCardsList(List<ConferenceCardCriteria> criterias);
}
