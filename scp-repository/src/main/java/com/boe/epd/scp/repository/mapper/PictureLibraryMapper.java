package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.PictureLibraryEntity;
import com.boe.epd.scp.repository.qo.PictureLibraryQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/2/15 16:52
 */
@Repository
@Mapper
public interface PictureLibraryMapper {

    @Insert("insert into picture_library (name, path, is_shared, size, user_id, create_by, create_time, update_by, update_time) " +
            "values (#{name}, #{path}, #{isShared}, #{size}, #{userId}, #{createBy}, #{createTime}, #{updateBy}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    Integer insert(PictureLibraryEntity entity);

    @Results(id = "PictureLibraryBaseMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "name", column = "name"),
            @Result(property = "path", column = "path"),
            @Result(property = "isShared", column = "is_shared"),
            @Result(property = "size", column = "size"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateBy", column = "update_by"),
            @Result(property = "updateTime", column = "update_time")
    })
    @Select("<script>" +
            " select id, name, path, is_shared, size, user_id, create_by, create_time, update_by, update_time from picture_library " +
            "<where>" +
            "<if test=\"id != null\">" +
            " and id != #{id} " +
            "</if>" +
            "<if test=\"name != null and name != ''\">" +
            " and name = #{name} " +
            "</if>" +
            "<if test=\"path != null and path != ''\">" +
            " and path = #{path} " +
            "</if>" +
            "<if test=\"isShared != null\">" +
            " and is_shared = #{isShared} " +
            "</if>" +
            "<if test=\"userId != null and userId != ''\">" +
            " and user_id = #{userId} " +
            "</if>" +
            "</where>" +
            "</script>"
    )
    PictureLibraryEntity isExist(PictureLibraryQo qo);

    @Update("<script>" +
            " update picture_library " +
            "<set> " +
            "<if test=\"name != null and name != ''\">" +
            " `name` = #{name}, " +
            "</if>" +
            "<if test=\"path != null and path != ''\">" +
            " `path` = #{path}, " +
            "</if>" +
            "<if test=\"isShared != null\">" +
            " is_shared = #{isShared}, " +
            "</if>" +
            "<if test=\"updateBy != null and updateBy != ''\">" +
            " update_by = #{updateBy}, " +
            "</if>" +
            "<if test=\"updateTime != null\">" +
            " update_time = #{updateTime}, " +
            "</if>" +
            "</set> " +
            "where id = #{id} " +
            "</script>"
    )
    int updateByPrimaryKey(PictureLibraryEntity entity);

    @ResultMap("PictureLibraryBaseMap")
    @Select(" select id, name, path, is_shared, size, user_id, create_by, create_time, update_by, update_time from picture_library where id = #{id} ")
    PictureLibraryEntity selectByPrimaryKey(Integer id);

    @Delete("delete from picture_library where id = #{id}")
    int deleteByPrimaryKey(Integer id);

    @ResultMap("PictureLibraryBaseMap")
    @Select("<script>" +
            " select id, name, path, is_shared, size, user_id, create_by, create_time, update_by, update_time from picture_library " +
            "<where>" +
            "<if test=\"name != null and name != ''\">" +
            " and name like concat('%', #{name}, '%') " +
            "</if>" +
            " <if test=\"userId != null and userId != ''\">" +
            " and user_id = #{userId} " +
            " </if> " +
            " <if test=\"size != null and size != ''\">" +
            " and size = #{size} " +
            " </if> " +
            " and is_shared = #{isShared} " +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<PictureLibraryEntity> list(PictureLibraryQo qo);

    @ResultMap("PictureLibraryBaseMap")
    @Select("<script>" +
            " select id, name, path, is_shared, size, user_id, create_by, create_time, update_by, update_time from picture_library " +
            "<where>" +
            " (user_id = #{userId} or is_shared = 1) " +
            "<if test=\"name != null and name != ''\">" +
            " and name like concat('%', #{name}, '%') " +
            "</if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<PictureLibraryEntity> listAvailable(PictureLibraryQo qo);

    @Select("select count(*) from picture_library where user_id = #{userId} and is_shared = 0")
    int count(String userId);

    @Delete("delete from picture_library where user_id = #{userId}")
    int deleteByUser(String userId);
}
