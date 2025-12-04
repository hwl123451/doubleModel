package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.card.*;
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

    @Update("<script>" +
            "update card " +
            "<set>" +
            " `status` = 'online'," +
            "<if test='battery !=null'> battery = #{battery},</if>" +
            "<if test='screenType !=null'> screen_type = #{screenType},</if>" +
            "<if test='version !=null'> version = #{version},</if>" +
            "<if test='fwType !=null'> fw_type = #{fwType}</if>" +
            "</set>" +
            "where mac = #{mac}" +
            "</script>"
    )
    int updateReportInfo(CardEntity cardEntity);

    @Update("update card set status = #{status} " +
            "where mac in (select imei from label where report_time ${operator} #{checkpointTime})")
    int updateStatusByReportTime(String status, LocalDateTime checkpointTime, String operator);

    @Select("<script>" +
            " select c.id, c.`name`, c.mac, l.battery, c.`status`, c.screen_type as screenType, c.fw_type as fwType," +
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
            "<if test=\"fwTypes != null and fwTypes.size()>0\">" +
            " and c.fw_type in " +
            "   <foreach item='item' collection='fwTypes' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac like concat('%', #{mac,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"status == 'online'\">" +
            " and l.report_time &gt;= DATE_SUB(NOW(), interval 15 minute)" +
            "</if>" +
            "<if test=\"status == 'offline'\">" +
            " and l.report_time &lt; DATE_SUB(NOW(), interval 15 minute)" +
            "</if>" +
            "</where>" +
            " order by " +
            "  ltrim(regexp_replace(c.name, '[0-9]',''))," +
            "  regexp_substr(c.name, '[0-9]+',1,1)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,2)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,3)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,4)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,5)+0" +
            "</script>"
    )
    List<CardAllBo> list(CardQo qo);


    @Select("<script>" +
            "SELECT " +
            "    c.id, " +
            "    c.name, " +
            "    c.mac, " +
            "    c.battery, " +
            "    l.battery AS bleBattery, " +
            "    wb.battery AS wifiBattery, " +
            "    c.status, " +
            "    c.screen_type AS screenType, " +
            "    c.fw_type AS fwType, " +
            "    c.version, " +
            "    u.username AS createBy, " +
            "    l.ap_mac AS apMac, " +
            "    l.cur_rssi AS bleSignal, " +
            "    wb.rssi AS wifiSignal, " +
            "    l.report_time AS bleReportTime, " +
            "    wb.offline, " +
            "    wb.report_time AS wifiReportTime " +
            "FROM card c " +
            "LEFT JOIN `user` u ON c.user_id = u.id " +
            "LEFT JOIN `label` l ON l.imei = c.mac " +
            "LEFT JOIN `wifi_and_bluetooth_device` wb ON wb.mac = c.mac " +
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
            "<if test=\"fwTypes != null and fwTypes.size()>0\">" +
            " and c.fw_type in " +
            "   <foreach item='item' collection='fwTypes' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac like concat('%', #{mac,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "</where>" +
            " order by " +
            "  ltrim(regexp_replace(c.name, '[0-9]',''))," +
            "  regexp_substr(c.name, '[0-9]+',1,1)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,2)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,3)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,4)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,5)+0" +
            "</script>"
    )
    List<CardWithDualModeBO> listNew(CardQo qo);

    @Select("<script>" +
            " select c.id, c.`name`, c.mac, l.battery, c.`status`, c.screen_type as screenType, c.fw_type as fwType," +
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
            "<if test=\"fwTypes != null and fwTypes.size()>0\">" +
            " and c.fw_type in #{fwTypes} " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac = #{mac,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " and c.status = #{status,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by c.create_time asc " +
            "</script>"
    )
    List<CardAllBo> listPlatform(CardQo qo);


    @Select("<script>" +
            "SELECT " +
            "    c.id, " +
            "    c.name, " +
            "    c.mac, " +
            "    c.battery, " +
            "    l.battery AS bleBattery, " +
            "    wb.battery AS wifiBattery, " +
            "    c.status, " +
            "    c.screen_type AS screenType, " +
            "    c.fw_type AS fwType, " +
            "    c.version, " +
            "    u.username AS createBy, " +
            "    l.ap_mac AS apMac, " +
            "    l.cur_rssi AS bleSignal, " +
            "    wb.rssi AS wifiSignal, " +
            "    l.report_time AS bleReportTime, " +
            "    wb.offline, " +
            "    wb.report_time AS wifiReportTime " +
            "FROM card c " +
            "LEFT JOIN `user` u ON c.user_id = u.id " +
            "LEFT JOIN `label` l ON l.imei = c.mac " +
            "LEFT JOIN `wifi_and_bluetooth_device` wb ON wb.mac = c.mac " +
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
            "<if test=\"fwTypes != null and fwTypes.size()>0\">" +
            " and c.fw_type in #{fwTypes} " +
            "</if>" +
            "<if test=\"mac != null and mac != ''\">" +
            " and c.mac = #{mac,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " and c.status = #{status,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by c.create_time asc " +
            "</script>"
    )
    List<CardWithDualModeBO> listPlatformNew(CardQo qo);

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
            " order by " +
            "  ltrim(regexp_replace(c.name, '[0-9]',''))," +
            "  regexp_substr(c.name, '[0-9]+',1,1)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,2)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,3)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,4)+0," +
            "  regexp_substr(c.name, '[0-9]+',1,5)+0" +
            "</script>"
    )
    List<CardAllBo> listConference(CardQo qo);

    /**
     * 根据用户删除桌牌，外键关联的表有：conferenceroom_cards(蓝牙门牌),conference_cards(待刷新列表)
     *
     * @param userId 用户id
     * @return
     */
    @Delete("delete from card where user_id = #{userId}")
    int deleteCardByUser(String userId);

    @Select("select id, mac from card where id in (" +
            "select card_id from conference_cards where conference_id = #{conferenceId})")
    List<IdMacBo> selectIdMacsByConferenceId(Integer conferenceId);

    @Select("select id, `name`, mac, battery, `status`, screen_type as screenType, version " +
            "from card where mac = #{mac}")
    CardEntity getCardByMac(String mac);

    @Delete("delete from card where id = #{id}")
    int deleteById(String id);

    @Update("<script>" +
            "update card_location join (select location_id as lid, count(id) as qyt from location_cards " +
            " where card_id = #{id} group by location_id)t " +
            " on card_location.id = t.lid set card_location.qyt = if(card_location.qyt &lt; t.qyt, 0 ,card_location.qyt - t.qyt);" +

            "update meeting join (select meeting_id, count(id) as cards, " +
            "sum(case when meeting_cards.`status` like 'ok%' then 1 else 0 end) as ok_cards " +
            "from meeting_cards where card_id = #{id} " +
            "group by meeting_id)t on meeting.id = t.meeting_id " +
            "set meeting.cards = if(meeting.cards &lt; t.cards, 0, meeting.cards - t.cards), " +
            "meeting.ok_cards = if(meeting.ok_cards &lt; t.ok_cards, 0, meeting.ok_cards - t.ok_cards)"
            + "</script>")
    int updateCardExtra(String id);

    @Delete("<script>" +
            "delete from card where " +
            "   id in " +
            "   <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</script>")
    int deletebyIds(@Param("ids") List<String> ids);

    @Select(" select c.id, c.`name`, c.mac, c.`status`, c.screen_type as screenType, mc.string_blocks as stringBlocks from card c left join meeting_cards mc " +
            " on c.id = mc.card_id where mc.meeting_id = #{meetingId} order by " +
            "  ltrim(regexp_replace(name, '[0-9]',''))," +
            "  regexp_substr(name, '[0-9]+',1,1)+0," +
            "  regexp_substr(name, '[0-9]+',1,2)+0," +
            "  regexp_substr(name, '[0-9]+',1,3)+0," +
            "  regexp_substr(name, '[0-9]+',1,4)+0," +
            "  regexp_substr(name, '[0-9]+',1,5)+0")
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

    @Select("SELECT mac FROM card WHERE id = #{id}")
    String selectMacById(String id);

    @Select("<script>" +
            "select id from `card` where  mac=#{mac}" +
            "</script>")
    String selectIdByMac(String mac);
}
