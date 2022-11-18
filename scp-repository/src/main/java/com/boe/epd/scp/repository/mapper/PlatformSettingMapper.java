package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.PlatformSettingEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

/**
 * @author JessieLzx
 * @since 2022/2/8
 */
@Repository
@Mapper
public interface PlatformSettingMapper {

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id")
    })
    @Select("select id, user_id, title, logo from platform_setting where user_id = #{userId}")
    PlatformSettingEntity selectByUserId(String userId);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "logo", column = "logo")
    })
    @Select("select id, user_id, title, logo from platform_setting where user_id = #{userId}")
    PlatformSettingEntity selectAllByUserId(String userId);

    @Insert("insert into platform_setting (title, logo, user_id, create_time) " +
            "values (#{title}, #{logo}, #{userId}, #{createTime})")
    int insert(PlatformSettingEntity entity);

    @Update("update platform_setting set title = #{title}, logo = #{logo}, create_time = #{createTime} where id = #{id}")
    int update(PlatformSettingEntity entity);

}
