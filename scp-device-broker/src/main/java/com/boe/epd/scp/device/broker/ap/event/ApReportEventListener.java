package com.boe.epd.scp.device.broker.ap.event;

import com.boe.epd.scp.device.broker.ap.ApReportExtend;
import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.repository.entity.ApEntity;
import com.boe.epd.scp.repository.mapper.ApMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class ApReportEventListener implements ReportEventListener<ReportEvent> {
    private final ApMapper apMapper;

    public ApReportEventListener(ApMapper apMapper) {
        this.apMapper = apMapper;
    }

    @Override
    public void onEvent(ReportEvent event) {
        @SuppressWarnings("rawtypes") ApUplinkMessageObject apUplinkMessageObject = event.getApUplinkMessageObject();
        if (apUplinkMessageObject == null) {
            log.warn("Report event not contains message object");
            return;
        }
        Object extendObj = apUplinkMessageObject.getExtend();
        if (!(extendObj instanceof ApReportExtend)) {
            log.warn("Listener not support extend : " + extendObj.getClass().getName());
            return;
        }
        ApReportExtend extend = (ApReportExtend) extendObj;
        ApEntity apEntity = ApEntity.builder()
                .id(UUID.randomUUID().toString().replace("-", "").toLowerCase())
                .imei(MacUtils.format(extend.getImei(), true, " "))
                .createTime(LocalDateTime.now())
                .reportTime(LocalDateTime.now())
                .v(extend.getVersion())
                .build();
        apMapper.upsert(apEntity);
    }
}
