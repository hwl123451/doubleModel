package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.conference.ConferenceBookingBo;
import com.boe.epd.scp.repository.entity.ConferenceBookingEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface ConferenceBookingMapper {

    @Insert("insert into conference_booking (conference_id, create_time) " +
            "values (#{conferenceId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceBookingEntity entity);

    @Update("update conference_booking set template_id = #{templateId}, pre_flush_time = #{preFlushTime} " +
            " where conference_id = #{conferenceId}")
    int updateTemplate(ConferenceBookingEntity entity);

    @Update("update conference_booking set status = 2" +
            " where conference_id = #{conferenceId}")
    int cancel(Integer conferenceId);

    /**
     * conference_booking，conference_cards都加了外键，会级联删除
     */
    @Update("update conference_booking set status = 2 where conference_id in " +
            "(select id from conference where room_id = #{roomId})")
    int cancelByRoomId(Integer roomId);

    @Select(" select conference_id from conference_booking where conference_id in " +
            "(select id from conference where room_id = #{roomId})")
    List<Integer> selectByRoomId(Integer roomId);

    @Results(value = {
            @Result(property = "conferenceId", column = "conference_id"),
            @Result(property = "status", column = "status"),
    })
    @Select("<script>"+
                "select conference_id, status " +
                " from conference_booking " +
                " where conference_id in "+
                " <foreach item='item' index='index' collection='conferenceIds' open='(' separator=', ' close=')'>" +
                    " #{item}" +
                " </foreach>" +
            "</script>"
    )
    List<ConferenceBookingBo> selectStatusByConferenceIds(@Param("conferenceIds")List<Integer> conferenceIds);

    @Results(value = {
            @Result(property = "conferenceId", column = "conference_id"),
            @Result(property = "status", column = "status"),
    })
    @Select("select conference_id, status from conference_booking where template_id = #{templateId}")
    List<ConferenceBookingEntity> selectByTemplateId(String templateId);

    @Select("select count(*) from conference_booking join conference on conference_id = conference.id " +
            "where template_id = #{templateId} and `status` = 1 and start_time > NOW()")
    int countValidConferenceByTemplateId(String templateId);

    @Results(value = {
            @Result(property = "conferenceId", column = "conference_id"),
            @Result(property = "status", column = "status"),
    })
    @Select("<script>"+
            "select conference_id " +
            " from conference_booking " +
            " where status = 1 and conference_id in "+
            " <foreach item='item' index='index' collection='conferenceIds' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    List<Integer> selectByConferenceIds(@Param("conferenceIds")List<Integer> conferenceIds);

}
