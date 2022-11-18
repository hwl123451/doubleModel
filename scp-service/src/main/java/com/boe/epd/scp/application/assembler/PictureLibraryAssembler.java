package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.application.criteria.PictureLibraryCriteria;
import com.boe.epd.scp.interfaces.rest.dto.PictureLibraryDto;
import com.boe.epd.scp.repository.entity.PictureLibraryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author panhong
 * @date 2022/2/15 16:48
 */
@Mapper(componentModel = "spring")
public interface PictureLibraryAssembler {

    PictureLibraryAssembler INSTANCE = Mappers.getMapper(PictureLibraryAssembler.class);

    PictureLibraryEntity convert2Entity(PictureLibraryCriteria criteria);

    List<PictureLibraryDto> convert2Dtos(List<PictureLibraryEntity> entities);

}
