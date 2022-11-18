package com.boe.epd.scp.domain.conferenceroom.converter;

import com.boe.epd.scp.application.criteria.ConferenceRoomCriteria;
import com.boe.epd.scp.domain.conferenceroom.beans.ConferenceRoom;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author panhong
 * @date 2022/1/17 15:10
 */
@Mapper(componentModel = "spring")
public interface ConferenceRoomConverter {

    ConferenceRoomConverter INSTANCE = Mappers.getMapper(ConferenceRoomConverter.class);

    ConferenceRoom convert2Domain(ConferenceRoomEntity entity);

    ConferenceRoomEntity convert2Entity(ConferenceRoomCriteria criteria);

    PageInfo<ConferenceRoom> convert2Domains(PageInfo<ConferenceRoomEntity> entities);

}
