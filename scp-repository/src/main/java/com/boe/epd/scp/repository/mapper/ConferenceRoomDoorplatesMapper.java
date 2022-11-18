package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceRoomDoorplatesEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/19 9:45
 */
@Repository
@Mapper
public interface ConferenceRoomDoorplatesMapper {

    @Delete("<script>" +
            "delete from conferenceroom_doorplates " +
            "<where>" +
            " conference_room_id = #{conferenceRoomId} " +
            "<if test=\"doorplateId != null\">" +
            " and doorplate_id = #{doorplateId} " +
            "</if>" +
            "</where>" +
            "</script>"
    )
    int deleteByRoomId(Integer conferenceRoomId, Integer doorplateId);

    @Insert("<script>" +
            "insert into conferenceroom_doorplates (conference_room_id, doorplate_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.conferenceRoomId}, #{item.doorplateId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    int insert(List<ConferenceRoomDoorplatesEntity> entities);

    @Select("select ifnull(count(1), 0) from conferenceroom_doorplates where doorplate_id = #{doorplateId} limit 1")
    Integer countByDoorplateId(@Param("doorplateId") Integer doorplateId);

    @Select("select doorplate_id from conferenceroom_doorplates where conference_room_id = #{conferenceRoomId}")
    List<Integer> selectDoorplateIdsByConferenceRoomId(Integer conferenceRoomId);

    @Select("select conference_room_id from conferenceroom_doorplates")
    List<Integer> selectAllConferenceRoomIds();

    @Select("select conference_room_id from conferenceroom_doorplates where doorplateId=#{doorplateId}")
    Integer selectConferenceRoomIdByDoorplateId(Integer doorplateId);
}
