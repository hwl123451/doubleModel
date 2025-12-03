package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.UpgradeHistoryEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/13 9:02
 */
@Repository
@Mapper
public interface UpgradeHistoryMapper {
    @Insert({
            "<script>",
            "insert into upgrade_history (mac, version, user_id, create_time, update_time, status",
            "<if test='upgradePackageId != null'>, upgrade_package_id</if>",
            ") values (#{mac}, #{version}, #{userId}, #{createTime}, #{updateTime}, #{status}",
            "<if test='upgradePackageId != null'>, #{upgradePackageId}</if>",
            ")",
            "</script>"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UpgradeHistoryEntity entity);

    @Update("update upgrade_history set status=#{status},update_time= #{updateTime} where id=#{id}")
    int statusUpdate(@Param("status") Integer status, @Param("updateTime")LocalDateTime updateTime,@Param("id") Integer id);

    @Select("select id,mac,version, user_id, create_time, update_time,status from upgrade_history where mac=#{mac} order by create_time desc limit 1")
    UpgradeHistoryEntity selectByMac(String mac);


    @Select("select  upgrade_package_id from `upgrade_history`  where mac = #{mac} and id=#{cmdId}")
    Integer getUpgradePackageIdDoubleModel(String mac ,String cmdId);


    @Select("select  id from `upgrade_history`  where mac = #{mac} order by create_time DESC limit 1")
    String selectUUIDNewInDb(String mac);

    @Select("select `status` from `upgrade_history` where mac=#{mac} and id =#{cmdId}")
    Integer selectCmdReceiveByMacAndCmdId(String mac, String cmdId);
}
