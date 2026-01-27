package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.conference.DoorplateBo;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.qo.WifiDeviceListQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper

public interface DoorplateMapper {

    @Insert("insert into doorplate (`name`, mac, create_time, create_by, user_id, update_time, update_user_id, battery, rssi, report_time,epdsize) " +
            "values (#{name}, #{mac}, #{createTime}, #{createBy}, #{userId}, #{createTime}, #{userId}, #{battery}, #{rssi}, #{reportTime}, #{epdsize})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DoorplateEntity entity);



    @Update("<script>" +
            "UPDATE doorplate " +
            "SET offline = 1 " +
            "WHERE mac IN " +
            "<foreach collection='mac' item='m' open='(' separator=',' close=')'>" +
            "#{m}" +
            "</foreach>" +
            "</script>")
    int updateOfflineByMac(List<String> mac);

    /**
     * 更新与设备本身无关的属性
     * @param id
     * @param name
     * @return
     */
    @Update("update doorplate set `name` = #{name}, update_time = now(), update_user_id = #{updateUserId}" +
            " where id = #{id}")
    int update(@Param("id") Integer id, @Param("name") String name, @Param("updateUserId") String updateUserId);

    @Update("update doorplate set `version` = #{version}, update_time = now() where mac = #{mac}")
    int updateVersion(@Param("mac") String mac,@Param("version") String version);
    /**
     * 更新mac并清空设备上报信息
     * @return
     */
    @Update("update doorplate set mac = #{mac}, update_time = now(), " +
            " epdsize = null, version = null, rssi = null, battery = null, temperature = null, report_time = null " +
            " where id = #{id}")
    int updateMac(@Param("id") Integer id, @Param("mac")String mac);

    /**
     * 更新设备本身的属性
     * @param entity
     * @return
     */
    @Update("<script>" +
            "update doorplate " +
            "set " +
            "  <if test='version != null'>`version` = #{version},</if>" +
            "  report_time = now()" +
            "  <if test='rssi != null'>, rssi = #{rssi}</if>" +
            "  <if test='battery != null'>, battery = #{battery}</if>" +
            "  <if test='temperature != null'>, temperature = #{temperature}</if>" +
            "  <if test='epdsize != null'>, epdsize = #{epdsize}</if> " +
            ", offline = 0 " +
            "where mac = #{mac}" +
            "</script>")
    int updateDeviceInfoByMac(DoorplateEntity entity);

    @Results(id = "DoorplateResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "mac", column = "mac"),
            @Result(property = "epdsize", column = "epdsize"),
            @Result(property = "version", column = "version"),
            @Result(property = "rssi", column = "rssi"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "temperature", column = "temperature"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "updateUserId", column = "update_user_id"),
    })
    @Select("select * from doorplate where id = #{id}")
    DoorplateEntity selectById(Integer id);


    @Results(id = "DoorplateResultMap1", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "mac", column = "mac"),
            @Result(property = "epdsize", column = "epdsize"),
            @Result(property = "version", column = "version"),
            @Result(property = "rssi", column = "rssi"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "temperature", column = "temperature"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "userId", column = "user_id"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "updateUserId", column = "update_user_id"),
    })
    @Select("select * from doorplate where mac = #{mac}")
    DoorplateEntity selectByMac(String mac);
    @Results(id = "DoorplateBoResultMap",
            value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "mac", column = "mac"),
            @Result(property = "epdsize", column = "epdsize"),
            @Result(property = "rssi", column = "rssi"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "version", column = "version"),
    })
    @Select("<script>"+
                "select id, `name`, mac, epdsize, rssi, battery, report_time, create_by, version, " +
                " (select `status` from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as state, " +
                " (select update_time from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as updateTime " +
                " from doorplate d" +
                " where 1 = 1 "+
                " <if test='mac != null'> and mac like concat('%',#{mac},'%') </if>" +
                " <if test='epdsize != null and epdsize.size > 0'> " +
                "and epdsize in " +
                "   <foreach item='item' index='index' collection='epdsize' open='(' separator=', ' close=')'> +\n" +
                "           #{item} \n" +
                "   </foreach> " +
                "</if>" +
                " <if test='name != null and name != \"\"'> and `name` like concat('%',#{name},'%') </if>" +
                " <if test='devStatus != null and devStatus == 0'> and (report_time is null or report_time &lt; date_add(now(), interval -10 minute)) </if>" +
                " <if test='devStatus != null and devStatus == 1'> and report_time >= date_add(now(), interval -10 minute) </if>" +
                " <if test=\"userIds != null and userIds.size()>0\">" +
                "   and user_id in " +
                "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
                "     #{item}" +
                "   </foreach> " +
                " </if>" +
            "</script>")
    List<DoorplateBo> selectList(WifiDeviceListQo qo);


    @ResultMap("DoorplateBoResultMap")
    @Select("<script>"+
            "select id, `name`, mac, epdsize, rssi, battery, report_time, create_by, version, offline, " +
            " (select `status` from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as state, " +
            " (select update_time from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as updateTime " +
            " from doorplate d" +
            " where 1 = 1 "+
            " <if test='mac != null'> and mac like concat('%',#{mac},'%') </if>" +
            " <if test='epdsize != null and epdsize.size > 0'> " +
            "and epdsize in " +
            "   <foreach item='item' index='index' collection='epdsize' open='(' separator=', ' close=')'> +\n" +
            "           #{item} \n" +
            "   </foreach> " +
            "</if>" +
            " <if test='name != null and name != \"\"'> and `name` like concat('%',#{name},'%') </if>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "</script>")
    List<DoorplateBo> selectListNew(WifiDeviceListQo qo);

    @Select("<script>"+
            "select id, `name`, mac, epdsize, rssi, battery, report_time, create_by, version, offline, " +
            " (select `status` from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as state, " +
            " (select update_time from upgrade_history where mac=d.mac ORDER BY update_time desc limit 1) as updateTime " +
            " from doorplate d" +
            " where 1 = 1 "+
            " <if test='mac != null'> and mac=#{mac} </if>" +
            " <if test='epdsize != null and epdsize.size > 0'> " +
            "and epdsize in " +
            "   <foreach item='item' index='index' collection='epdsize' open='(' separator=', ' close=')'> +\n" +
            "           #{item} \n" +
            "   </foreach> " +
            "</if>" +
            " <if test='name != null and name != \"\"'> and `name` like concat('%',#{name},'%') </if>" +
            " <if test=\"userIds != null and userIds.size()>0\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if>" +
            "</script>")
    List<DoorplateBo> selectListPlatform(WifiDeviceListQo qo);

    @Delete("delete from doorplate where id = #{id}")
    int delete(Integer id);

    @Delete("<script>" +
            "delete from doorplate where " +
            "   id in " +
            "   <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</script>")
    int deleteByIds(@Param("ids") List<Integer> ids);

    @Delete("delete from doorplate where user_id = #{userId}")
    int deleteByUser(String userId);

    @Select("select ifnull(count(1), 0) from doorplate where mac = #{mac} limit 1")
    Integer countByMac(@Param("mac")String mac);

    @Select("select * from doorplate where id in (" +
            "select doorplate_id from conferenceroom_doorplates where conference_room_id = #{conferenceRoomId})")
    @ResultMap("DoorplateResultMap")
    List<DoorplateEntity> selectByConferenceRoomId(Integer conferenceRoomId);

    @Delete("delete from doorplate where mac = #{mac}")
    int deleteByMac(String mac);
}
