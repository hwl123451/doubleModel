package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.conferenceroom.ConferenceRoomDeviceBo;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.qo.ConferenceRoomBookingQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomDeviceQo;
import com.boe.epd.scp.repository.qo.ConferenceRoomQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/14 15:44
 */
@Repository
@Mapper
public interface ConferenceRoomMapper {

    @Insert("insert into conference_room (room_name, type, capacity, address, room_config, contact, contact_phone, user_id, create_by, create_time, update_by, update_time) " +
            "values (#{roomName}, #{type}, #{capacity}, #{address}, #{roomConfig}, #{contact}, #{contactPhone}, #{userId}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer insert(ConferenceRoomEntity entity);

    @Update("update conference_room set is_delete = 1 where id = #{id}")
    int deleteById(Integer id);

    @Delete("delete from conference_room where user_id = #{userId}")
    int deleteByUser(String userId);

    @Results(id = "ConferenceRoomBaseMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "roomName", column = "room_name"),
            @Result(property = "type", column = "type"),
            @Result(property = "capacity", column = "capacity"),
            @Result(property = "address", column = "address"),
            @Result(property = "roomConfig", column = "room_config"),
            @Result(property = "contact", column = "contact"),
            @Result(property = "contactPhone", column = "contact_phone"),
            @Result(property = "userId", column = "user_id")
    })
    @Select("select id, room_name, type, capacity, address, room_config, contact, contact_phone,user_id from conference_room " +
            " where id = #{id} and is_delete = 0 "
    )
    ConferenceRoomEntity selectById(Integer id);

    @ResultMap("ConferenceRoomBaseMap")
    @Select("<script>" +
            " select id, room_name, type, capacity, address, room_config, contact, contact_phone from conference_room " +
            "<where>" +
            " is_delete = 0 " +
            "<if test=\"roomName != null and roomName != ''\">" +
            " and room_name like concat('%', #{roomName}, '%') " +
            "</if>" +
            "<if test=\"type != null\">" +
            " and type = #{type} " +
            "</if>" +
            " <if test=\"userIds != null\">" +
            " and user_id in " +
            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and id in (select cc.conference_room_id from conferenceroom_cards cc left join card on cc.card_id = card.id where card.mac like concat('%', #{mac}, '%') " +
            " union select cd.conference_room_id from conferenceroom_doorplates cd left join doorplate on cd.doorplate_id = doorplate.id where doorplate.mac like concat('%', #{mac}, '%')) " +
            " </if> " +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<ConferenceRoomEntity> list(ConferenceRoomQo qo);

    @Update("update conference_room set room_name = #{roomName}, type = #{type}, capacity = #{capacity}, address = #{address}, " +
            " contact = #{contact}, contact_phone = #{contactPhone}, update_by = #{updateBy}, update_time = #{updateTime} where id = #{id}"
    )
    int updateById(ConferenceRoomEntity entity);

    @Update("update conference_room set room_config = #{roomConfig}, update_by = #{updateBy}, update_time = #{updateTime} where id = #{id}")
    int updateRoomConfigById(ConferenceRoomEntity entity);


    @ResultMap("ConferenceRoomBaseMap")
    @Select("<script>" +
            "select id, room_name, type, capacity, address, room_config, contact, contact_phone from conference_room " +
            " where is_delete = 0 and id in " +
            " <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach> " +
            "</script>")
    List<ConferenceRoomEntity> selectByIds(List<Integer> ids);


    @ResultMap("ConferenceRoomBaseMap")
    @Select("<script>" +
            "select id, room_name, room_config from conference_room " +
            " where is_delete = 0 " +
            " <if test=\"type != null\">" +
            "   and type = #{type} " +
            " </if>" +
            " <if test=\"address != null and address != ''\">" +
            "   and address like concat('%', #{address}, '%') " +
            " </if>" +
            " <if test=\"userIds != null\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "</script>")
    List<ConferenceRoomEntity> selectByBooking(ConferenceRoomBookingQo qo);

    @Results(id = "ConferenceRoomDeviceBaseMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "mac", column = "mac"),
            @Result(property = "type", column = "type"),
            @Result(property = "status", column = "status"),
            @Result(property = "roomId", column = "room_id")
    })
    @Select("<script>"+
            " select id, `name`, mac, create_time, 1 as type, null as room_id, " +
            " case when report_time >= date_add(now(), interval -10 minute) then 'online' else 'offline' end as `status` " +
            " from doorplate " +
            " <where> "+
            " id not in (select distinct doorplate_id from conferenceroom_doorplates " +
            " <where> " +
            " <if test=\"roomId != null\"> conference_room_id != #{roomId} </if>" +
            " </where>) " +
            " <if test=\"epdsize != null\"> and epdsize = #{epdsize} </if>" +
            " <if test=\"name != null and name != ''\"> and `name` like concat('%',#{name},'%') </if>" +
            " <if test=\"userId != null\"> and user_id = #{userId} </if>" +
            " </where> "+
            " union "+
            " select id, `name`, mac, create_time, 2 as type, null as room_id, `status` " +
            " from card " +
            " <where> "+
            " id not in (select distinct card_id from conferenceroom_cards " +
            " <where> " +
            " <if test=\"roomId != null\"> conference_room_id != #{roomId} </if>" +
            " </where>) " +
            " <if test=\"screenType != null and screenType != ''\"> and screen_type = #{screenType} </if>" +
            " <if test=\"name != null and name != ''\"> and `name` like concat('%',#{name},'%') </if>" +
            " <if test=\"userId != null\"> and user_id = #{userId} </if>" +
            " </where> "+
            " order by create_time desc" +
            "</script>")
    List<ConferenceRoomDeviceBo> listDevice(ConferenceRoomDeviceQo qo);

    @ResultMap("ConferenceRoomDeviceBaseMap")
    @Select("<script>"+
            " select d.id, `name`, mac, d.create_time, 1 as type, cd.conference_room_id as room_id, " +
            " case when report_time >= date_add(now(), interval -10 minute) then 'online' else 'offline' end as `status` " +
            " from doorplate d left join conferenceroom_doorplates cd " +
            " on d.id = cd.doorplate_id where cd.conference_room_id in "+
            " <foreach item='item' index='index' collection='roomIds' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach> " +
            " union " +
            " select c.id, `name`, mac, c.create_time, 2 as type, cc.conference_room_id as room_id, `status` " +
            " from card c left join conferenceroom_cards cc " +
            " on c.id = cc.card_id where cc.conference_room_id in " +
            " <foreach item='item' index='index' collection='roomIds' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach> " +
            " order by create_time desc" +
            "</script>")
    List<ConferenceRoomDeviceBo> listBoundDevice(List<Integer> roomIds);

}
