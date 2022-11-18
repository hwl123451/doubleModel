package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceCardsFlushEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface ConferenceCardsFlushMapper {

    @Insert("insert into conference_cards_flush (conference_id, card_mac, status, ser_id, create_time) " +
            "values (#{conferenceId}, #{cardMac}, #{status}, #{serId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceCardsFlushEntity entity);

    @Insert("<script>" +
            "insert into conference_cards_flush (conference_id, card_mac, status, ser_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.conferenceId}, #{item.cardMac}, #{item.status}, #{item.serId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    void insertList(List<ConferenceCardsFlushEntity> entities);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "conferenceId", column = "conference_id"),
            @Result(property = "cardMac", column = "card_mac"),
            @Result(property = "status", column = "status"),
            @Result(property = "serId", column = "ser_id"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time")
    })
    @Select("select id, conference_id, card_mac, status, ser_id, create_time, update_time from conference_cards_flush " +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    ConferenceCardsFlushEntity selectByCardMacSerId(String cardMac, String serId);

    @Update("update conference_cards_flush set status = #{status},  update_time = #{updateTime}" +
            " where card_mac = #{cardMac} and ser_id = #{serId}")
    void updateStatusByCardMacSerId(ConferenceCardsFlushEntity entity);

    @Update("update conference_cards_flush set status = #{status},  update_time = #{updateTime}" +
            " where ser_id = #{serId}")
    void updateStatusBySerId(ConferenceCardsFlushEntity entity);

    @Update("update conference_cards_flush set status = #{status} " +
            "where update_time ${operator} #{checkpointTime} and ser_id is not NULL and status in ('start','refreshing')")
    int updateStatusByTimeout(String status, LocalDateTime checkpointTime, String operator);

}
