package com.boe.epd.scp.application.service;

import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * @author JessieLzx
 * @since  2022/2/16
 */
@Service
@Slf4j
public class FontApplication {

    @Autowired
    private UploadConfig uploadConfig;

    public List<String> getFonts() {
        File file = new File(uploadConfig.getTtfZhPath() + File.separator);
        List<String> list = Lists.newArrayList();
        if (!file.exists()) {
            return list;
        }
        File[] files = file.listFiles();
        for (File f : files) {
            list.add(f.getName());
        }
        return list;
    }
}
