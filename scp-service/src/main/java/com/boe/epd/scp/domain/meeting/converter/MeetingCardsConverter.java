package com.boe.epd.scp.domain.meeting.converter;

import com.boe.epd.scp.domain.meeting.beans.MeetingCards;
import com.boe.epd.scp.domain.meeting.beans.MeetingTemplate;
import com.boe.epd.scp.repository.bo.meeting.MeetingTemplateBo;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/21 16:48
 */
@Mapper(componentModel = "spring")
public interface MeetingCardsConverter {

    MeetingCardsConverter INSTANCE = Mappers.getMapper(MeetingCardsConverter.class);

    @Mappings({
            @Mapping(source = "updateTime", target = "flushTime")
    })
    MeetingCards convert2Domains(MeetingCardsEntity entity);

    PageInfo<MeetingCards> convert2Domains(PageInfo<MeetingCardsEntity> entities);

    List<MeetingTemplate> convert2Domains(List<MeetingTemplateBo> bos);

}
