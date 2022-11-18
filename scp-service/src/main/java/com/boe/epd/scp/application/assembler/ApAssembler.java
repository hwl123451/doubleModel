package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.application.criteria.ApCriteria;
import com.boe.epd.scp.interfaces.rest.dto.ApDto;
import com.boe.epd.scp.repository.bo.ap.ApBo;
import com.boe.epd.scp.repository.entity.ApEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/1/20 14:35
 */
@Mapper(componentModel = "spring")
public interface ApAssembler {

    ApAssembler INSTANCE = Mappers.getMapper(ApAssembler.class);

    @Mappings({
            @Mapping(source = "mac", target = "imei")
    })
    ApEntity convert2Entity(ApCriteria criteria);

    @Mappings({
            @Mapping(source = "imei", target = "mac")
    })
    ApDto convert2Dto(ApEntity entity);

    @Mappings({
            @Mapping(source = "imei", target = "mac")
    })
    ApDto convert2Dto(ApBo bo);

    List<ApDto> convert2Dtos(List<ApBo> entities);

}
