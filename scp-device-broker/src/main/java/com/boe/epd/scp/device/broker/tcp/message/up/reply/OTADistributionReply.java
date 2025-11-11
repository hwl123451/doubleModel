package com.boe.epd.scp.device.broker.tcp.message.up.reply;

import lombok.Data;

@Data
public class OTADistributionReply extends UpReplyBaseMessage{
    private String result;

    private Integer CmdReceiveOK;
    private Integer currentNum;
    private Integer totalNum;
}
