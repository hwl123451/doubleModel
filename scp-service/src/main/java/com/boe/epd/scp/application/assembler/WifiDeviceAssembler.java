package com.boe.epd.scp.application.assembler;

import com.boe.epd.scp.application.criteria.WifiDeviceFlushCriteria;
import com.boe.epd.scp.interfaces.rest.dto.DoorplateflushInfoDto;
import com.boe.epd.scp.repository.bo.conference.DoorplateBo;
import com.boe.epd.scp.repository.bo.conference.DoorplateFlushBo;
import com.boe.epd.scp.domain.wifi.device.beans.doorplateFlush.DoorplateFlush;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceDto;
import com.boe.epd.scp.interfaces.rest.dto.WifiDeviceFlushDto;
import com.boe.epd.scp.repository.bo.doorplate.DoorplateflushInfoBo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Mapper(componentModel = "spring")
public interface WifiDeviceAssembler {

    WifiDeviceAssembler INSTANCE = Mappers.getMapper(WifiDeviceAssembler.class);

    @Mappings({
//        @Mapping(target = "screenResolutions",
//            expression = "java(com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum.getScreenResolutionsByCode(bo.getEpdsize()))"),
//        @Mapping(target = "devStatus",
//            expression = "java(com.boe.epd.scp.domain.wifi.device.service.DoorplateService.changeReportTime2Status(bo.getReportTime()))"),
//        @Mapping(target = "epdSizeName", expression = "java(com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum.getNameByCode(bo.getEpdsize()))"),
    })
    WifiDeviceDto convertBo2Dto(DoorplateBo bo);

    List<WifiDeviceDto> convertBo2Dtos(List<DoorplateBo> bo);

    @Mappings({
            @Mapping(source = "templateId", target = "doorplateTemplateId"),
            @Mapping(target = "cards",
                    expression = "java(criteria.getWifis().size())"),
    })
    DoorplateFlush convert2DoorplateFlush(WifiDeviceFlushCriteria criteria);

    @Mappings({
//            @Mapping(target = "epdSizeName", expression = "java(com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum.getNameByCode(bo.getEpdsize()))"),
            @Mapping(target = "flushStatus",
                    expression = "java(bo.getOkCards()+ \"/\" + bo.getCards())"),
    })
    WifiDeviceFlushDto convertBo2Dto(DoorplateFlushBo bo);

    List<WifiDeviceFlushDto> convertBo2WifiDeviceFlushDtos(List<DoorplateFlushBo> bos);

    DoorplateflushInfoDto convertBo2DoorplateflushInfoDto(DoorplateflushInfoBo bo);

    List<DoorplateflushInfoDto> convertBo2DoorplateflushInfoDtos(List<DoorplateflushInfoBo> bos);
}