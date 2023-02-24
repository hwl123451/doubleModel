package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.user.UserBindingBo;
import com.boe.epd.scp.repository.bo.user.UserBo;
import com.boe.epd.scp.repository.entity.UserEntity;
import com.boe.epd.scp.repository.qo.UserQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/26 11:09
 */
@Repository
@Mapper
public interface UserMapper {

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username")
    })
    @Select("select id, username from user where username = #{username}")
    UserEntity selectByUsername(String username);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username"),
            @Result(property = "password", column = "password")
    })
    @Select("select id, username, password from user where username = #{username}")
    UserEntity selectUserByUsername(String username);

    @Results(id = "UserBaseMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username"),
            @Result(property = "roleId", column = "role_id"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "userId", column = "user_id"),
    })

    @Select("select id, username, role_id, create_by, user_id from user where id = #{id}")
    UserEntity selectEntityById(String id);

    @Update("<script>" +
            "update user set user_id = null, create_by = null where id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int resetParent(List<String> ids);


    @Results(id = "UserBaseMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username"),
            @Result(property = "roleId", column = "role_id"),
            //@Result(property = "realName", column = "real_name"),
            //@Result(property = "phone", column = "phone"),
            @Result(property = "remark1", column = "remark1"),
            @Result(property = "remark2", column = "remark2"),
    })
    //@Select("select id, username, role_id, real_name, phone from user where id = #{id}")
    @Select("select id, username, role_id, remark1, remark2 from user where id = #{id}")
    UserBo selectById(String id);


    @ResultMap("UserBaseMap")
/*    @Select("<script>" +
            " select id, username, role_id, real_name, phone from user " +
            "<where>" +
            "<if test=\"roleId != null and roleId != ''\">" +
            " and role_id = #{roleId} " +
            "</if>" +
            "<if test=\"username != null and username != ''\">" +
            " and username like concat('%', #{username}, '%') " +
            "</if>" +
            " <if test=\"userIds != null\">" +
            " and user_id in " +
            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )*/
    @Select("<script>" +
            " select id, username, role_id, remark1, remark2 from user " +
            "<where>" +
            "<if test=\"roleId != null and roleId != ''\">" +
            " and role_id = #{roleId} " +
            "</if>" +
            "<if test=\"username != null and username != ''\">" +
            " and username like concat('%', #{username}, '%') " +
            "</if>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            " and user_id in " +
            " <foreach collection=\"userIds\" item=\"item\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{item}" +
            " </foreach> " +
            " </if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<UserBo> list(UserQo qo);

    /* @Insert("insert into user (id, enabled, password, role, username, create_time, real_name, phone, role_id, user_id, create_by) " +
             "values (#{id}, 1, #{password}, #{role}, #{username}, #{createTime}, #{realName}, #{phone}, #{roleId}, #{userId}, #{createBy})")*/
    @Insert("insert into user (id, enabled, password, role, username, create_time, remark1, remark2, role_id, user_id, create_by) " +
            "values (#{id}, 1, #{password}, #{role}, #{username}, #{createTime}, #{remark1}, #{remark2}, #{roleId}, #{userId}, #{createBy})")
    int insert(UserEntity entity);

    /*    @Insert("<script>" +
                "insert into user (id, enabled, password, role, username, create_time, real_name, phone, role_id, user_id, create_by) values " +
                "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
                " (#{item.id}, 1, #{item.password}, #{item.role}, #{item.username}, #{item.createTime}, #{item.realName}, #{item.phone}, #{item.roleId}, #{item.userId}, #{item.createBy}) " +
                "</foreach>" +
                "</script>"
        )*/
    @Insert("<script>" +
            "insert into user (id, enabled, password, role, username, create_time, remark1, remark2, role_id, user_id, create_by) values " +
            "<foreach collection=\"entities\" item=\"item\" separator=\",\">" +
            " (#{item.id}, 1, #{item.password}, #{item.role}, #{item.username}, #{item.createTime}, #{item.remark1}, #{item.remark2}, #{item.roleId}, #{item.userId}, #{item.createBy}) " +
            "</foreach>" +
            "</script>"
    )
    int insertBatch(List<UserEntity> entities);

    /*
    外键关联authorization表，删除用户时，自动解绑上下级关系
     */
    @Delete("delete from user where id = #{id}")
    int delete(String id);


    @Delete("<script>" +
            " delete from user where id in " +
            "<foreach collection='ids' item='id' open='(' close=')' separator=','>" +
            " #{id} " +
            "</foreach>" +
            "</script>")
    int deleteBatch(List<String> ids);

    //@Update("update user set role = #{role}, real_name = #{realName}, phone = #{phone} where username = #{username}")
    @Update("update user set role = #{role}, remark1 = #{remark1}, remark2 = #{remark2} where username = #{username}")
    int update(UserEntity entity);

    @Update("update user set password = #{password} where id = #{id}")
    int updatePassword(String id, String password);

    //@Update("update user set real_name = #{realName}, phone = #{phone}, password = #{password} where id = #{id}")
    @Update("update user set remark1 = #{remark1}, remark2 = #{remark2}, password = #{password} where id = #{id}")
    int personalSetting(UserEntity entity);

    @Select("<script>" +
            " select username from user where username in " +
            "<foreach collection=\"usernameList\" item=\"username\" index=\"index\" open=\"(\" close=\")\" separator=\",\">" +
            " #{username} " +
            "</foreach>" +
            "</script>"
    )
    List<String> listByUsernameList(List<String> usernameList);

    /*    @Results(value = {
                @Result(property = "id", column = "id"),
                @Result(property = "username", column = "username"),
                @Result(property = "role", column = "role"),
                @Result(property = "realName", column = "real_name"),
                @Result(property = "phone", column = "phone"),
                @Result(property = "password", column = "password"),
                @Result(property = "roleId", column = "role_id"),
        })
        @Select("select id, username, role, real_name, phone, password, role_id from user where username = #{username}")*/
    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username"),
            @Result(property = "role", column = "role"),
            @Result(property = "remark1", column = "remark1"),
            @Result(property = "remark2", column = "remark2"),
            @Result(property = "password", column = "password"),
            @Result(property = "roleId", column = "role_id"),
    })
    @Select("select id, username, role, remark1, remark2, password, role_id from user where username = #{username}")
    UserEntity selectAllInfoByUserName(String id);

    @Results(value = {
            @Result(property = "id", column = "id"),
            @Result(property = "username", column = "username"),
            @Result(property = "binded", column = "binded")
    })
    @Select("<script>select id,role_id as roleId, username,CASE IFNULL(user_id,'0') WHEN '0' THEN 0 ELSE 1 END as binded from user where" +
            " username = #{username} and role_id=3</script>")
    UserBindingBo search(String username);

    @Update("update user set user_id=#{platformAdminId} where id=#{normalAdminId}")
    int bind(@Param("platformAdminId") String platformAdminId,@Param("normalAdminId") String normalAdminId);

    @Update("update user set user_id=NULL where id = #{userId}")
    int unbind(String userId);

    @Select("select count(id) from authorization where user_id= #{userId}")
    int isBinded(String userId);

    @Select("<script>" +
            " select id, username, role_id roleId, remark1, remark2 from user " +
            "<where>" +
            " <if test=\"ids != null and ids.size()>0\">" +
            " and id in " +
            " <foreach collection=\"ids\" item=\"id\" index=\"index\" open=\"(\" close=\")\" separator=\",\"> " +
            " #{id}" +
            " </foreach> " +
            " </if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<UserBo> listByIds(List<String> ids);
}
