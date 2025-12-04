package com.boe.epd.scp.device.broker.tcp.message.up.reply;

import lombok.Data;

/**
 * @author 10064858
 * @date 2024/11/12 10:46
 */
@Data
public class ImageUpdateReply extends UpReplyBaseMessage {
    private String result;

    //private Integer cmd_receive_ok;
    private Integer CmdReceiveOK;

    private Integer flash_side;
    private String type;

    private String report_id;
}
