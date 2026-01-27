package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.doorplate.DoorplateflushInfoBo;
import com.boe.epd.scp.repository.entity.DoorplateFlushDoorplatesEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Repository
@Mapper
public interface DoorplateflushDoorplatesMapper {

    @Insert("<script>"+
            "insert into doorplateflush_doorplates (doorplate_flush_id, doorplate_id, create_time, string_blocks) " +
            "values " +
            " <foreach item='i' index='index' collection='entities' separator=', ' >" +
            " (#{i.doorplateFlushId}, #{i.doorplateId}, #{i.createTime}, #{i.stringBlocks})" +
            " </foreach> " +
            "</script>")
    int insertBatch(@Param("entities") List<DoorplateFlushDoorplatesEntity> entities);

    @Results(id = "DoorplateflushDoorplatesResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "doorplateFlushId", column = "doorplate_flush_id"),
            @Result(property = "doorplateId", column = "doorplate_id"),
            @Result(property = "flushTime", column = "flush_time"),
            @Result(property = "stringBlocks", column = "string_blocks"),
            @Result(property = "status", column = "status"),
    })
    @Select("select * from doorplateflush_doorplates where doorplate_flush_id = #{doorplateFlushId}")
    List<DoorplateFlushDoorplatesEntity> selectByDoorplateFlushId(Integer doorplateFlushId);


    @Results(id = "DoorplateflushDoorplatesResultMap1", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "doorplateFlushId", column = "doorplate_flush_id"),
            @Result(property = "doorplateId", column = "doorplate_id"),
            @Result(property = "flushTime", column = "flush_time"),
            @Result(property = "stringBlocks", column = "string_blocks"),
            @Result(property = "status", column = "status"),
    })
    @Select("select * from doorplateflush_doorplates where doorplate_flush_id = #{doorplateFlushId} and doorplate_id=#{doorplate_id}")
    DoorplateFlushDoorplatesEntity selectByDoorplateFlushId1(Integer doorplateFlushId,Integer doorplate_id);

    @Update("update doorplateflush_doorplates set status=#{status} where doorplate_flush_id =#{doorplate_flush_id} and doorplate_id=#{doorplateId} ")
    int updateStatus(Integer doorplate_flush_id,Integer status,Integer doorplateId );


    @Update("<script>"+
            " update doorplateflush_doorplates set doorplate_flush_id = #{doorplateFlushId}, doorplate_id = #{doorplateId}," +
            " string_blocks = #{stringBlocks}, flush_time = null, status = 0 " +
            " where id = #{id} " +
            "</script>")
    int update(DoorplateFlushDoorplatesEntity entity);

    @Update("<script>"+
            " update doorplateflush_doorplates set flush_time = now(), status = #{status} " +
            " where doorplate_flush_id = #{doorplateFlushId} and doorplate_id = #{doorplateId} " +
            "</script>")
    int updateFlushStatus(@Param("doorplateFlushId") Integer doorplateFlushId,
                          @Param("doorplateId") Integer doorplateId, @Param("status") Integer status);

    @Update("<script>"+
            " update doorplateflush_doorplates as dd, doorplate as d " +
            " set dd.status = #{status} " +
            " where dd.doorplate_id = d.id and dd.doorplate_flush_id = #{doorplateFlushId} and d.mac = #{mac} " +
            "</script>")
    int updateFlushStatusByMac(@Param("mac") String mac, @Param("doorplateFlushId") Integer doorplateFlushId, @Param("status") Integer status);

    @Delete("<script>"+
            "delete from doorplateflush_doorplates where id in "+
                " <foreach item='item' index='index' collection='ids' open='(' separator=', ' close=')'>" +
                " #{item}" +
                " </foreach> " +
            "</script>")
    int delete(@Param("ids")List<Integer> ids);


    @Select(
            "<script>"+
            "select doorplate_flush_id, max(flush_time) as flush_time from doorplateflush_doorplates where doorplate_flush_id in " +
                " <foreach item='item' index='index' collection='doorplateFlushIds' open='(' separator=', ' close=')'>" +
                " #{item}" +
                " </foreach> " +
                " group by doorplate_flush_id " +
            "</script>")
    @ResultMap("DoorplateflushDoorplatesResultMap")
    List<DoorplateFlushDoorplatesEntity> selectFlushTimeByDoorplateFlushIds(@Param("doorplateFlushIds")List<Integer> doorplateFlushIds);

    //刷新状态 0待刷新 1刷新中 2成功 3失败。 status > 1表示刷新结束
    @Select("select ifnull(count(1),0) from doorplateflush_doorplates where doorplate_id = #{doorplateId} and status <= 1 limit 1")
    Integer countFlushingByDoorplateId(@Param("doorplateId") Integer doorplateId);

    //刷新状态 0待刷新 1刷新中 2成功 3失败。 status > 1表示刷新结束
    @Select("select ifnull(count(1),0) from doorplateflush_doorplates where doorplate_flush_id = #{doorplateFlushId} and status > 1 limit 1")
    Integer countFlushingByDoorplateFlushId(@Param("doorplateId") Integer doorplateId);

    @Results(value = {
            @Result(property = "doorplateFlushId", column = "doorplate_flush_id"),
            @Result(property = "doorplateId", column = "doorplate_id"),
            @Result(property = "mac", column = "mac"),
            @Result(property = "flushTime", column = "flush_time"),
            @Result(property = "status", column = "status"),
            @Result(property = "name", column = "name"),
    })
    @Select("select dd.doorplate_flush_id, dd.doorplate_id, dd.flush_time, dd.status, d.mac, d.`name` " +
            " from doorplateflush_doorplates as dd left join doorplate as d on d.id = dd.doorplate_id " +
            " where dd.doorplate_flush_id = #{doorplateFlushId}")
    List<DoorplateflushInfoBo> selectFlushInfoByDoorplateFlushId(Integer doorplateFlushId);

    @Select("select DISTINCT doorplate_flush_id from doorplateflush_doorplates where doorplate_id = #{doorplateId}")
    List<Integer> selectDoorplateFlushIdByDoorplateId(@Param("doorplateId") Integer doorplateId);


    @Select("select  doorplate_flush_id from doorplateflush_doorplates  where doorplate_id = #{id} order by create_time DESC limit 1")
    String selectUUIDNewInDb(Integer id);
}
