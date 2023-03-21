package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.template.TemplateBo;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.qo.TemplateQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/19
 */
@Repository
@Mapper
public interface TemplateMapper {

    @Insert("insert into template (id, `name`, blocks, screen_type, height, width, `path`, create_time, user_id, color_name) " +
            "values (#{id}, #{name}, #{blocks}, #{screenType}, #{height}, #{width}, #{path}, #{createTime}, #{userId}, #{colorName})")
    int insert(TemplateEntity entity);

    @Update("update template set `name` = #{name}, blocks = #{blocks}, `path` = #{path} where id = #{id}")
    int update(TemplateEntity entity);

    @Delete("delete from template where user_id = #{userId}")
    int deleteByUser(String userId);

    @Delete("delete from template where id = #{id}")
    int deleteById(String id);

    //    @Results(value = {
//            @Result(property = "id", column = "id", id = true),
//            @Result(property = "name", column = "name"),
//            @Result(property = "screenType", column = "screen_type"),
//            @Result(property = "height", column = "height"),
//            @Result(property = "width", column = "width"),
//            @Result(property = "path", column = "path"),
//            @Result(property = "blocks", column = "blocks"),
//            @Result(property = "isShared", column = "is_shared")
//    })
    @Select("<script>" +
            " select d.id, d.`name`, d.blocks, d.screen_type as screenType, d.height, d.width, d.`path`, " +
            "d.user_id as userId,d.common, d.color_name as colorName, p.is_shared as isShared " +
            "from template d left join picture_library p on d.path = p.path " +
            "<where>" +
            " <if test=\"userIds != null\">" +
            "   and d.user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"name != null and name != ''\">" +
            " and d.`name` like concat('%', #{name,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"screenType != null and screenType != ''\">" +
            " and d.screen_type like concat('%', #{screenType,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"path != null and path != ''\">" +
            " and d.path = #{path,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by d.create_time desc " +
            "</script>"
    )
    List<TemplateBo> list(TemplateQo qo);

    @ResultMap("TemplateResultMap")
    @Select("select id, `name`, blocks, screen_type, height, width, `path`, user_id from template " +
            " where id in (select template_id from conference_booking where conference_id = #{conferenceId})")
    TemplateEntity selectByConferenceId(Integer conferenceId);

    @Results(id = "TemplateResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "path", column = "path"),
            @Result(property = "blocks", column = "blocks"),
            @Result(property = "height", column = "height"),
            @Result(property = "width", column = "width"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "screenType", column = "screen_type"),
    })
    @Select("select id, blocks, `path`, height, width, user_id, screen_type from template where id = #{id}")
    TemplateEntity selectById(String id);

    @Select("select d.id, d.blocks, d.`path`,d.height, d.width, d.user_id as userId, " +
            "d.screen_type as screenType, p.is_shared as isShared, d.color_name as colorName " +
            "from template d left join picture_library p on d.path = p.path " +
            "where d.id = #{id}")
    TemplateBo selectDetailById(String id);

    @Select("select t.id, t.`name`, t.blocks, t.screen_type as screenType, t.height, t.width, t.`path` from template t " +
            "left join meeting m on t.id = m.template_id where m.id = #{meetingId}")
    TemplateEntity selectByMeetingId(String meetingId);

    @Select("select id, blocks, create_time as createTime, height, name, path, screen_type as screenType, color_name as colorName, " +
            "user_id as userId, width, common from template  where common = true  and user_id = (select id from user where username = 'admin')")
    List<TemplateEntity> selectCommonsByAdminId();

    @Select("select count(*) from template where user_id = #{userId} and common = true")
    int countCommonByUserId(String userId);

    @Insert("<script>" +
            "insert into template (id, blocks, create_time, height, name, path, screen_type, user_id, width, color_name, common) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.id}, #{item.blocks}, #{item.createTime}, #{item.height}, #{item.name}, #{item.path}, #{item.screenType}, " +
            "#{item.userId}, #{item.width}, #{item.colorName}, #{item.common}) " +
            "</foreach>" +
            "</script>"
    )
    int insertBatch(@Param("entities") List<TemplateEntity> entities);

    @Select("select count(id) from template where user_id=#{userId}")
    int count(String userId);

    @Update("update template set common=1 where id=#{id}")
    int share(String id);

    @Update("update template set common=0 where id=#{id}")
    int unshare(String id);
}
