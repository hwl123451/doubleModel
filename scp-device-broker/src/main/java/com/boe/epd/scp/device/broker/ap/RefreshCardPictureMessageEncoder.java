package com.boe.epd.scp.device.broker.ap;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.boe.epd.scp.device.broker.Device;
import com.boe.epd.scp.device.broker.message.AbstractDownlinkMessageEncoder;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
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
        List<RefreshCardBo> cardBoList = payload.getTargetMacList();
        String side = payload.getSide();
        StringBuilder cardBuilder = new StringBuilder();
        for (RefreshCardBo cardBo : cardBoList) {
            if (cardBuilder.length() > 0) {
                cardBuilder.append(" ");
            }
            Integer packLen = cardBo.getPackLen();
            String packInfo = packLen == null ? " 00 00 00 " :
                    " 00 " + Integer.toHexString(packLen >> 8 & 0xFF).toUpperCase() + " " + Integer.toHexString(packLen & 0xFF).toUpperCase();
            cardBuilder.append(MacUtils.format(cardBo.getMac(), false, " "))
                    .append(" ").append(MessageUtils.getCardType(side)).append(packInfo);
        }
        input.put("pricetag_mac", cardBuilder.toString());
        input.put("ap_mac", MacUtils.format(device.getId(), true, " "));
        input.put("cmd", "PictureUpdate");
        input.put("work_mode", 1);
        input.put("now", nowSec);
        input.put("start", nowSec);
        input.put("end", nowSec + cardBoList.size() * 60L);
        input.put("light", true);
        input.put("freq", 2);
        input.put("picture_path", payload.getPictureUrl());
        String msgJson = msg.toJSONString();
        log.info("Encoded refreshing card message : " + System.lineSeparator() + JSON.toJSONString(msgJson, SerializerFeature.PrettyFormat));
        return MessageUtils.jsonStr2ApDownlinkMessage(msgJson);
    }
}
