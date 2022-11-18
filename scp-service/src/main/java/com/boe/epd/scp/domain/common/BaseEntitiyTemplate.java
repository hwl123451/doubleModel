package com.boe.epd.scp.domain.common;

import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.repository.entity.BaseEntitiy;

import java.time.LocalDateTime;

/**
 * @author: caoxuhao
 * @Date: 2022/2/17 10:34
 */
public class BaseEntitiyTemplate {

    /**
     * 添加创建人参数
     *
     * @param entity
     */
    public static void addCreateParam(BaseEntitiy entity) {
        entity.setCreateTime(LocalDateTime.now());
        entity.setCreateBy(RequestHeaderContextHolder.getUserName());
        entity.setUserId(RequestHeaderContextHolder.getUserId());
    }

    /**
     * 添加更新人参数
     *
     * @param entity
     */
    public static void addUpdateParam(BaseEntitiy entity) {
        entity.setUpdateTime(LocalDateTime.now());
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateUserId(RequestHeaderContextHolder.getUserId());
    }
}
