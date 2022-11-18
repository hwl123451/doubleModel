package com.boe.epd.scp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@SpringBootApplication
@MapperScan(basePackages = {"com.boe.epd.scp.repository.mapper"})
public class SmartConferencePlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartConferencePlatformApplication.class, args);
    }
}
