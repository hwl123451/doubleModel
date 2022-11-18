package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.entity.DocumentEntity;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/17 13:41
 */
@Repository
@Mapper
public interface DocumentMapper {
    @Insert("insert into documents (title,fileName,lang,url,create_time) values (#{title}, #{fileName},#{lang},#{url},#{createTime})")
    int insert(DocumentEntity entity);

    @Select("<script>select id,title,fileName,url,create_time as createTime from documents <where>" +
            " <if test=\"lang != null and lang != ''\">" +
            " and lang=#{lang}" +
            " </if>" +
            " <if test=\"title != null and title != ''\">" +
            " and title like concat('%', #{title,jdbcType=VARCHAR}, '%') </if></where></script>")
    List<DocumentEntity> page(@Param("title") String title,@Param("lang") String lang);

    @Select("select id,title,fileName,lang,url,create_time as createTime from documents where id=#{id}")
    DocumentEntity selectById(Integer id);

    @Delete("delete from documents where id=#{id}")
    int deleteById(Integer id);
}
