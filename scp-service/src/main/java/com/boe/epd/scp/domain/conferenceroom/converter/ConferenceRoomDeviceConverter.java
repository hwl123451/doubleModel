package com.boe.epd.scp.domain.conferenceroom.converter;

import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoomDevice;
import com.boe.epd.scp.repository.bo.conferenceroom.ConferenceRoomDeviceBo;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/17 15:10
 */
@Mapper(componentModel = "spring")
public interface ConferenceRoomDeviceConverter {

    ConferenceRoomDeviceConverter INSTANCE = Mappers.getMapper(ConferenceRoomDeviceConverter.class);

    PageInfo<ConferenceRoomDevice> convert2Domains(PageInfo<ConferenceRoomDeviceBo> bos);

    List<ConferenceRoomDevice> convert2Domains(List<ConferenceRoomDeviceBo> bos);

}
