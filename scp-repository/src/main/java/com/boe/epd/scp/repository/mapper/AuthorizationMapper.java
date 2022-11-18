package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.AuthorizationEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.IdNameEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface AuthorizationMapper {

    @Insert("insert into authorization (user_id, parent_user_id, role_id, create_time) " +
            "values (#{userId}, #{parentUserId}, #{roleId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuthorizationEntity entity);

    @Insert("<script>"+
            "insert into authorization (user_id, parent_user_id, role_id, create_time) " +
            "values " +
            " <foreach item='i' index='index' collection='entities' separator=', ' >" +
            " (#{i.userId}, #{i.parentUserId}, #{i.roleId}, #{i.createTime})" +
            " </foreach> " +
            "</script>")
    int insertBatch(@Param("entities") List<AuthorizationEntity> entities);

    @Select("select user_id from authorization where parent_user_id = #{parentUserId}")
    List<String> selectByParentUserId(String parentUserId);

    @Select("select a.user_id as id,u.username as name from authorization a left join user u on a.user_id = u.id " +
            " where a.parent_user_id = #{parentUserId} or u.id = #{parentUserId}")
    List<IdNameEntity> selectUserIdNameByParentUserId(String parentUserId);

    @Select("<script>"+
            "select user_id" +
            " from authorization " +
            " where parent_user_id in "+
            " <foreach item='item' index='index' collection='parentUserId' open='(' separator=', ' close=')'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    List<String> selectByParentUserIds(List<String> parentUserId);

    @Select("select parent_user_id from authorization where user_id = #{userId}")
    String selectParentUserIdByUserId(String userId);

    @Delete("delete from authorization where user_id = #{userId} and role_id=3")
    int deleteByUserId(String userId);

    @Select("select user_id from authorization where parent_user_id = #{parentUserId} and role_id=#{roleId}")
    List<String> selectByParentUserIdAndRoleId(String parentUserId,Integer roleId);
}
