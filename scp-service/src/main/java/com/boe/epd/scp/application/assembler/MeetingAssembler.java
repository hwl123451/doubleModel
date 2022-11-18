package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.domain.meeting.beans.Meeting;
import com.boe.epd.scp.interfaces.rest.dto.MeetingDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/24 15:21
 */
@Mapper(componentModel = "spring")
public interface MeetingAssembler {

    MeetingAssembler INSTANCE = Mappers.getMapper(MeetingAssembler.class);

    List<MeetingDto> convert2Dtos(List<Meeting> meetings);

}
