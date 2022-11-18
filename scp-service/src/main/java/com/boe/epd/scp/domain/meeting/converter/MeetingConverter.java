package com.boe.epd.scp.domain.meeting.converter;

import com.boe.epd.scp.application.criteria.MeetingCriteria;
import com.boe.epd.scp.domain.meeting.beans.Meeting;
import com.boe.epd.scp.repository.entity.MeetingEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author panhong
 * @date 2022/1/21 16:48
 */
@Mapper(componentModel = "spring")
public interface MeetingConverter {

    MeetingConverter INSTANCE = Mappers.getMapper(MeetingConverter.class);

    MeetingEntity convert2Entity(MeetingCriteria criteria);

    PageInfo<Meeting> convert2Domains(PageInfo<MeetingEntity> entities);

    Meeting convert2Domain(MeetingEntity entity);

}
