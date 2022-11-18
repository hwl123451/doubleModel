package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.interfaces.rest.dto.PlatformSettingDto;
import com.boe.epd.scp.repository.entity.PlatformSettingEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author JessieLzx
 * @since  2022/2/9
 */
@Mapper(componentModel = "spring")
public interface PlatformSettingAssembler {

    PlatformSettingAssembler INSTANCE = Mappers.getMapper(PlatformSettingAssembler.class);

    PlatformSettingDto convertToDto(PlatformSettingEntity entity);

}
