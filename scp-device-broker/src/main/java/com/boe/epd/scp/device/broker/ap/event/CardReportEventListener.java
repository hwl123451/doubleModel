package com.boe.epd.scp.device.broker.ap.event;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.boe.epd.scp.device.broker.ap.ApUplinkMessageObject;
import com.boe.epd.scp.device.broker.ap.CardReportExtend;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.mapper.CardMapper;
import com.boe.epd.scp.repository.mapper.LabelMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Slf4j
public class CardReportEventListener implements ReportEventListener<ReportEvent> {
    private static final long HISTORY_KEEP_INTERVAL_MILLIS = 15 * 60 * 1000;
    private final LabelMapper labelMapper;
    private final CardMapper cardMapper;

    public CardReportEventListener(LabelMapper labelMapper, CardMapper cardMapper) {
        this.labelMapper = labelMapper;
        this.cardMapper = cardMapper;
    }

    @Override
    public void onEvent(ReportEvent event) {
        @SuppressWarnings("rawtypes") ApUplinkMessageObject apUplinkMessageObject = event.getApUplinkMessageObject();
        if (apUplinkMessageObject == null) {
            log.warn("Report event not contains message object");
            return;
        }
        Object extendObj = apUplinkMessageObject.getExtend();
        if (!(extendObj instanceof CardReportExtend)) {
            log.warn("Listener not support extend : " + extendObj.getClass().getName());
            return;
        }
        CardReportExtend extend = (CardReportExtend) extendObj;
        String apMac = MacUtils.format(extend.getApMac(), true, " ");
        String imei = MacUtils.format(extend.getImei(), false, " ");
        LocalDateTime now = LocalDateTime.now();
        List<List<String>> reportHistoryList = new ArrayList<>();
        List<String> reportHistory = Arrays.asList(apMac, extend.getRssi(), now.toInstant(ZoneOffset.of("+8")).toEpochMilli() + "");
        reportHistoryList.add(reportHistory);
        String labelScreenType;
        if (extend.getScreenType() != null) {
            labelScreenType = extend.getScreenType().replace("BLE", "CB");
        } else {
            labelScreenType = "CB_074";
        }
        LabelEntity labelEntity = LabelEntity.builder()
                .apMac(apMac)
                .battery(extend.getBattery())
                .createTime(now)
                .rssi(extend.getRssi())
                .imei(imei)
                .reportTime(now)
                .screenType(labelScreenType)
                .version(extend.getVersion())
                .reportHistory(JSONObject.toJSONString(reportHistoryList))
                .build();
        LabelEntity historyEntity = labelMapper.selectByImei(imei);
        if (historyEntity == null) {
            labelMapper.insert(labelEntity);
            log.info("Report new card : " + labelEntity.getImei() + ", ap : " + labelEntity.getApMac());
            return;
        }
        String historyReportHistory = historyEntity.getReportHistory();
        List<List<String>> historyReportHistoryList = null;
        if (StringUtils.isNotEmpty(historyReportHistory)) {
            historyReportHistoryList = JSONObject.parseObject(historyReportHistory, new TypeReference<>() {
            });
        }
        if (CollectionUtils.isNotEmpty(historyReportHistoryList)) {
            List<List<String>> finalHistoryReportHistoryList = resolveReportHistory(reportHistory, historyReportHistoryList);
            labelEntity.setReportHistory(JSONObject.toJSONString(finalHistoryReportHistoryList));
        }
        labelMapper.updateByImei(labelEntity);
        String v;
        String version = labelEntity.getVersion();
        if (StringUtils.isNotEmpty(version)) {
            v = String.valueOf(Integer.parseInt(version.replaceAll("[^0-9]", "")));
        } else {
            v = "";
        }
        String[] screenInfo = labelEntity.getScreenType().split("_");
        String sizeInfo = screenInfo[1];
        int size = Integer.parseInt(sizeInfo);
        String screenType = "BLE_" + size;
        String fwType = screenInfo[0];
        /*
        BLE开头的为老版本ap上报，无法区分fwType，不更新到card表
         */
        if (fwType.startsWith("BLE")) {
            fwType = null;
        }
        CardEntity cardEntity = CardEntity.builder().mac(labelEntity.getImei())
                .battery(labelEntity.getBattery()).version(v).fwType(fwType)
                .screenType(screenType).build();
        cardMapper.updateReportInfo(cardEntity);
    }

    private List<List<String>> resolveReportHistory(List<String> currentReportHistory, List<List<String>> historyReportHistoryList) {
        //only keep history report within 15min
        Map<String, List<String>> reportMap = new HashMap<>();
        reportMap.put(currentReportHistory.get(0), currentReportHistory);
        long now = System.currentTimeMillis();
        for (List<String> reportHistory : historyReportHistoryList) {
            String apMac = reportHistory.get(0);
            List<String> report = reportMap.get(apMac);
            if (report == null) {
                long reportTimestamp = Long.parseLong(reportHistory.get(2));
                if (now - reportTimestamp < HISTORY_KEEP_INTERVAL_MILLIS) {
                    reportMap.put(apMac, reportHistory);
                }
            } else {
                if (Long.parseLong(report.get(2)) < Long.parseLong(reportHistory.get(2))) {
                    reportMap.put(apMac, reportHistory);
                }
            }
        }
        //resolveExpiredHistoryReport(finalHistoryReportHistoryList, historyReportHistoryList);
        return new ArrayList<>(reportMap.values());
    }

    private void resolveExpiredHistoryReport(List<List<String>> finalHistoryReportHistoryList, List<List<String>> historyReportList) {
        long now = System.currentTimeMillis();
        historyReportList.forEach(historyReport -> {
            long reportTimestamp = Long.parseLong(historyReport.get(2));
            if (now - reportTimestamp < HISTORY_KEEP_INTERVAL_MILLIS) {
                finalHistoryReportHistoryList.add(historyReport);
            }
        });
    }
}
