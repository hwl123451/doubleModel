package com.boe.epd.scp.domain.template.service;

import com.boe.epd.scp.domain.template.converter.TemplateTypeConverter;
import com.boe.epd.scp.infrastructure.config.redis.RedisPrefix;
import com.boe.epd.scp.infrastructure.util.RedissionUtils;
import com.boe.epd.scp.interfaces.rest.dto.TemplateTypeDto;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.mapper.TemplateTypeMapper;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author 10064858
 * @date 2022/11/21 14:22
 */
@Service
@Slf4j
public class TemplateTypeService {
    @Autowired
    TemplateTypeMapper templateTypeMapper;
    @Autowired
    RedissionUtils redissionUtils;

    public List<TemplateTypeDto> list() {
        List<TemplateTypeBo> templateTypeBoList = listBo();
        List<TemplateTypeDto> templateTypeDtoList = new ArrayList<>(templateTypeBoList.size());
        for (TemplateTypeBo templateTypeBo : templateTypeBoList) {
            TemplateTypeDto templateTypeDto = TemplateTypeConverter.INSTANCE.convert2Dto(templateTypeBo);
            templateTypeDtoList.add(templateTypeDto);
        }
        return templateTypeDtoList;
    }

    public TemplateTypeBo select(String cardType) {
        List<TemplateTypeBo> templateTypeBoList = listBo();
        for (TemplateTypeBo templateTypeBo : templateTypeBoList) {
            if (templateTypeBo.getCardType().equals(cardType)) {
                return templateTypeBo;
            }
        }
        return null;
    }

    private List<TemplateTypeBo> listBo() {
        String key = RedisPrefix.TEMPLATE_TYPE_LIST_CACHE;
        RBucket<Object> rBucket = redissionUtils.getRBucket(key);
        if (rBucket.isExists()) {
            return (List<TemplateTypeBo>) rBucket.get();
        }
        List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();
        redissionUtils.setRBucket(key, templateTypeBoList, 5, TimeUnit.SECONDS);
        return templateTypeBoList;
    }
}
