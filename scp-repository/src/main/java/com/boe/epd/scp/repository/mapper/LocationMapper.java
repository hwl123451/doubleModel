package com.boe.epd.scp.repository.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 10064858
 * @date 2023/2/24 10:56
 */
@Repository
@Mapper
public interface LocationMapper {
    @Select("select id from card_location where user_id = #{userId}")
    List<String> selectLocationIdsByUser(String userId);

    @Delete("<script>" +
            "delete from card_location " +
            "where id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteLocationByIds(List<String> ids);

    @Delete("<script>" +
            "delete from location_cards " +
            "where location_id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteLocationCardsByLocationIds(List<String> ids);
}
