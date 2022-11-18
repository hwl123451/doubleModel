package com.boe.epd.scp.infrastructure.config.file;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "application")
public class UploadConfig {

    private String templateBgPath;

    private String templateShareBgPath;

    private String templateUserBgPath;

    private String templateLogoPath;

    private String platformLogoPath;

    private String ttfZhPath;

    private String templatePath;

    private String upgradePath;

    private String documentPath;

    private String documentUrl;

}
