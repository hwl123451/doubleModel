package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceRoomDooplatesFlushEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.springframework.stereotype.Repository;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/10 18:40
 */
@Repository
@Mapper
public interface ConferenceRoomDooplatesFlushMapper {
    @Insert("insert into conferenceroom_doorplates_flush (conference_room_id,conference_id, doorplate_mac, status, create_time) " +
            "values (#{conferenceRoomId},#{conferenceId}, #{doorplateMac}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceRoomDooplatesFlushEntity entity);
}
