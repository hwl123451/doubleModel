package com.boe.epd.scp.device.broker.mqtt;

import com.boe.epd.scp.device.broker.message.MessageReceiveDispatcher;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;

import javax.annotation.Resource;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Configuration
@Slf4j
public class MqttConfig {

    public static final String DOWNLINK_CHANNEL = "scpDownlinkChannel";
    public static final String UPLINK_CHANNEL = "scpUplinkChannel";
    public static final String DOWNLINK = "scpDownlink-pre";
    public static final String UPLINK = "scpUplink-pre";
    @Value("${mqtt.server-uri}")
    private String serverUri;
    @Value("${mqtt.username}")
    private String username;
    @Value("${mqtt.password}")
    private String password;
    @Resource
    private MessageReceiveDispatcher messageReceiveDispatcher;

    public MqttConnectOptions getMqttConnectOptions() {
        MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
        mqttConnectOptions.setServerURIs(new String[]{serverUri});
        if (StringUtils.isNotEmpty(username)) {
            mqttConnectOptions.setUserName(username);
        }
        if (StringUtils.isNotEmpty(password)) {
            mqttConnectOptions.setPassword(password.toCharArray());
        }
        mqttConnectOptions.setAutomaticReconnect(true);
        return mqttConnectOptions;
    }

    public MqttPahoClientFactory getMqttClientFactory() {
        DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
        factory.setConnectionOptions(getMqttConnectOptions());
        return factory;
    }

    @Bean(name = DOWNLINK_CHANNEL)
    public MessageChannel downlinkChannel() {
        return new DirectChannel();
    }

    @Bean(name = DOWNLINK)
    @ServiceActivator(inputChannel = DOWNLINK_CHANNEL)
    public MessageHandler downlink() {
        final MqttPahoMessageHandler handler = new MqttPahoMessageHandler(DOWNLINK, getMqttClientFactory());
        handler.setDefaultTopic("/BeesmartEmit/D07B064B7B723955A0759344C82356D1/");
        handler.setAsync(true);
        return handler;
    }

    @Bean(name = UPLINK)
    public MessageProducer uplink() {
        MqttPahoMessageDrivenChannelAdapter adapter = new MqttPahoMessageDrivenChannelAdapter(
                UPLINK, getMqttClientFactory());
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setOutputChannel(uplinkChannel());
        return adapter;
    }

    @Bean(name = UPLINK_CHANNEL)
    public MessageChannel uplinkChannel() {
        return new DirectChannel();
    }

    @Bean
    @ServiceActivator(inputChannel = UPLINK_CHANNEL)
    public MessageHandler handler() {
        return message -> {
            Object obj = message.getHeaders().get("mqtt_receivedTopic");
            if (obj == null) {
                log.warn("Received topic is null");
                return;
            }
            String topic = obj.toString();
            String payload = message.getPayload().toString();
            messageReceiveDispatcher.dispatch(topic, payload);
        };
    }
}
