package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateBo;
import com.boe.epd.scp.repository.bo.dooplatetemplate.DoorplateTemplateDetailBo;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.boe.epd.scp.repository.qo.DoorplateTemplateQo;
import org.apache.ibatis.annotations.*;
import org.apache.ibatis.type.JdbcType;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/18
 */
@Repository
@Mapper
public interface DoorplateTemplateMapper {

    @Insert("insert into doorplate_template (`name`, blocks, screen_type, height, width, `path`, create_time, user_id) " +
            "values (#{name}, #{blocks}, #{screenType}, #{height}, #{width}, #{path}, #{createTime}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DoorplateTemplateEntity entity);

    @Delete("delete from doorplate_template where id = #{id}")
    int deleteById(Integer id);

    @Delete("delete from doorplate_template where user_id = #{userId}")
    int deleteByUser(String userId);

    @Update("update doorplate_template set `name` = #{name}, screen_type = #{screenType}," +
            " height = #{height}, width = #{width}, blocks = #{blocks}, `path` = #{path}" +
            " where id = #{id}")
    int update(DoorplateTemplateEntity entity);


    @Select("<script>" +
            " select d.id, d.`name`, d.blocks, d.screen_type as screenType, d.height, d.width, d.`path`, d.user_id as userId,d.common, p.is_shared as isShared " +
            " from doorplate_template d left join picture_library p on d.path = p.path " +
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
            " and d.screen_type = #{screenType,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"path != null and path != ''\">" +
            " and d.path = #{path,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by d.create_time desc " +
            "</script>"
    )
    List<DoorplateTemplateBo> list(DoorplateTemplateQo qo);

    @Select("<script>" +
            " select d.id, d.`name`, d.blocks, d.screen_type as screenType, d.height, d.width, d.`path`, d.user_id as userId, p.is_shared as isShared " +
            " from doorplate_template d left join picture_library p on d.path = p.path " +
            "<where>" +
            " not exists (select * from conferenceroom_template where d.id = conferenceroom_template.doorplate_template_id) " +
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
            " and d.screen_type = #{screenType,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"path != null and path != ''\">" +
            " and d.path = #{path,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by d.create_time desc " +
            "</script>"
    )
    List<DoorplateTemplateBo> listBind(DoorplateTemplateQo qo);

    @Select(" select dt.id, dt.`name`, dt.blocks, dt.screen_type screenType, dt.height, dt.width, dt.`path`, dt.user_id userId from doorplate_template dt " +
            "left join conferenceroom_template ct on dt.id = ct.doorplate_template_id " +
            "where ct.conference_room_id = #{roomId} "
    )
    List<DoorplateTemplateEntity> listByRoomId(@Param("roomId") Integer roomId);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "screenType", column = "screen_type", jdbcType = JdbcType.VARCHAR),
            @Result(property = "path", column = "path"),
    })
    @Select("<script>" +
            " select id, screen_type, `path` from doorplate_template where id = #{id} " +
            "</script>"
    )
    DoorplateTemplateEntity selectById(@Param("id") Integer id);

    @Select("select d.id, d.blocks, d.`path`,d.height, d.width, d.user_id as userId, p.is_shared as isShared " +
            "from doorplate_template d left join picture_library p on d.path = p.path " +
            "where d.id = #{id}")
    DoorplateTemplateDetailBo selectDetailById(@Param("id") Integer id);

    @Update("update doorplate_template set `path` = #{path} where id = #{id}")
    void updatePathById(Integer id, String path);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "blocks", column = "blocks"),
            @Result(property = "height", column = "height"),
            @Result(property = "width", column = "width"),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "path", column = "path"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "common", column = "common")
    })
    @Select("select  id, blocks, height, `name`, screen_type, `path`, width, user_id, common from doorplate_template " +
            " where common = true  and user_id = (select id from user where username = 'admin')"
    )
    List<DoorplateTemplateEntity> selectCommonsByAdminId();

    @Select("select count(*) from doorplate_template where user_id = #{userId} and common = true")
    int countCommonByUserId(String userId);

    @Insert("<script>" +
            "insert into doorplate_template (blocks, create_time, height, name, path, screen_type, user_id, width, common) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.blocks}, #{item.createTime}, #{item.height}, #{item.name}, #{item.path}, #{item.screenType}, " +
            "#{item.userId}, #{item.width}, #{item.common}) " +
            "</foreach>" +
            "</script>"
    )
    int insertBatch(@Param("entities") List<DoorplateTemplateEntity> entities);

    @Select("select count(id) from doorplate_template where user_id=#{userId}")
    int count(String userId);

    @Update("update doorplate_template set common=1 where id=#{id}")
    int share(String id);

    @Update("update doorplate_template set common=0 where id=#{id}")
    int unshare(String id);
}
