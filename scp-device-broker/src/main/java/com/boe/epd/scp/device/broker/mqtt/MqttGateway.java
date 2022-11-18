package com.boe.epd.scp.device.broker.mqtt;

import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@MessagingGateway(defaultRequestChannel = MqttConfig.DOWNLINK_CHANNEL)
public interface MqttGateway {

    void send(String payload);

    void send(@Header(MqttHeaders.TOPIC) String topic, String payload);

    void send(@Header(MqttHeaders.TOPIC) String topic, @Header(MqttHeaders.QOS) int qos, String payload);
}
