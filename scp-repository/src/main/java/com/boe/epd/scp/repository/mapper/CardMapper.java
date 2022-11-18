package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.card.CardAllBo;
import com.boe.epd.scp.repository.bo.card.CardBo;
import com.boe.epd.scp.repository.bo.card.DeviceInfoBo;
import com.boe.epd.scp.repository.bo.card.IdMacBo;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.qo.CardQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/24
 */
@Repository
@Mapper
public interface CardMapper {

    @Insert("insert into card (id, battery, mac, `name`, screen_type, version, `status`, fw_type, create_time, user_id) " +
            "values (#{id}, #{battery}, #{mac}, #{name}, #{screenType}, #{version}, #{status}, #{fwType}, #{createTime}, #{userId})")
    int insert(CardEntity entity);

    @Update("update card set `name` = #{name}, mac = #{mac}" +
            " where id = #{id}")
    int update(CardEntity entity);

    @Update("update card set status = #{status} where mac = #{mac}")
    int updateStatusByMac(String mac, String status);

    @Update("update card set status = #{status} " +
            "where mac in (select imei from label where report_time ${operator} #{checkpointTime})")
    int updateStatusByReportTime(String status, LocalDateTime checkpointTime, String operator);

    @Select("<script>" +
            " select c.id, c.`name`, c.mac, l.battery, c.`status`, c.screen_type as screenType," +
            " c.version, u.username as createBy, l.ap_mac as apMac, l.cur_rssi as `signal`, l.report_time as reportTime " +
            " from card c left join user u on c.user_id = u.id left join label l on l.imei = c.mac " +
            "<where>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            "   and c.user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"name != null and name != ''\">" +
            " and c.`name` like concat('%', #{name,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"screenType != null and screenType != ''\">" +
            " and c.screen_type = #{screenType,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac like concat('%', #{mac,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " and c.status = #{status,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by c.create_time desc " +
            "</script>"
    )
    List<CardAllBo> list(CardQo qo);

    @Select("<script>" +
            " select c.id, c.`name`, c.mac, l.battery, c.`status`, c.screen_type as screenType," +
            " c.version, u.username as createBy, l.ap_mac as apMac, l.cur_rssi as `signal`, l.report_time as reportTime " +
            " from card c left join user u on c.user_id = u.id left join label l on l.imei = c.mac " +
            "<where>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            "   and c.user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"name != null and name != ''\">" +
            " and c.`name` like concat('%', #{name,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"screenType != null and screenType != ''\">" +
            " and c.screen_type = #{screenType,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac = #{mac,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " and c.status = #{status,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by c.create_time desc " +
            "</script>"
    )
    List<CardAllBo> listPlatform(CardQo qo);
    @Select("<script>" +
            " select c.id, c.`name`, c.mac, c.`status` " +
            " from card c " +
            "<where>" +
            " <if test=\"cardIds != null and cardIds.size > 0\">" +
            "   and c.id not in " +
            "   <foreach item='item' index='index' collection='cardIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            " <if test=\"userIds != null\">" +
            "   and c.user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"name != null and name != ''\">" +
            " and c.`name` like concat('%', #{name,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"screenType != null and screenType != ''\">" +
            " and c.screen_type = #{screenType,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac like concat('%', #{mac,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "</where>" +
            " order by c.create_time desc " +
            "</script>"
    )
    List<CardAllBo> listConference(CardQo qo);

    @Select("select id, mac from card where id in (" +
            "select card_id from conference_cards where conference_id = #{conferenceId})")
    List<IdMacBo> selectIdMacsByConferenceId(Integer conferenceId);

    @Select("select id, `name`, mac, battery, `status`, screen_type as screenType, version " +
            "from card where mac = #{mac}")
    CardEntity getCardByMac(String mac);

    @Delete("delete from card where id = #{id}")
    int deleteById(String id);

    @Delete("<script>" +
            "delete from card where " +
            "   id in " +
            "   <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</script>")
    int deletebyIds(@Param("ids") List<String> ids);

    @Select(" select c.id, c.`name`, c.mac, c.`status`, c.screen_type as screenType, mc.string_blocks as stringBlocks from card c left join meeting_cards mc " +
            " on c.id = mc.card_id where mc.meeting_id = #{meetingId}")
    List<CardBo> listByMeetingId(String meetingId);

    @Select("select id, `name`, mac, battery, `status`, screen_type as screenType, version from card where id in (" +
            "select card_id from conferenceroom_cards where conference_room_id = #{conferenceRoomId})")
    List<CardEntity> selectByConferenceRoomId(Integer conferenceRoomId);

    @Select("select c.id, c.mac,c.name, f.`status` from card c LEFT JOIN conference_cards_flush f on c.mac=f.card_mac and" +
            " f.conference_id=#{conferenceId} where c.id in (" +
            "select card_id from conference_cards where conference_id = #{conferenceId})")
    List<DeviceInfoBo> selectCardInfoByConferenceId(Integer conferenceId);

    @Delete("delete from location_cards where card_id = #{cardId}")
    int deleteCardLocationByCardId(String cardId);
}
