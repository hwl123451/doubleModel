package com.boe.epd.scp.device.broker.tcp.message.down.reply;


import lombok.Data;
import lombok.experimental.SuperBuilder;


@Data
@SuperBuilder
public class DeviceHeartBeatReplyMessage extends DownReplyBaseMessage {
    long time;
}
