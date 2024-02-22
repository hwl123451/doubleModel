package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.conference.ConferenceBo;
import com.boe.epd.scp.repository.bo.conference.ConferenceListBo;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.qo.ConferenceListQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface ConferenceMapper {

    @Insert("insert into conference (participant_count, `name`, start_time, end_time, booker_name, phone, room_id, remark,create_time, create_by, user_id) " +
            "values (#{participantCount}, #{name}, #{startTime}, #{endTime}, #{bookerName}, #{phone}, #{roomId}, #{remark}, #{createTime}, #{createBy}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceEntity entity);


    /**
     * 开始和结束时同一天，所以只要开始时间小于用户传入的结束时间就行
     */
    @Select("select c.id as conferenceId, c.`name` as name, c.remark, c.start_time as startTime, c.end_time as endTime," +
            " c.room_id as roomId, cr.room_name as roomName, cr.address as roomAddress " +
            " from conference as c, conference_booking as cb, conference_room as cr " +
            " where c.user_id = #{userId} and c.id = cb.conference_id and cr.id = c.room_id and cb.status = 1 " +
            " and c.start_time >= #{startTime} and c.start_time <= #{endTime}")
    List<ConferenceBo> selectByTimeAndUserId(@Param("userId") String userId, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Select("<script> " +
            "select c.id as conferenceId, c.`name` as name, c.remark, c.start_time as startTime, c.end_time as endTime, c.room_id as roomId, " +
            " c.phone as phone, c.booker_name as bookerName " +
            " from conference as c, conference_booking as cb  " +
            " where c.id = cb.conference_id and cb.status = 1 " +
            " and c.start_time >= #{startTime} and c.end_time &lt;= #{endTime} and c.room_id in " +
            " <foreach item='item' index='index' collection='roomIds' open='(' separator=', ' close=')'> " +
            " #{item} " +
            " </foreach> " +
            "</script>")
    List<ConferenceListBo> selectByTime(ConferenceListQo qo);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "endTime", column = "end_time"),
            @Result(property = "roomId", column = "room_id"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "bookerName", column = "booker_name"),
    })
    @Select("<script> " +
            "select id, `name`, start_time, end_time, room_id, remark, phone, booker_name " +
            " from conference " +
            " where id = #{id} " +
            "</script>")
    ConferenceEntity selectById(@Param("id") Integer id);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "endTime", column = "end_time"),
    })
    @Select("<script> " +
            "select id, `name`, start_time, end_time " +
            " from conference " +
            " where end_time &gt; #{currTime} and id in" +
            " <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'> " +
            " #{item} " +
            " </foreach> " +
            "</script>")
    List<ConferenceEntity> selectByIds(@Param("ids") List<Integer> ids, @Param("currTime") Date currTime);

    @Results(id = "ConferenceMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "participantCount", column = "participant_count"),
            @Result(property = "startTime", column = "start_time"),
            @Result(property = "endTime", column = "end_time"),
            @Result(property = "roomId", column = "room_id"),
            @Result(property = "phone", column = "phone"),
            @Result(property = "bookerName", column = "booker_name"),
    })
    @Select("select c.id, `name`, start_time, end_time, room_id, phone, booker_name, remark, participant_count " +
            " from conference c left join conference_booking cb on c.id = cb.conference_id " +
            " where room_id = #{conferenceRoomId} " +
            " and start_time >= #{currentDate} and start_time < #{endDate} and cb.status = 1 " +
            " order by start_time")
    List<ConferenceEntity> selectFutureByConferenceRoomAndTime(Integer conferenceRoomId, Date currentDate, Date endDate);

    @Select("select IFNULL(count(1), 0) from conference where room_id = #{conferenceRoomId} " +
            " and start_time <= now() and end_time >= now() " +
            " limit 1")
    Integer countByRoomIdAndTime(Integer conferenceRoomId);

    @ResultMap("ConferenceMap")
    @Select("select id, `name`, start_time, end_time, room_id, phone, remark, booker_name, participant_count " +
            " from conference where room_id = #{conferenceRoomId}")
    List<ConferenceEntity> selectByConferenceRoom(Integer conferenceRoomId);

//    @Select("select IFNULL(count(1), 0) from conference as c, conference_booking as cb where c.room_id = #{conferenceRoomId} " +
//            " and c.id = cb.conference_id and cb.status <> 2 " +
//            " and ((c.start_time >= #{startTime} and c.start_time < #{endTime}) " +
//            " or (c.end_time > #{startTime} and c.end_time <= #{endTime})) " +
//            " limit 1")
@Select("select IFNULL(count(1), 0) from conference as c, conference_booking as cb where c.room_id = #{conferenceRoomId} " +
        " and c.id = cb.conference_id and cb.status <> 2 " +
        " and #{startTime} < c.end_time and #{endTime} > c.start_time " +
        " limit 1")
    Integer existConference(@Param("conferenceRoomId") Integer conferenceRoomId,
                            @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Select("<script>" +
            "select c.id from conference c left join conference_booking b on c.id = b.conference_id " +
            "where c.user_id in " +
            "  <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "    #{item}" +
            "  </foreach> " +
            " and b.status = 1 and " +
            " c.id not in (select cc.id from conference cc where cc.end_time &lt; #{startTime} or cc.start_time &gt; #{endTime})" +
            "</script>")
    List<Integer> getConferenceIdsInThisPeriod(@Param("startTime") Date startTime, @Param("endTime") Date endTime, List<String> userIds);

    @ResultMap("ConferenceMap")
    @Select("select c.id, `name`, start_time, end_time, room_id, phone, remark, booker_name, participant_count " +
            " from conference c left join conference_booking cb on c.id = cb.conference_id " +
            " where room_id = #{conferenceRoomId} " +
            " and start_time <= #{currentDate} and end_time > #{currentDate} and cb.status = 1 " +
            " order by start_time desc limit 1")
    ConferenceEntity selectCurrentByConferenceRoomAndTime(Integer conferenceRoomId, Date currentDate);

    @Update("update conference set end_time=#{endTime} where id=#{id}")
    int finishConference(@Param("id") Integer id, @Param("endTime") LocalDateTime endTime);

}
