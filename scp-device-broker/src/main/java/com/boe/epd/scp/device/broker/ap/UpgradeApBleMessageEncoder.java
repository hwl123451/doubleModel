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
public class UpgradeApBleMessageEncoder extends AbstractDownlinkMessageEncoder<UpgradeApBlePayload, String> {

    @Override
    public String doEncode(String msgId, Device device, UpgradeApBlePayload payload) {
        JSONObject msg = new JSONObject();
        msg.put("ser_id", msgId);
        msg.put("cmd", 3815);
        JSONObject extend = new JSONObject();
        msg.put("extend", extend);
        extend.put("cmd_id", msgId);
        extend.put("cmd", 2800);
        JSONObject input = new JSONObject();
        extend.put("input", input);
        input.put("coord", "ff");
        input.put("ap_mac", MacUtils.format(device.getId(), true, " "));
        input.put("cmd", "APOtaUpdate");
        input.put("work_mode", 1);
        input.put("picture_path", payload.getFirmwareUrl());
        String msgJson = msg.toJSONString();
        log.info("Encoded upgrade ap message : " + System.lineSeparator() + JSON.toJSONString(msgJson, SerializerFeature.PrettyFormat));
        return MessageUtils.jsonStr2ApDownlinkMessage(msgJson);
    }
}
