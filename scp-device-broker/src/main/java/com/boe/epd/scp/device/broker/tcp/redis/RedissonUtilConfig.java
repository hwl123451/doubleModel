package com.boe.epd.scp.device.broker.tcp.redis;

import jakarta.annotation.Resource;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author 10064858
 * @date 2024/11/22 16:56
 */
@Configuration
public class RedissonUtilConfig {
    @Resource
    RedissonClient redissonClient;
    @Bean
    RedissonUtil redissonUtil() {
        return new RedissonUtil(redissonClient);
    }
}
