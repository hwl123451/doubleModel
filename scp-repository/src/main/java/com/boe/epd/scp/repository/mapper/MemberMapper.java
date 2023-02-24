package com.boe.epd.scp.repository.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 10064858
 * @date 2023/2/24 10:46
 */
@Repository
@Mapper
public interface MemberMapper {

    @Select("select id from group_info where user_id = #{userId}")
    List<String> selectGroupIdsByUser(String userId);

    @Delete("<script>" +
            "delete from group_info " +
            "where id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteGroupByIds(List<String> ids);

    @Delete("<script>" +
            "delete from member_info " +
            "where group_id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int deleteMemberInfoByGroupIds(List<String> ids);
}
