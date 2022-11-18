package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.ConferenceCardsEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface ConferenceCardsMapper {

    @Insert("insert into conference_cards (conference_id, card_id, string_blocks, flush_status, create_time) " +
            "values (#{conferenceId}, #{cardId}, #{stringBlocks}, #{flushStatus}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConferenceCardsEntity entity);

    @Select("select card_id from conference_cards where conference_id = #{conferenceId}")
    List<String> selectCardIdsByConferenceId(Integer conferenceId);

    @Select("<script>"+
            "select card_id " +
            " from conference_cards " +
            " where conference_id in "+
            " <foreach item='item' index='index' collection='conferenceIds' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    List<String> selectCardIdsByConferenceIds(@Param("conferenceIds")List<Integer> conferenceIds);

    @Results(value = {
            @Result(property = "id",column = "id"),
            @Result(property = "conferenceId", column = "conference_id"),
            @Result(property = "cardId", column = "card_id"),
            @Result(property = "stringBlocks", column = "string_blocks"),
            @Result(property = "flushStatus", column = "flush_status"),
            @Result(property = "createTime", column = "create_time")
    })
    @Select("select id, conference_id, card_id, string_blocks, flush_status, create_time from conference_cards " +
            "where conference_id = #{conferenceId}")
    List<ConferenceCardsEntity> selectByConferenceId(Integer conferenceId);

    @Select("select conference_id from conference_cards where card_id = #{cardId} group by conference_id ")
    List<Integer> countByCardId(String cardId);
}
