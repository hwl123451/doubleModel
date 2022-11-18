package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.card.DeviceInfoBo;
import com.boe.epd.scp.repository.entity.ConferenceRoomCardsEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/19 9:45
 */
@Repository
@Mapper
public interface ConferenceRoomCardsMapper {

    @Delete("<script>" +
            "delete from conferenceroom_cards " +
            "<where>" +
            " conference_room_id = #{conferenceRoomId} " +
            "<if test=\"cardId != null and cardId != ''\">" +
            " and card_id = #{cardId} " +
            "</if>" +
            "</where>" +
            "</script>"
    )
    int deleteByRoomId(Integer conferenceRoomId, String cardId);

    @Insert("<script>" +
            "insert into conferenceroom_cards (conference_room_id, card_id, create_time) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.conferenceRoomId}, #{item.cardId}, #{item.createTime}) " +
            "</foreach>" +
            "</script>"
    )
    int insert(List<ConferenceRoomCardsEntity> entities);

    @Select("select card_id from conferenceroom_cards where conference_room_id = #{conferenceRoomId}")
    List<String> selectCardIdsByConferenceRoomId(Integer conferenceRoomId);

    @Select("select count(card_id) from conferenceroom_cards where card_id = #{cardId}")
    Integer selectByCardId(String cardId);

    @Select("select distinct c.id, c.mac,c.name, f.`status` from card c LEFT JOIN conferenceroom_cards_flush f on c.mac=f.card_mac and" +
            " f.conference_id=#{conferenceId} where c.id in (" +
            "select card_id from conferenceroom_cards where conference_room_id = (select room_id from conference where id=#{conferenceId}))")
    List<DeviceInfoBo> selectCardDoorplateInfoByConferenceId(Integer conferenceId);

    @Select("select distinct d.id, d.mac,d.name, f.`status` from doorplate d LEFT JOIN conferenceroom_doorplates_flush f on d.mac=f.doorplate_mac and" +
            " f.conference_id=#{conferenceId} where d.id in (" +
            "select doorplate_id from conferenceroom_doorplates where conference_room_id = (select room_id from conference where id= #{conferenceId}))")
    List<DeviceInfoBo> selectWifiDoorplateInfoByConferenceId(Integer conferenceId);

    @Delete("delete from conferenceroom_cards where card_Id = #{cardId}")
    int deleteByCardId(String cardId);
}
