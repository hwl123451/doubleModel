package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoom;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoomDevice;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.ConferenceRoomDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/17 9:11
 */
@Mapper(componentModel = "spring")
public interface ConferenceRoomDeviceAssembler {

    ConferenceRoomDeviceAssembler INSTANCE = Mappers.getMapper(ConferenceRoomDeviceAssembler.class);

    List<ConferenceRoomDeviceDto> convert2Dtos(List<ConferenceRoomDevice> conferenceRoomDevices);

}
