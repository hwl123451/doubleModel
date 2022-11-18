package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.domain.meeting.beans.MeetingCardSync;
import com.boe.epd.scp.domain.meeting.beans.MeetingCards;
import com.boe.epd.scp.interfaces.rest.dto.CardsSyncDto;
import com.boe.epd.scp.interfaces.rest.dto.MeetingCardsDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/24 15:21
 */
@Mapper(componentModel = "spring")
public interface MeetingCardsAssembler {

    MeetingCardsAssembler INSTANCE = Mappers.getMapper(MeetingCardsAssembler.class);

    List<MeetingCardsDto> convert2Dtos(List<MeetingCards> meetingCards);

    List<MeetingCardSync> convertSyncDtos2Syncs(List<CardsSyncDto.Content> dtos);
}
