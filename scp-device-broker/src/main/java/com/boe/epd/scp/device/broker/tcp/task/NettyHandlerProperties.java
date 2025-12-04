package com.boe.epd.scp.device.broker.tcp.task;

import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
@Data
@Component
public class NettyHandlerProperties {
    @Value("${cron.taskReSend}")
    private String cron;

    @Value("${application.signage-host}")
    private String host;

    @Value("${netty.download-port}")
    private String nginxPort;

    @Value("${application.picture-pack-num}")
    private Integer pictureMaxNum;

    @Value("${application.ssl}")
    private int ssl;
}
