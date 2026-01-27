package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.WifiAndBluetoothDeviceEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface WifiAndBluetoothDeviceMapper {

    @Results(
            id = "wifiAndBluetoothDeviceMap",
            value = {
                    @Result(column = "fw_version", property = "fwVersion"),
                    @Result(column = "fw_type", property = "fwType"),
                    @Result(column = "epd_size", property = "epdSize"),
                    @Result(column = "wifi_name", property = "wifiName"),
                    @Result(column = "ip_address", property = "ipAddress"),
                    @Result(column = "create_time", property = "createTime"),
                    @Result(column = "update_time", property = "updateTime"),
                    @Result(column = "keep_alive", property = "keepAlive"),
                    @Result(column = "report_time", property = "reportTime")

            })
    @Select("select * from `wifi_and_bluetooth_device` where mac = #{mac}")
    WifiAndBluetoothDeviceEntity getByMac(String mac);

    @Results(
            id = "wifiAndBluetoothDeviceMap1",
            value = {
                    @Result(column = "fw_version", property = "fwVersion"),
                    @Result(column = "fw_type", property = "fwType"),
                    @Result(column = "epd_size", property = "epdSize"),
                    @Result(column = "wifi_name", property = "wifiName"),
                    @Result(column = "ip_address", property = "ipAddress"),
                    @Result(column = "create_time", property = "createTime"),
                    @Result(column = "update_time", property = "updateTime"),
                    @Result(column = "keep_alive", property = "keepAlive"),
                    @Result(column = "report_time", property = "reportTime")

            }
            )
    @Select("<script>" +
            "select * " +
            "from `wifi_and_bluetooth_device` " +
            "where mac in " +
            "<foreach collection='macList' item='mac'  open='(' close=')' separator=','>" +
            "#{mac}" +
            "</foreach>" +
            "</script>")
    List<WifiAndBluetoothDeviceEntity> selectByImeiList(List<String> macList);


    @Update("<script>" +
            "UPDATE `wifi_and_bluetooth_device` " +
            "<set>" +
            "   <if test ='battery != null'> battery = #{battery} , </if>" +
            "   <if test ='fwVersion != null'> fw_version = #{fwVersion} , </if>" +
            "   <if test ='fwType != null' >fw_type = #{fwType} , </if>" +
            "   <if test= 'epdSize != null'> epd_size = #{epdSize},</if>" +
            "   <if test ='dip != null' >dip = #{dip},</if>" +
            "   <if test ='rssi != null'> rssi = #{rssi},</if>" +
            "   <if test= 'wifiName != null'> wifi_name = #{wifiName},</if>" +
            "   <if test ='ipAddress != null'> ip_address = #{ipAddress},</if>" +
            "   <if test ='keepAlive!=null'> keep_alive=#{keepAlive}  ,</if> " +
            "  report_time = now()" +
            ", offline = 0 " +
            "</set>" +
            "WHERE mac = #{mac} " +
            "</script>")
    int updateByMac(WifiAndBluetoothDeviceEntity entity);

    @Update("<script>" +
            "UPDATE wifi_and_bluetooth_device " +
            "SET offline = 1 " +
            "WHERE mac IN " +
            "<foreach collection='mac' item='m' open='(' separator=',' close=')'>" +
            "#{m}" +
            "</foreach>" +
            "</script>")
    int updateOfflineByMac(List<String> mac);

    @Insert("INSERT INTO `wifi_and_bluetooth_device` (mac, battery, fw_version, fw_type, epd_size, dip, rssi, wifi_name, ip_address,keep_alive,create_time, report_time,offline) VALUES " +
            "(#{mac},#{battery},#{fwVersion},#{fwType},#{epdSize},#{dip},#{rssi},#{wifiName},#{ipAddress},#{keepAlive},#{createTime},#{reportTime},0)")
    int insert(WifiAndBluetoothDeviceEntity entity);


    @Select("select exists(select id from `wifi_and_bluetooth_device` where mac=#{mac}) ")
    Boolean exists(String mac);

    @ResultMap("wifiAndBluetoothDeviceMap")
    @Select("select * from `wifi_and_bluetooth_device` where id = #{wifiId}")
    WifiAndBluetoothDeviceEntity selectById(Integer wifiId);


    @ResultMap("wifiAndBluetoothDeviceMap")
    @Select("<script>" +
            "select * from `wifi_and_bluetooth_device` where mac in " +
            "<foreach collection ='macs' item='item' open='(' close=')' separator=','>" +
            "#{item}" +
            "</foreach> " +
            "</script>")
    List<WifiAndBluetoothDeviceEntity> getDevicesByMacs(List<String> macs);
}
