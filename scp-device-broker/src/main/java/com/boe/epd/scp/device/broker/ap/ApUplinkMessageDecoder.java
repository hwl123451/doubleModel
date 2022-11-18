package com.boe.epd.scp.device.broker.ap;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.boe.epd.scp.device.broker.Device;
import com.boe.epd.scp.device.broker.message.AbstractUplinkMessageDecoder;
import com.boe.epd.scp.device.broker.util.MessageUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
@SuppressWarnings("rawtypes")
public class ApUplinkMessageDecoder extends AbstractUplinkMessageDecoder<String, ApUplinkMessageObject> {
    private static final Integer REPORT_CMD = 3801;
    private static final Integer RESPONSE_CMD = 4815;

    @Override
    protected ApUplinkMessageObject doDecode(String messageId, Device device, String payload) {
        JSONObject payloadJson = MessageUtils.apUplinkMessage2Json(payload);
        log.info("Decode ap uplink message : " + JSON.toJSONString(payloadJson, SerializerFeature.PrettyFormat));
        Integer cmd = payloadJson.getInteger("cmd");
        if (cmd == null) {
            log.warn("Cmd must not be null");
            return DefaultApUplinkMessageObject.builder()
                    .type(ApUplinkMessageObject.Type.UNKNOWN)
                    .apMac(device.getId())
                    .messageId(messageId)
                    .build();
        }
        JSONObject extend = payloadJson.getJSONObject("extend");
        if (cmd.equals(REPORT_CMD)) {
            if (extend.containsKey("cmd")) {
                CardReportExtend cardReportExtend = CardReportExtend.builder()
                        .apMac(extend.getString("ap_mac"))
                        .imei(extend.getString("imei"))
                        .version(extend.getString("v"))
                        .rssi(extend.getString("cur_rssi"))
                        .screenType(extend.getString("screen_type"))
                        .battery(extend.getString("battery"))
                        .build();
                return DefaultApUplinkMessageObject.builder()
                        .type(ApUplinkMessageObject.Type.CARD_REPORT)
                        .extend(cardReportExtend)
                        .apMac(cardReportExtend.getApMac())
                        .messageId(payloadJson.getString("ser_id"))
                        .build();
            } else {
                ApReportExtend apReportExtend = ApReportExtend.builder()
                        .imei(extend.getString("imei"))
                        .version(extend.getString("v"))
                        .build();
                return DefaultApUplinkMessageObject.builder()
                        .type(ApUplinkMessageObject.Type.AP_REPORT)
                        .extend(apReportExtend)
                        .apMac(apReportExtend.getImei())
                        .messageId(payloadJson.getString("ser_id"))
                        .build();
            }
        } else if (cmd.equals(RESPONSE_CMD)) {
            if (extend.containsKey("result_data")) {
                RefreshCardPictureResultExtend refreshCardPictureResultExtend = RefreshCardPictureResultExtend.builder()
                        .result(RefreshCardPictureResultExtend.Result.getInstance(extend.getString("result")))
                        .cardMac(extend.getJSONObject("result_data").getString("pricetag_mac"))
                        .build();
                return DefaultApUplinkMessageObject.builder()
                        .type(ApUplinkMessageObject.Type.AP_RESPONSE_RESULT)
                        .extend(refreshCardPictureResultExtend)
                        .apMac(device.getId())
                        .messageId(payloadJson.getString("ser_id"))
                        .build();
            } else {
                return DefaultApUplinkMessageObject.builder()
                        .type(ApUplinkMessageObject.Type.AP_RESPONSE)
                        .apMac(device.getId())
                        .messageId(payloadJson.getString("ser_id"))
                        .build();
            }
        }
        return DefaultApUplinkMessageObject.builder()
                .type(ApUplinkMessageObject.Type.UNKNOWN)
                .apMac(device.getId())
                .messageId(messageId)
                .build();
    }
}
