package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoom;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/17 9:11
 */
@Mapper(componentModel = "spring")
public interface ConferenceRoomAssembler {

    ConferenceRoomAssembler INSTANCE = Mappers.getMapper(ConferenceRoomAssembler.class);

    ConferenceRoomDto convert2Dto(ConferenceRoom conferenceRoom);

    List<ConferenceRoomDto> convert2Dtos(List<ConferenceRoom> conferenceRooms);

}
