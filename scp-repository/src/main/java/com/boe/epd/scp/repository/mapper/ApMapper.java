package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.ap.ApBo;
import com.boe.epd.scp.repository.entity.ApEntity;
import com.boe.epd.scp.repository.qo.ApQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/19 15:42
 */
@Repository
@Mapper
public interface ApMapper {

    @Insert(" insert into ap (id, imei, tips, user_id, create_time) values (#{id}, #{imei}, #{tips}, #{userId}, #{createTime}) " +
            " on duplicate key update " +
            " tips = #{tips} ")
    int insertOrUpdate(ApEntity entity);

    @Delete("<script>" +
            "delete from ap where id in " +
            "<foreach collection=\"ids\" item=\"id\" index=\"index\" open=\"(\" close=\")\" separator=\",\">" +
            " #{id} " +
            "</foreach>" +
            "</script>"
    )
    int deleteById(List<String> ids);

    @Update("update ap set tips = #{tips} where id = #{id}")
    int updateById(String id, String tips);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "tips", column = "tips"),
            @Result(property = "v", column = "v"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "userName", column = "username")
    })
    @Select("<script>" +
            " select a.id, a.imei, a.tips, a.v, a.report_time, a.user_id, a.create_time, u.username from ap a " +
            " left join user u on a.user_id = u.id " +
            "<where>" +
            " <if test=\"ids != null\">" +
            " and a.id in " +
            " <foreach collection=\"ids\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "<if test=\"imei != null and imei != ''\">" +
            " and a.imei like concat('%', #{imei}, '%') " +
            "</if>" +
            "<if test=\"status != null\">" +
            "<choose>" +
            "<when test=\"status == 1\">" +
            " and a.report_time &gt;= date_sub(now(), interval 10 minute) " +
            "</when>" +
            "<otherwise>" +
            " and (a.report_time &lt; date_sub(now(), interval 10 minute) or report_time is null) " +
            "</otherwise>" +
            "</choose>" +
            "</if>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            " and a.user_id in " +
            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "<if test=\"tips != null and tips != ''\">" +
            " and a.tips like concat('%', #{tips}, '%') " +
            "</if>" +
            "</where>" +
            " order by a.create_time desc" +
            "</script>"
    )
    List<ApBo> list(ApQo qo);

    @Select("<script>" +
            " select a.id, a.imei, a.tips, a.v, a.report_time, a.user_id, a.create_time, u.username from ap a " +
            " left join user u on a.user_id = u.id " +
            "<where>" +
            " <if test=\"ids != null\">" +
            " and a.id in " +
            " <foreach collection=\"ids\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "<if test=\"imei != null and imei != ''\">" +
            " and a.imei= #{imei} " +
            "</if>" +
            "<if test=\"status != null\">" +
            "<choose>" +
            "<when test=\"status == 1\">" +
            " and a.report_time &gt;= date_sub(now(), interval 10 minute) " +
            "</when>" +
            "<otherwise>" +
            " and (a.report_time &lt; date_sub(now(), interval 10 minute) or report_time is null) " +
            "</otherwise>" +
            "</choose>" +
            "</if>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            " and a.user_id in " +
            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "<if test=\"tips != null and tips != ''\">" +
            " and a.tips like concat('%', #{tips}, '%') " +
            "</if>" +
            "</where>" +
            " order by a.create_time desc" +
            "</script>"
    )
    List<ApBo> listPlatform(ApQo qo);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "tips", column = "tips")
    })
    @Select("select id, imei, tips from ap where id = #{id}")
    ApEntity select(String id);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "userId", column = "user_id")
    })
    @Select("select id, imei, user_id from ap where imei = #{imei}")
    ApEntity selectByImei(String imei);

    @Insert("<script>" +
            "insert into ap (id, imei, create_time, report_time, v) values (#{id}, #{imei}, #{createTime}, #{reportTime}, #{v})" +
            " on duplicate key update " +
            " report_time = values(report_time)," +
            " v = values(v)" +
            "</script>")
    void upsert(ApEntity entity);

    @Select("select imei from ap")
    List<String> selectAllImeis();

    @Select("select id,imei from ap where user_id = #{userId}")
    List<ApBo> selectByUser(String userId);

    @Select("<script>" +
            "select imei from ap " +
            " where user_id in " +
            " <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    List<String> selectAllApMacsByUserIds(List<String> userIds);
}
