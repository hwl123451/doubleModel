package com.boe.epd.scp.device.broker.message;

import com.boe.epd.scp.device.broker.Constants;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Base64;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class MessageReceiveDispatcher {
    private static final String AP_REPORT_TOPIC_PREFIX = "/BeesmartReport/D07B064B7B723955A0759344C82356D1/";
    private static final String SHARE_AP_REPORT_LISTENER_TOPIC = "/ShareApReportListener";
    @Resource
    private ApBroker apBroker;

    public void dispatch(String topic, String payload) {
        if (StringUtils.isEmpty(topic)) {
            log.warn("Topic must not be null");
            return;
        }
        if (topic.startsWith(AP_REPORT_TOPIC_PREFIX)) {
            if (StringUtils.isEmpty(payload)) {
                log.warn("Ap report payload must not be null");
                return;
            }
            apBroker.receiveReport(Constants.EMPTY_MAC, payload);
        } else if (topic.equals(SHARE_AP_REPORT_LISTENER_TOPIC)) {
            if (StringUtils.isEmpty(payload)) {
                log.warn("Share ap report listener payload must not be null");
                return;
            }
            String apMac = new String(Base64.getDecoder().decode(payload));
            apBroker.addSharedReportListener(apMac, false);
        } else {
            log.warn("Cannot dispath topic : " + topic + " , payload : " + payload);
        }

    }
}
