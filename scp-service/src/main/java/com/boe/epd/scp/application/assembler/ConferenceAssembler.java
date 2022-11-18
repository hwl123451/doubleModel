package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.application.criteria.ConferenceCriteria;
import com.boe.epd.scp.application.criteria.ConferenceListCriteria;
import com.boe.epd.scp.domain.conference.beans.MyBookingBo;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceListDto;
import com.boe.epd.scp.interfaces.rest.dto.MyBookingDto;
import com.boe.epd.scp.repository.bo.conference.ConferenceBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceListBo;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.qo.ConferenceListQo;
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
public interface ConferenceAssembler {

    ConferenceAssembler INSTANCE = Mappers.getMapper(ConferenceAssembler.class);

    @Mappings({
        @Mapping(target = "startTime",
                expression = "java(com.boe.epd.scp.infrastructure.util.TimeUtils.date2LocalDateTime(criteria.getStartTime()))"),
        @Mapping(target = "endTime",
                expression = "java(com.boe.epd.scp.infrastructure.util.TimeUtils.date2LocalDateTime(criteria.getEndTime()))"),
    })
    ConferenceEntity convert2Entity(ConferenceCriteria criteria);

    @Mappings({
            @Mapping(source = "roomAddress", target = "address")
    })
    MyBookingBo convert2MyBookingBo(ConferenceBo bo);

    List<MyBookingBo> convert2MyBookingBoList(List<ConferenceBo> list);

    @Mappings({
        @Mapping(target = "time",
            expression = "java(com.boe.epd.scp.domain.conference.service.ConferenceService.changeStartAndEnd2Time(bo.getStartTime(), bo.getEndTime()))"),
    })
    MyBookingDto convert2MyBookingDto(MyBookingBo bo);

    List<MyBookingDto> convert2MyBookingDtoList(List<MyBookingBo> bo);

    @Mappings({
            @Mapping(target = "time",
                    expression = "java(com.boe.epd.scp.domain.conference.service.ConferenceService.changeStartAndEnd2Time(bo.getStartTime(), bo.getEndTime()))"),
    })
    ConferenceListDto convert2ConferenceListDto(ConferenceListBo bo);

    List<ConferenceListDto> convert2ConferenceListDtos(List<ConferenceListBo> bo);

    ConferenceListQo convertConferenceListCriteria2Qo(ConferenceListCriteria criteria);
}