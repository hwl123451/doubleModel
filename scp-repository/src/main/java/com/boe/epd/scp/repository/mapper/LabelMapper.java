package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.card.DualModeBO;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.qo.LabelQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author JessieLzx
 * @since 2022/1/24
 */
@Repository
@Mapper
public interface LabelMapper {

//    @Select("<script>" +
//            " select id, imei, ap_mac as apMac, battery, " +
//            "screen_type as screenType, v as version, cur_rssi as rssi, report_time as reportTime from label " +
//            "<where>" +
//            " not exists (select * from card where label.imei = card.mac) and TIMESTAMPDIFF(SECOND,report_time,now())<![CDATA[<=]]>900" +
//            " <if test=\"apMacs != null\">" +
//            "   and ap_mac in " +
//            "   <foreach item='item' index='index' collection='apMacs' open='(' separator=', ' close=')'>" +
//            "     #{item}" +
//            "   </foreach> " +
//            " </if>" +
//            "<if test=\"screenType != null and screenType != ''\">" +
//            " and screen_type like concat('%', #{screenType,jdbcType=VARCHAR}, '%') " +
//            "</if>" +
//            "<if test=\"imei != null and imei != ''\">" +
//            " and imei like concat('%', #{imei,jdbcType=VARCHAR}, '%') " +
//            "</if>" +
//            "</where>" +
//            " group by imei order by report_time desc " +
//            "</script>"
//    )
@Select("<script>" +
        " SELECT l.id, l.imei, l.ap_mac AS apMac, l.battery, " +
        "        l.screen_type AS screenType, l.v AS version, l.cur_rssi AS rssi, l.report_time AS reportTime " +
        " FROM  label l " +
        " JOIN ( SELECT imei, MAX(report_time) AS max_time " +
        "        FROM label " +
        "        WHERE TIMESTAMPDIFF(SECOND, report_time, NOW()) <![CDATA[<=]]> 900 " +
        "        GROUP BY imei ) latest " +
        "      ON l.imei = latest.imei AND l.report_time = latest.max_time " +
        " WHERE NOT EXISTS (SELECT 1 FROM card c WHERE c.mac = l.imei) " +
        " <if test='apMacs != null and apMacs.size() > 0'>" +
        "   AND l.ap_mac IN " +
        "   <foreach item='item' collection='apMacs' open='(' separator=',' close=')'>" +
        "     #{item}" +
        "   </foreach>" +
        " </if>" +
        " <if test='screenType != null and screenType != \"\"'>" +
        "   AND l.screen_type LIKE CONCAT('%', #{screenType}, '%') " +
        " </if>" +
        " <if test='imei != null and imei != \"\"'>" +
        "   AND l.imei LIKE CONCAT('%', #{imei}, '%') " +
        " </if>" +
        " ORDER BY l.report_time DESC " +
        "</script>")
    List<LabelEntity> list(LabelQo qo);


    @Select("<script>" +
            " select id, battery, mac, " +
            "epd_size as screenType, rssi, report_time as reportTime from wifi_and_bluetooth_device wb " +
            "<where>" +
            " not exists (select * from card where wb.mac = card.mac) and TIMESTAMPDIFF(SECOND,report_time,now())<![CDATA[<=]]>300" +
            "<if test=\"screenType != null and screenType != ''\">" +
            " and epd_size like concat('%', #{screenType,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "<if test=\"imei != null and imei != ''\">" +
            " and mac like concat('%', #{imei,jdbcType=VARCHAR}, '%') " +
            "</if>" +
            "</where>" +
            " group by mac order by report_time desc " +
            "</script>"
    )
    List<DualModeBO> listDual(LabelQo qo);

    @Select("<script>" +
            " select id, ap_mac, battery, cur_rssi, imei, report_time, screen_type, v, report_history" +
            " from label where imei = #{imei}" +
            "</script>"
    )
    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "apMac", column = "ap_mac"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "rssi", column = "cur_rssi"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "version", column = "v"),
            @Result(property = "reportHistory", column = "report_history")
    })
    LabelEntity selectByImei(String imei);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "apMac", column = "ap_mac"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "rssi", column = "cur_rssi"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "version", column = "v"),
            @Result(property = "reportHistory", column = "report_history")
    })
    @Select("<script>" +
            " select id, ap_mac, battery, cur_rssi, imei, report_time, screen_type, v, report_history" +
            " from label where id = #{id}" +
            "</script>"
    )
    LabelEntity selectById(Integer id);

    @Select("<script>" +
            " select id, ap_mac, battery, cur_rssi, imei, report_time, screen_type, v, report_history" +
            " from label where imei in " +
            "<foreach item=\"imei\" collection=\"list\" separator=\",\" open=\"(\" close=\")\" index=\"\">" +
            "#{imei}</foreach>" +
            "</script>"
    )
    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "apMac", column = "ap_mac"),
            @Result(property = "battery", column = "battery"),
            @Result(property = "rssi", column = "cur_rssi"),
            @Result(property = "imei", column = "imei"),
            @Result(property = "reportTime", column = "report_time"),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "version", column = "v"),
            @Result(property = "reportHistory", column = "report_history")
    })
    List<LabelEntity> selectByImeiList(List<String> imeiList);

    @Insert("insert into label (ap_mac, battery, create_time, cur_rssi, imei, report_time, screen_type, v, report_history) " +
            "values " +
            "(#{apMac}, #{battery}, #{createTime}, #{rssi}, #{imei}, #{reportTime}, #{screenType}, #{version}, #{reportHistory})")
    int insert(LabelEntity entity);

    @Update("update label set ap_mac = #{apMac}, battery = #{battery}, cur_rssi = #{rssi}, " +
            " report_time = #{reportTime}, screen_type = #{screenType}, v = #{version}, report_history = #{reportHistory}" +
            " where imei = #{imei}")
    void updateByImei(LabelEntity entity);

    @Delete("delete from label where imei = #{imei}")
    int deleteAllByImei(String imei);

    @Delete("delete from label where report_time ${operator} #{checkpointTime}")
    void deleteByReportTime(LocalDateTime checkpointTime, String operator);

    @Select("<script>" +
            " select imei from label where ap_mac in " +
            "   <foreach item='item' index='index' collection='apMacs' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            "</script>")
    List<String> getMacFromApMacs(List<String> apMacs);
}

