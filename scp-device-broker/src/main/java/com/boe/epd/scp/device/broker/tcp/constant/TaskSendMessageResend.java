package com.boe.epd.scp.device.broker.tcp.constant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskSendMessageResend {
    Integer count;
    String message;
    String mac;
    String uuid;
    String keyT;
}