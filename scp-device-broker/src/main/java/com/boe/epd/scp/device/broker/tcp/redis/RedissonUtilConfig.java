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

    @Bean
    RedissonUtil redissonUtil(RedissonClient redissonClient) {
        return new RedissonUtil(redissonClient);
    }
}
