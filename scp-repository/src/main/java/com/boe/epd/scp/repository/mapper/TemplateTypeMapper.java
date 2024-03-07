package com.boe.epd.scp.repository.mapper;

import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 10064858
 * @date 2022/11/21 13:31
 */
@Repository
@Mapper
public interface TemplateTypeMapper {
    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "sizeName", column = "size_name"),
            @Result(property = "width", column = "width"),
            @Result(property = "height", column = "height"),
            @Result(property = "colorName", column = "color_name"),
            @Result(property = "colorValue", column = "color_value"),
            @Result(property = "cardType", column = "card_type"),
            @Result(property = "packLen", column = "pack_len"),
            @Result(property = "compressVer", column = "compress_ver"),
    })
    @Select("select * from template_type")
    List<TemplateTypeBo> list();

    @Results(value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "screenType", column = "screen_type"),
            @Result(property = "sizeName", column = "size_name"),
            @Result(property = "width", column = "width"),
            @Result(property = "height", column = "height"),
            @Result(property = "colorName", column = "color_name"),
            @Result(property = "colorValue", column = "color_value"),
            @Result(property = "cardType", column = "card_type"),
            @Result(property = "packLen", column = "pack_len"),
            @Result(property = "compressVer", column = "compress_ver"),
    })
    @Select("select * from template_type where card_type = #{cardType}")
    TemplateTypeBo selectByCardType(String cardType);
}
