package com.boe.epd.scp.device.broker.ap;

import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.device.broker.Device;
import com.boe.epd.scp.device.broker.message.AbstractDownlinkMessageEncoder;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class RefreshCardPictureMessageEncoder extends AbstractDownlinkMessageEncoder<RefreshCardPicturePayload, String> {

    @Override
    public String doEncode(String msgId, Device device, RefreshCardPicturePayload payload) {
        long nowSec = System.currentTimeMillis() / 1000;
        JSONObject msg = new JSONObject();
        msg.put("ser_id", msgId);
        msg.put("cmd", 3815);
        JSONObject extend = new JSONObject();
        msg.put("extend", extend);
        extend.put("cmd_id", msgId);
        extend.put("cmd", 2000);
        JSONObject input = new JSONObject();
        extend.put("input", input);
        input.put("coord", "ff");
        List<String> cardMacList = payload.getTargetMacList();
        String side = payload.getSide();
        StringBuilder cardBuilder = new StringBuilder();
        for (String cardMac : cardMacList) {
            if (cardBuilder.length() > 0) {
                cardBuilder.append(" ");
            }
            cardBuilder.append(MacUtils.format(cardMac, false, " "))
                    .append(" ").append(MessageUtils.getCardType(side)).append(" 00 00 00");
        }
        input.put("pricetag_mac", cardBuilder.toString());
        input.put("ap_mac", MacUtils.format(device.getId(), true, " "));
        input.put("cmd", "PictureUpdate");
        input.put("work_mode", 1);
        input.put("now", nowSec);
        input.put("start", nowSec);
        input.put("end", nowSec + cardMacList.size() * 60L);
        input.put("light", true);
        input.put("freq", 2);
        input.put("picture_path", payload.getPictureUrl());
        String msgJson = msg.toJSONString();
        log.info("Encoded refreshing card message : " + msgJson);
        return MessageUtils.jsonStr2ApDownlinkMessage(msgJson);
    }
}
