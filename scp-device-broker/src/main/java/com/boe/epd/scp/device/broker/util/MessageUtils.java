package com.boe.epd.scp.device.broker.util;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.ArrayUtils;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class MessageUtils {

    private static final String R_MSG_PATTERN = "^r[\\da-zA-Z]?$";
    private static final String MSG_PREFIX = "0123456789abcdef";

    public static String getCardType(String side) {
        return "AB".equalsIgnoreCase(side) ? "89" : "A".equalsIgnoreCase(side) ? "68" : "69";
    }

    public static String getApEmitTopic(String mac) {
        return String.format("/BeesmartEmit/%s/%s",
                Md5Utils.digestHexString("bee-CPRICE").toUpperCase(),
                Md5Utils.digestHexString(MacUtils.format(mac, true, " ")).toUpperCase());
    }

    public static String getApReportTopic(String mac) {
        return String.format("/BeesmartReport/%s/%s",
                Md5Utils.digestHexString("bee-CPRICE").toUpperCase(),
                Md5Utils.digestHexString(MacUtils.format(mac, true, " ")).toUpperCase());
    }

    public static String getSharedApReportTopic(String mac) {
        return String.format("$share/scp//BeesmartReport/%s/%s",
                Md5Utils.digestHexString("bee-CPRICE").toUpperCase(),
                Md5Utils.digestHexString(MacUtils.format(mac, true, " ")).toUpperCase());
    }

    public static boolean isValidRefreshCardMessageSerId(String serId, boolean onlyRefresh) {
        String[] infos = serId.split("-");
        if (ArrayUtils.isEmpty(infos) || infos.length < 3) {
            return true;
        }
        if (onlyRefresh && !infos[0].matches(R_MSG_PATTERN)) {
            return true;
        }
        return !"a,b,ab".contains(infos[1].toLowerCase());
    }

    public static JSONObject apUplinkMessage2Json(String payload) {
        byte[] payloadBytes = Base64.decodeBase64(payload);
        return JSONObject.parseObject(payloadBytes, JSONObject.class);
    }

    public static String jsonStr2ApDownlinkMessage(String jsonStr) {
        return Base64.encodeBase64String(jsonStr.getBytes());
    }

    public static String getShareApReportListenerTopic() {
        return "/ShareApReportListener";
    }

    public static String getShareApReportListenerPayload(String apMac) {
        return Base64.encodeBase64String(apMac.getBytes());
    }

    public static String getMsgPrefix(int index) {
        if (index >= MSG_PREFIX.length()) {
            return "";
        }
        return String.valueOf(MSG_PREFIX.charAt(index));
    }
}
