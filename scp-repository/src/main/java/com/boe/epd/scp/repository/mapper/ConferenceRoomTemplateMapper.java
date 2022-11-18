package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceRoomTemplateEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/18 10:05
 */
@Repository
@Mapper
public interface ConferenceRoomTemplateMapper {

    @Delete("<script>" +
            "delete from conferenceroom_template " +
            "<where>" +
            " conference_room_id = #{conferenceRoomId} " +
            "<if test=\"doorplateTemplateId != null\">" +
            " and doorplate_template_id = #{doorplateTemplateId} " +
            "</if>" +
            "</where>" +
            "</script>"
    )
    int deleteByRoomId(Integer conferenceRoomId, Integer doorplateTemplateId);

    @Insert("<script>" +
            "insert into conferenceroom_template (conference_room_id, doorplate_template_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.conferenceRoomId}, #{item.doorplateTemplateId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    int insert(List<ConferenceRoomTemplateEntity> entities);

    @Results(value = {
            @Result(property = "conferenceRoomId", column = "conference_room_id"),
            @Result(property = "doorplateTemplateId", column = "doorplate_template_id")
    })
    @Select("select conference_room_id, doorplate_template_id from conferenceroom_template where doorplate_template_id = #{doorplateTemplateId}")
    List<ConferenceRoomTemplateEntity> selectByDoorplateTemplateId(Integer doorplateTemplateId);

}
