package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsFlushEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/19 9:45
 */
@Repository
@Mapper
public interface ConferenceRoomCardsFlushMapper {

    @Insert("insert into conferenceroom_cards_flush (conference_room_id, card_mac, status, ser_id, create_time) " +
            "values (#{conferenceRoomId}, #{cardMac}, #{status}, #{serId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceRoomCardsFlushEntity entity);

    @Insert("<script>" +
            "insert into conferenceroom_cards_flush (conference_room_id, conference_id, card_mac, status, ser_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.conferenceRoomId}, #{item.conferenceId}, #{item.cardMac}, #{item.status}, #{item.serId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    void insertList(List<ConferenceRoomCardsFlushEntity> entities);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "conferenceRoomId", column = "conference_room_id"),
            @Result(property = "cardMac", column = "card_mac"),
            @Result(property = "status", column = "status"),
            @Result(property = "serId", column = "ser_id"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    @Select("select id, conference_room_id, card_mac, status, ser_id, create_time, update_time from conferenceroom_cards_flush " +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    ConferenceRoomCardsFlushEntity selectByCardMacSerId(String cardMac, String serId);

    @Update("update conferenceroom_cards_flush set status = #{status},  update_time = #{updateTime}" +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    void updateStatusByCardMacSerId(ConferenceRoomCardsFlushEntity entity);

    @Update("update conferenceroom_cards_flush set status = #{status},  update_time = #{updateTime}" +
            " where ser_id = #{serId}")
    void updateStatusBySerId(ConferenceRoomCardsFlushEntity entity);
}
