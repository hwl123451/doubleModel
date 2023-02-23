package com.boe.epd.scp.domain.template.service;

import com.boe.epd.scp.domain.template.converter.TemplateTypeConverter;
import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.mapper.TemplateTypeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author 10064858
 * @date 2022/11/21 14:22
 */
@Service
@Slf4j
public class TemplateTypeService {
    @Autowired
    TemplateTypeMapper templateTypeMapper;

    public List<TemplateTypeDto> list() {
        List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
        List<TemplateTypeDto> templateTypeDtoList = new ArrayList<>(templateTypeBoList.size());
        for (TemplateTypeBo templateTypeBo : templateTypeBoList) {
            TemplateTypeDto templateTypeDto = TemplateTypeConverter.INSTANCE.convert2Dto(templateTypeBo);
            templateTypeDtoList.add(templateTypeDto);
        }
        return templateTypeDtoList;
    }
}
