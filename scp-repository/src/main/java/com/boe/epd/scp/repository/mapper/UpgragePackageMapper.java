package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.UpgradePackageEntity;
import com.boe.epd.scp.repository.qo.UpgradePackageQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 12:21
 */
@Repository
@Mapper
public interface UpgragePackageMapper {
    @Insert({
            "<script>",
            "insert into upgrade_package (version, type, fileName, remark, user_id, create_time, update_time, is_valid,device_type",
            "<if test='fwType != null'>, fw_type</if>",
            ") values (#{version}, #{type}, #{fileName}, #{remark}, #{userId}, #{createTime}, #{updateTime}, #{isValid},#{deviceType}",
            "<if test='fwType != null'>, #{fwType}</if>",
            ")",
            "</script>"
    })
    int insert(UpgradePackageEntity entity);

    @Update("update upgrade_package set version = #{version}, type = #{type}, fileName = #{fileName},remark=#{remark},update_time=#{updateTime},is_valid=#{isValid} where version = #{version}")
    int updateByVersion(UpgradePackageEntity entity);

    @Update("update upgrade_package set is_valid = #{valid}  where id = #{id}")
    int setValid(@Param("id") Integer id,@Param("valid") Integer valid);

    @Select("select count(version) from upgrade_package where version = #{version}")
    int versionCheck(String version);

    @Select("<script>" +
            " select id,version, type, fileName, remark, user_id as userId, create_time as createTime, update_time as updateTime,is_valid as isValid from upgrade_package" +
            "<where>" +
            "type IN ('A','B','C','D') " +
            " <if test=\"userIds != null\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"version != null and version != ''\">" +
            " and version = #{version,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"type != null and type != ''\">" +
            " and type = #{type,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<UpgradePackageEntity> page(UpgradePackageQo qo);


    @Select("<script>" +
            " select id,version, type, fileName, remark, user_id as userId, create_time as createTime, update_time as updateTime,is_valid as isValid from upgrade_package" +
            "<where>" +
            "device_type='double'" +
            " <if test=\"userIds != null\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"version != null and version != ''\">" +
            " and version = #{version,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"type != null and type != ''\">" +
            " and type = #{type,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<UpgradePackageEntity> page1(UpgradePackageQo qo);

    @Select("<script>" +
            " select id,version, type, fileName, remark, user_id as userId, create_time as createTime, update_time as updateTime,is_valid as isValid from upgrade_package" +
            "<where> is_valid=1" +
            " <if test=\"userIds != null\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "<if test=\"version != null and version != ''\">" +
            " and version = #{version,jdbcType=VARCHAR} " +
            "</if>" +
            "<if test=\"type != null and type != ''\">" +
            " and type = #{type,jdbcType=VARCHAR} " +
            "</if>" +
            "</where>" +
            " order by create_time desc" +
            "</script>"
    )
    List<UpgradePackageEntity> list(UpgradePackageQo qo);

    @Results(
            id = "upgradePackageMap",
            value = {
                    @Result(column = "fw_type", property = "fwType"),

            })
    @Select("select id,version, type, fileName, remark, user_id,fw_type as userId, create_time as createTime, update_time as updateTime,is_valid as isValid from upgrade_package where id=#{id}")
    UpgradePackageEntity selectById(Integer id);

}
