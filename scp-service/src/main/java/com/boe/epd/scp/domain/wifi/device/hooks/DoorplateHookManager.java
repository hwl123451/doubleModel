package com.boe.epd.scp.domain.wifi.device.hooks;

import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @author: caoxuhao
 * @Date: 2022/3/16 16:34
 */
@Component
public class DoorplateHookManager implements InitializingBean {

    @Autowired
    private ApplicationContext applicationContext;

    private List<DoorplateHook> hooks = Lists.newArrayList();

    @Override
    public void afterPropertiesSet() throws Exception {
        Map<String, DoorplateHook> beans = applicationContext.getBeansOfType(DoorplateHook.class);
        if(beans != null && beans.size() > 0)
            beans.values().forEach(bean ->  hooks.add(bean));
    }

    public List<DoorplateHook> getHooks(){
        return hooks;
    }
}
