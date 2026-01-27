package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.meeting.MeetingTemplateBo;
import com.boe.epd.scp.repository.entity.MeetingCardsEntity;
import com.boe.epd.scp.repository.entity.MeetingEntity;
import com.boe.epd.scp.repository.qo.MeetingCardsQo;
import com.boe.epd.scp.repository.qo.MeetingQo;
import com.boe.epd.scp.repository.qo.MeetingTemplateQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author panhong
 * @date 2022/1/21 17:04
 */
@Repository
@Mapper
public interface MeetingMapper {

    @Insert("insert into meeting (id, name, template_id, screen_type, preview_path, cards, ok_cards, user_id, create_time) " +
            "values (#{id}, #{name}, #{templateId}, #{screenType}, #{previewPath}, #{cards}, 0, #{userId}, #{createTime})")
    Integer insertMeeting(MeetingEntity entity);

    @Insert("<script>" +
            "insert into meeting_cards (id, meeting_id, card_id, card_mac, card_name, status, string_blocks, ser_id, update_time, user_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.id}, #{item.meetingId}, #{item.cardId}, #{item.cardMac}, #{item.cardName}, #{item.status}, #{item.stringBlocks}, #{item.serId}, #{item.updateTime}, #{item.userId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    int insertMeetingCards(List<MeetingCardsEntity> entities);

    @Delete("delete from meeting where id = #{id}")
    int deleteMeeting(String id);

    @Delete("delete from meeting_cards where meeting_id = #{meetingId}")
    int deleteMeetingCards(String meetingId);

    @Delete("<script>" +
            "delete from meeting_cards where " +
            "   card_id in " +
            "   <foreach item='item' index='index' collection='cardIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</script>")
    int deleteMeetingCardsByCardIds(@Param("cardIds") List<String> cardIds);

    @Delete("delete from meeting_cards where card_id = #{cardId}")
    int deleteMeetingCardsByCardId(@Param("cardId") String cardId);

    @Delete("<script>" +
            "delete from meeting where " +
            "id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteMeetingByIds(List<String> ids);

    @Delete("<script>" +
            "delete from meeting_cards where " +
            "meeting_id in " +
            "<foreach collection='meetingIds' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteMeetingCardsByMeetingIds(List<String> meetingIds);

    @Select("select id from meeting where user_id = #{userId}")
    List<String> listMeetingIdByUser(String userId);

    @Update("update meeting set name = #{name}, template_id = #{templateId}, screen_type = #{screenType}, " +
            "preview_path = #{previewPath}, cards = #{cards}, ok_cards = #{okCards} where id = #{id}")
    int updateMeeting(MeetingEntity entity);

    @Results(id = "MeetingBaseMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "previewPath", column = "preview_path"),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "flushTime", column = "flush_time"),
            @Result(property = "cards", column = "cards"),
            @Result(property = "okCards", column = "ok_cards"),
            @Result(property = "templateId", column = "template_id"),
            @Result(property = "reportId",column = "report_id")
    })
//    @Select("<script>" +
//            " select m.id, m.`name`, t.blocks preview_path, m.screen_type, flush_time, cards, ok_cards, template_id from meeting m " +
//            " left join template t on m.template_id = t.id " +
//            "<where>" +
//            "<if test=\"name != null and name != ''\">" +
//            " and m.`name` like concat('%', #{name}, '%') " +
//            "</if>" +
//            " <if test=\"userIds != null\">" +
//            " and m.user_id in " +
//            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
//            " #{item}" +
//            " </foreach> " +
//            " </if>" +
//            "</where>" +
//            " order by m.create_time desc" +
//            "</script>"
//    )
    @Select("<script>" +
            " SELECT " +
            "   m.id, " +
            "   m.name, " +
            "   t.blocks AS preview_path, " +
            "   m.screen_type, " +
            "   (" +   // ===== 最新 update_time 子查询 =====
            "     SELECT mc.update_time " +
            "     FROM meeting_cards mc " +
            "     WHERE mc.meeting_id = m.id " +

            "     ORDER BY mc.update_time DESC " +
            "     LIMIT 1 " +
            "   ) AS flush_time, " +
            "   m.cards, " +
            "   m.ok_cards, " +
            "   m.template_id, " +
            "   m.report_id " +
            " FROM meeting m " +
            " LEFT JOIN template t ON m.template_id = t.id " +
            "<where>" +
            "<if test='name != null and name != \"\"'>" +
            "   AND m.name LIKE CONCAT('%', #{name}, '%') " +
            "</if>" +
            "<if test='userIds != null and userIds.size() > 0'>" +
            "   AND m.user_id IN " +
            "   <foreach collection='userIds' item='item' open='(' close=')' separator=','>" +
            "     #{item}" +
            "   </foreach>" +
            "</if>" +
            "</where>" +
            " ORDER BY m.create_time DESC " +
            "</script>")


    List<MeetingEntity> list(MeetingQo qo);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "meetingId", column = "meeting_id"),
            @Result(property = "cardId", column = "card_id"),
            @Result(property = "cardMac", column = "card_mac"),
            @Result(property = "cardName", column = "card_name"),
            @Result(property = "status", column = "status"),
            @Result(property = "serId", column = "ser_id"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "createTime", column = "create_time")
    })
    @Select("<script>" +
            " select id, meeting_id, card_id, card_mac, card_name, status, ser_id, update_time, create_time from meeting_cards " +
            "<where>" +
            "<if test=\"meetingId != null\">" +
            " and meeting_id = #{meetingId} " +
            "</if>" +
            "</where>" +
            " order by " +
            "  ltrim(regexp_replace(card_name, '[0-9]',''))," +
            "  regexp_substr(card_name, '[0-9]+',1,1)+0," +
            "  regexp_substr(card_name, '[0-9]+',1,2)+0," +
            "  regexp_substr(card_name, '[0-9]+',1,3)+0," +
            "  regexp_substr(card_name, '[0-9]+',1,4)+0," +
            "  regexp_substr(card_name, '[0-9]+',1,5)+0" +
            "</script>"
    )
    List<MeetingCardsEntity> listCards(MeetingCardsQo qo);

    @Update("update meeting_cards set status = #{status},  update_time = #{updateTime}" +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    void updateMeetingCardsStatusByCardMacSerId(MeetingCardsEntity entity);

    @Update("update meeting_cards set status = #{entity.status},  update_time = #{entity.updateTime}" +
            " where ser_id = #{entity.serId} and status = #{condition}")
    void updateMeetingCardsStatusBySerId(MeetingCardsEntity entity,String condition);

    @Update("<script>" +
            " update meeting_cards set status = #{status}, update_time = #{updateTime} " +
            " where id in " +
            " <foreach collection=\"ids\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            "</script>"
    )
    void updateMeetingCardsStatusByIds(List<String> ids, String status, LocalDateTime updateTime);

    @Results(id = "MeetingCardsMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "meetingId", column = "meeting_id"),
            @Result(property = "cardId", column = "card_id"),
            @Result(property = "cardMac", column = "card_mac"),
            @Result(property = "serId", column = "ser_id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "stringBlocks", column = "string_blocks"),
            @Result(property = "cardName", column = "card_name"),
            @Result(property = "status", column = "status"),
            @Result(property = "updateTime", column = "update_time")
    })
    @Select("select id, meeting_id, card_id, card_mac, ser_id, user_id, string_blocks, card_name, status, update_time from meeting_cards" +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    MeetingCardsEntity selectByCardMacSerId(MeetingCardsQo meetingCardsQo);

    @Update("update meeting join (select meeting_id,count(*) as cards ,ifnull(sum(`status` like 'ok%'),0) as okCards from meeting_cards " +
            "where meeting_id = #{meetingId}) t " +
            "set meeting.cards = t.cards,meeting.ok_cards = t.okCards where meeting.id = t.meeting_id")
    void updateMeetingCardsCountByMeetingId(String meetingId);

    @Update("update meeting join (select meeting_id,count(*) as cards ,ifnull(sum(`status` like 'ok%'),0) as okCards from meeting_cards " +
            "where meeting_id = #{meetingId}) t " +
            "set meeting.cards = t.cards,meeting.ok_cards = t.okCards, meeting.flush_time = #{flushTime} where meeting.id = t.meeting_id")
    void updateMeetingCardsCountTimeByMeetingId(String meetingId, LocalDateTime flushTime);

    @Select("select ifnull(count(1),0) from meeting_cards where card_id = #{cardId} and status in ('retry', 'start', 'refreshing') limit 1")
    Integer countByCardId(String cardId);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "cardMac", column = "card_mac"),
            @Result(property = "meetingCardId", column = "meeting_card_id"),
            @Result(property = "blocks", column = "blocks"),
            @Result(property = "bgImgName", column = "bg_img_name"),
            @Result(property = "stringBlocks", column = "string_blocks"),
            @Result(property = "screenSize", column = "screen_size"),
            @Result(property = "userId", column = "user_id")
    })
    @Select(" <script> " +
            " select m.id, mc.card_mac, mc.id meeting_card_id, t.blocks, t.path bg_img_name, mc.string_blocks, substring_index(m.screen_type, '_', -1) screen_size, m.user_id " +
            " from meeting m " +
            " left join template t on m.template_id = t.id " +
            " left join meeting_cards mc on m.id = mc.meeting_id " +
            " <where> " +
            " <if test=\"meetingId != null\"> " +
            " and m.id = #{meetingId} " +
            " </if> " +
            " <if test=\"cardMacs != null\"> " +
            " and mc.card_mac in " +
            "   <foreach item='item' index='index' collection='cardMacs' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            " </where> " +
            " </script> "
    )
    List<MeetingTemplateBo> listMeetingTemplate(MeetingTemplateQo qo);

    @Update("<script>" +
            " update meeting_cards " +
            "<set> " +
            "<if test=\"serId != null and serId != ''\">" +
            " ser_id = #{serId}, " +
            "</if>" +
            "<if test=\"cardMac != null and cardMac != ''\">" +
            " card_mac = #{cardMac}, " +
            "</if>" +
            "<if test=\"cardName != null and cardName != ''\">" +
            " card_name = #{cardName}, " +
            "</if>" +
            "<if test=\"updateTime != null\">" +
            " update_time = #{updateTime}, " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " status = #{status}, " +
            "</if>" +
            "</set> " +
            "<where> " +
            "<if test=\"meetingId != null and meetingId != ''\">" +
            " and meeting_id = #{meetingId} " +
            "</if>" +
            "<if test=\"cardId != null and cardId != ''\">" +
            " and card_id = #{cardId} " +
            "</if>" +
            "</where> " +
            "</script>")
    int updateMeetingCardsByCondition(MeetingCardsEntity entity);

    @Update("<script>" +
            " update meeting_cards " +
            "<set> " +
            "<if test=\"serId != null and serId != ''\">" +
            " ser_id = #{serId}, " +
            "</if>" +
            "<if test=\"updateTime != null\">" +
            " update_time = #{updateTime}, " +
            "</if>" +
            "<if test=\"status != null and status != ''\">" +
            " status = #{status}, " +
            "</if>" +
            "</set> " +
            "<where> " +
            "<if test=\"meetingId != null and meetingId != ''\">" +
            " and meeting_id = #{meetingId} " +
            "</if>" +
            "<if test=\"cardMac != null and cardMac != ''\">" +
            " and card_mac = #{cardMac} " +
            "</if>" +
            "</where> " +
            "</script>")
    void updateMeetingCardsByMeetingIdCardMac(MeetingCardsEntity entity);


    @Update("<script>" +
            " update meeting_cards " +
            "<set> " +
            " update_time = #{updateTime}, " +
            " status = #{status}, " +
            "</set> " +
            "<where> " +
            " meeting_id = #{meetingId} and card_mac = #{cardMac}" +
            "</where> " +
            "</script>")
    void updateMeetingCardsByMeetingIdCardMac1(MeetingCardsEntity entity);

    @ResultMap("MeetingBaseMap")
    @Select("select id, name, preview_path, screen_type, flush_time, cards, ok_cards, template_id ,report_id from meeting where id = #{id}")
    MeetingEntity selectMeetingByPrimaryKey(String id);

    @ResultMap("MeetingCardsMap")
    @Select("<script>" +
            "select id, meeting_id, card_id, card_mac, ser_id, user_id, string_blocks, card_name, status, update_time from meeting_cards where id in " +
            "<foreach collection=\"ids\" item=\"id\" separator=\",\" open=\"(\" close=\")\">" +
            " #{id}" +
            "</foreach>" +
            "</script>"
    )
    List<MeetingCardsEntity> selectMeetingCardsByIds(List<String> ids);


    @ResultMap("MeetingCardsMap")
    @Select("<script>" +
            "select id, meeting_id, card_id, card_mac, ser_id, user_id, string_blocks, card_name, status, update_time from meeting_cards where meeting_id =#{meetingId} " +
            "</script>"
    )
    List<MeetingCardsEntity> selectMeetingCardsByMeetingIds(String meetingId);

    @ResultMap("MeetingCardsMap")
    @Select("<script>" +
            "select id, meeting_id, card_id, card_mac, ser_id, user_id, string_blocks, card_name, status, update_time from meeting_cards where meeting_id =#{meetingId}  and card_mac =#{mac}" +
            "</script>"
    )
    MeetingCardsEntity selectMeetingCardsByMeetingIdsAndMac(String meetingId,String mac);



    @Update("update meeting_cards set status = #{status} " +
            "where update_time ${operator} #{checkpointTime} and ser_id is not NULL and status in ('start','refreshing')")
    int updateMeetingCardsStatusByTimeout(String status, LocalDateTime checkpointTime, String operator);

    @Select("select count(id) from meeting where user_id=#{userId}")
    int count(String userId);


    @Select("select  meeting_id from `meeting_cards`  where card_mac = #{mac} order by create_time DESC limit 1")
    String selectUUIDNewInDb(String mac);


    @Update("update meeting set report_id=#{uuid}  " +
            " where id = #{id} ")
    int updateReportId(String uuid,String id);

}
