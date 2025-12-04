package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.conference.DoorplateFlushBo;
import com.boe.epd.scp.repository.entity.DoorplateFlushEntity;
import com.boe.epd.scp.repository.qo.WifiDeviceFlushListQo;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface DoorplateFlushMapper {

    @Insert("insert into doorplate_flush (`name`, doorplate_template_id, preview_path, cards, epdsize, create_time, create_by, user_id) " +
            "values (#{name}, #{doorplateTemplateId}, #{previewPath}, #{cards}, #{epdsize}, #{createTime}, #{createBy}, #{userId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DoorplateFlushEntity entity);

    @Update("update doorplate_flush set `name` = #{name}, doorplate_template_id = #{doorplateTemplateId}, " +
            " preview_path = #{previewPath}, cards = #{cards}, epdsize = #{epdsize} " +
            " where id = #{id} ")
    int update(DoorplateFlushEntity entity);





    @Update("update doorplate_flush set update_time=#{updateTime}" +
            " where id = #{id} ")
    int update1(DoorplateFlushEntity entity);

    @Update("update doorplate_flush set report_id=#{uuid}  " +
            " where id = #{id} ")
    int updateReportId(String uuid,String id);



//    @Update("update doorplate_flush set  update_time =#{updateTime}" +
//            " where id = #{id} ")
//    int update1(DoorplateFlushEntity entity);

    @Delete("delete from doorplate_flush where id = #{id}")
    int delete(Integer id);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "doorplateTemplateId", column = "doorplate_template_id"),
            @Result(property = "epdsize", column = "epdsize"),
            @Result(property = "previewPath", column = "preview_path"),
            @Result(property = "cards", column = "cards"),
            @Result(property = "okCards", column = "ok_cards"),
    })
    @Select("<script>"+
            "select id, `name`, doorplate_template_id, epdsize, preview_path, cards, ok_cards " +
            " from doorplate_flush " +
            " where 1 = 1 "+
            " <if test='name != null and name != \"\"'> and `name` like concat('%',#{name},'%') </if>" +
            " <if test=\"userIds != null\">" +
            "   and user_id in " +
            "   <foreach item='item' index='index' collection='userIds' open='(' separator=', ' close=')'>" +
            "     #{item}" +
            "   </foreach> " +
            " </if> " +
            " order by create_time desc " +
            "</script>")
    List<DoorplateFlushBo> selectList(WifiDeviceFlushListQo criteria);

    @Results(value = {
            @Result(property = "doorplateTemplateId", column = "doorplate_template_id"),
            @Result(property = "reportId",column = "report_id"),
            @Result(property = "updateTime",column = "update_time")
    })
    @Select("<script>"+
            " select id,doorplate_template_id ,report_id,update_time from doorplate_flush where id = #{id} " +
            "</script>")
    DoorplateFlushEntity selectTemplateById(@Param("id") Integer id);

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "name", column = "name"),
            @Result(property = "doorplateTemplateId", column = "doorplate_template_id"),
            @Result(property = "epdsize", column = "epdsize"),
            @Result(property = "previewPath", column = "preview_path"),

    })
    @Select("<script>"+
            "select id, `name`, doorplate_template_id, epdsize, preview_path" +
            " from doorplate_flush " +
            " where id = #{id} limit 1 "+
            "</script>")
    DoorplateFlushBo selectById(@Param("id") Integer id);


    @Update("update doorplate_flush as df set df.ok_cards = ( " +
            " SELECT IFNULL(count(1),0) from doorplateflush_doorplates as dd where dd.doorplate_flush_id = df.id and dd.status = 2 " +
            " ), df.cards = ( " +
            " SELECT IFNULL(count(1),0) from doorplateflush_doorplates as dd where dd.doorplate_flush_id = df.id " +
            " ) " +
            "where id = #{id}")
    int updateCardsAndOkCards(@Param("id") Integer id);

    @Update("update doorplate_flush set preview_path = #{previewPath} where doorplate_template_id = #{templateId}")
    int updatePreviewPath(@Param("templateId") String templateId, @Param("previewPath") String previewPath);

    @Select("select count(id) from doorplate_flush where user_id= #{userId}")
    int count(String userId);

    @Delete("delete from doorplate_flush where user_id = #{userId}")
    int deleteByUser(String userId);





}
