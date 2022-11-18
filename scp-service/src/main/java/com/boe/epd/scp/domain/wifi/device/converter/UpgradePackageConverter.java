package com.boe.epd.scp.domain.wifi.device.converter;

import com.boe.epd.scp.application.criteria.UpgradePackageCriteria;
import com.boe.epd.scp.interfaces.rest.dto.TemplateDto;
import com.boe.epd.scp.interfaces.rest.dto.UpgradePackageDto;
import com.boe.epd.scp.repository.bo.template.TemplateBo;
import com.boe.epd.scp.repository.entity.UpgradePackageEntity;
import com.github.pagehelper.PageInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 14:35
 */
@Mapper(componentModel = "spring")
public interface UpgradePackageConverter {
    UpgradePackageConverter INSTANCE = Mappers.getMapper(UpgradePackageConverter .class);

    UpgradePackageEntity criteriaConvertToEntity(UpgradePackageCriteria criteria);

    List<UpgradePackageDto> convertToListDto(List<UpgradePackageEntity> entities);

    PageInfo<UpgradePackageDto> convertToPageDto(PageInfo<UpgradePackageEntity> entities);

    UpgradePackageDto convertToDto(UpgradePackageEntity entity);

}
