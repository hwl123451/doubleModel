package com.boe.epd.scp.device.broker.ap;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.repository.entity.LabelEntity;
import com.boe.epd.scp.repository.mapper.LabelMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Component
@Slf4j
public class ApAllocator {

    private static final long CARD_REPORT_INTERVAL = 2 * 60 * 60 * 1000L;
    private final Comparator<SyncLabel> tComparator = Comparator.comparingInt(SyncLabel::getTransTimeGap);

    @Resource
    private LabelMapper labelMapper;

    public Map<String, List<LabelEntity>> allocate(List<String> cardMacList) {
        if (CollectionUtils.isEmpty(cardMacList)) {
            log.warn("Card mac list not be null");
            return new HashMap<>(0);
        }
        List<String> finalCardMacList = cardMacList.stream().map(cardMac -> MacUtils.format(cardMac, false, " ")).collect(Collectors.toList());
        List<LabelEntity> labels = labelMapper.selectByImeiList(finalCardMacList);
        if (CollectionUtils.isEmpty(labels)) {
            log.warn("Cannot found labels");
            return new HashMap<>(0);
        }
        Map<String, LabelEntity> labelMacMap = new HashMap<>();
        for (LabelEntity label : labels) {
            labelMacMap.put(label.getImei(), label);
        }
        /*
        根据最佳rssi分配标签到ap
         */
        Map<String, List<SyncLabel>> apMap = allocateLabelByBestRssi(labels);
        /*
        根据<apMac,labelList>map初始化ap，添加至List和<apMac,ap>map,方便根据apMac获取ap对象
         */
        Map<String, SyncAp> syncApMap = new HashMap<>();
        List<SyncAp> syncAps = new ArrayList<>();
        apMap.forEach((apMac, syncLabels) -> {
            SyncAp syncAp = new SyncAp();
            syncAp.setMac(apMac);
            /*
            标签根据传输时间差升序排序
             */
            syncLabels.sort(tComparator);
            syncAp.setSyncLabels(syncLabels);
            int transTime = 0;
            for (SyncLabel syncLabel : syncLabels) {
                transTime += syncLabel.getTransTime();
            }
            syncAp.setTransTime(transTime);
            syncAps.add(syncAp);
            syncApMap.put(apMac, syncAp);
        });
        reallocateLabel(syncApMap, syncAps);
        /*
        返回ap对应标签的映射map
         */
        Map<String, List<LabelEntity>> apLabelMap = new HashMap<>();
        for (SyncAp syncAp : syncAps) {
            if (syncAp.getSyncLabels().size() > 0) {
                String apMac = syncAp.getMac();
                List<LabelEntity> labelEntityList = new ArrayList<>();
                for (SyncLabel syncLabel : syncAp.getSyncLabels()) {
                    labelEntityList.add(labelMacMap.get(syncLabel.getMac()));
                }
                apLabelMap.put(apMac, labelEntityList);
            }
        }
        return apLabelMap;
    }

    private Map<String, List<SyncLabel>> allocateLabelByBestRssi(List<LabelEntity> labels) {
        long now = System.currentTimeMillis();
        Map<String, List<SyncLabel>> apMap = new HashMap<>();
        for (LabelEntity label : labels) {
            List<String> apMacList = new ArrayList<>();
            List<Integer> rssiList = new ArrayList<>();
            String reportHistory = label.getReportHistory();
            if (StringUtils.isNotEmpty(reportHistory)) {
                List<List<String>> reportHistoryList = JSONObject.parseObject(reportHistory, new TypeReference<>() {
                });
                for (List<String> reportHistoryItem : reportHistoryList) {
                    long reportMs = Long.parseLong(reportHistoryItem.get(2));
                    if (now - reportMs < CARD_REPORT_INTERVAL) {
                        apMacList.add(reportHistoryItem.get(0));
                        rssiList.add(Integer.parseInt(reportHistoryItem.get(1)));
                    }
                }
            }
            /*
            所有ap不在上报有效期内，当前标签不刷新
             */
            if (apMacList.size() == 0) {
                continue;
            }
            String[] aps = apMacList.toArray(new String[0]);
            Integer[] rssis = rssiList.toArray(new Integer[0]);
            /*
            根据信号强度降序排序，计算出传输时间升序排序
             */
            sortApRssi(aps, rssis);
            /*
            信号强度<-85的不参与优化
             */
            int validApCount = 1;
            for (int i = 1; i < rssis.length; i++) {
                if (rssis[i] >= -85) {
                    validApCount++;
                }
            }
            String[] validAps = new String[validApCount];
            Integer[] validRssis = new Integer[validApCount];
            for (int i = 0; i < validApCount; i++) {
                validAps[i] = aps[i];
                validRssis[i] = rssis[i];
            }
            int[] times = new int[validApCount];
            for (int i = 0; i < validApCount; i++) {
                times[i] = getTransTimeByRssi(validRssis[i]);
            }
            /*
            初始化标签的属性，添加至<apMac,labelList>map
             */
            SyncLabel syncLabel = new SyncLabel();
            /*
            获取信号强度最好的ap
             */
            String apMac = validAps[0];
            syncLabel.setMac(label.getImei());
            syncLabel.setAps(validAps);
            syncLabel.setTimes(times);
            syncLabel.setIndex(0);
            if (apMap.get(apMac) == null) {
                List<SyncLabel> syncLabels = new ArrayList<>();
                syncLabels.add(syncLabel);
                apMap.put(apMac, syncLabels);
            } else {
                apMap.get(apMac).add(syncLabel);
            }
        }
        return apMap;
    }


    /**
     * 重新分配标签和ap的关系，以减少传输时间
     *
     * @param syncApMap apMac与ap对象映射map
     * @param syncAps   ap对象列表
     */
    private void reallocateLabel(Map<String, SyncAp> syncApMap, List<SyncAp> syncAps) {
        /*
        获取所有ap中传输时间最长的值
         */
        int maxTransTime = getMaxTransTime(syncAps);
        SyncAp lastSyncAp = null;
        while (true) {
            /*
            每次优化传输时间最长的ap
             */
            SyncAp syncAp = getMaxTransTimeAp(syncAps);
            /*
            连续两次需优化的ap是同一个时，说明已无优化空间，结束优化
             */
            if (syncAp == lastSyncAp) {
                break;
            }
            lastSyncAp = syncAp;
            /*
            当前ap被分配了新标签，需要对标签list重排序
             */
            if (syncAp.isNeedResortLabels()) {
                syncAp.getSyncLabels().sort(tComparator);
            }
            List<SyncLabel> syncLabels = syncAp.getSyncLabels();
            Iterator<SyncLabel> labelIterator = syncLabels.iterator();
            while (labelIterator.hasNext()) {
                /*
                当当前ap的传输时间不再是最长时间，当前ap的本轮优化结束
                 */
                if (syncAp.getTransTime() < getMaxTransTime(syncAps)) {
                    break;
                }
                SyncLabel syncLabel = labelIterator.next();
                /*
                当前标签只上报在一个ap下，不可分配到其它ap。直接迭代到下一个标签
                 */
                if (!syncLabel.isCanMove()) {
                    continue;
                }
                /*
                获取下一个可连接到的ap对象，如不存在则创建它
                 */
                int nextIndex = syncLabel.getNextIndex();
                String nextApMac = syncLabel.getAps()[nextIndex];
                if (syncAp.apMoveRecord.contains(nextApMac)) {
                    continue;
                }
                SyncAp nextSyncAp = syncApMap.get(nextApMac);
                if (nextSyncAp == syncAp) {
                    continue;
                }
                if (nextSyncAp == null) {
                    nextSyncAp = new SyncAp();
                    nextSyncAp.setMac(nextApMac);
                    nextSyncAp.setSyncLabels(new ArrayList<>());
                    syncApMap.put(nextApMac, nextSyncAp);
                    syncAps.add(nextSyncAp);
                }
                //确保当前标签将要分配的ap还未进行优化，且被分配标签后传输时间需小于最开始的最长传输时间，否则反向优化（已经进行优化过的ap禁止再分配新标签）
                if (nextSyncAp.getTransTime() + syncLabel.getTransTime() < maxTransTime) {
                    //已确认可进行重新分配操作，当前ap的传输时间减去当前标签的传输时间，同时更新索引值
                    syncAp.setTransTime(syncAp.getTransTime() - syncLabel.getTransTime());
                    syncLabel.setIndex(nextIndex);

                    //当前标签分配至下一个ap，下一个ap增加传输时间，设置需重排序
                    nextSyncAp.getSyncLabels().add(syncLabel);
                    nextSyncAp.setTransTime(nextSyncAp.getTransTime() + syncLabel.getTransTime());
                    nextSyncAp.setNeedResortLabels(true);
                    nextSyncAp.apMoveRecord.add(syncAp.getMac());
                    //将当前标签从当前ap下移除
                    labelIterator.remove();
                }
            }
        }
    }

    /**
     * 根据信号强度计算传输时间
     *
     * @param rssi 信号强度
     * @return 预估相对传输时间
     */
    private int getTransTimeByRssi(Integer rssi) {
        if (rssi >= 0) {
            return 100;
        }
        if (rssi >= -70) {
            return 100 - rssi;
        }
        if (rssi >= -80) {
            return 170 + (-rssi - 70) * 5;
        }
        return 220 + (-rssi - 80) * 10;
    }

    /**
     * 根据rssi对ap及rssi排序，保证对应关系
     *
     * @param aps   apMac数组
     * @param rssis 信号强度rssi数组
     */
    private void sortApRssi(String[] aps, Integer[] rssis) {
        for (int i = 1; i < rssis.length; i++) {
            boolean flag = true;
            for (int j = 0; j < rssis.length - i; j++) {
                if (rssis[j] < rssis[j + 1]) {
                    int tmp = rssis[j];
                    String tmpIndex = aps[j];
                    rssis[j] = rssis[j + 1];
                    aps[j] = aps[j + 1];
                    rssis[j + 1] = tmp;
                    aps[j + 1] = tmpIndex;
                    flag = false;
                }
            }
            if (flag) {
                break;
            }
        }
    }

    private SyncAp getMaxTransTimeAp(List<SyncAp> syncAps) {
        int max = 0;
        SyncAp ap = null;
        for (SyncAp syncAp : syncAps) {
            if (syncAp.getTransTime() > max) {
                max = syncAp.getTransTime();
                ap = syncAp;
            }
        }
        return ap;
    }

    private int getMaxTransTime(List<SyncAp> syncAps) {
        int max = 0;
        for (SyncAp syncAp : syncAps) {
            if (syncAp.getTransTime() > max) {
                max = syncAp.getTransTime();
            }
        }
        return max;
    }

    private static class SyncAp {
        private final Set<String> apMoveRecord = new HashSet<>();
        private String mac;
        private int transTime;
        private List<SyncLabel> syncLabels;
        private boolean needResortLabels;

        public boolean isNeedResortLabels() {
            return needResortLabels;
        }

        public void setNeedResortLabels(boolean needResortLabels) {
            this.needResortLabels = needResortLabels;
        }

        public String getMac() {
            return mac;
        }

        public void setMac(String mac) {
            this.mac = mac;
        }

        public int getTransTime() {
            return transTime;
        }

        public void setTransTime(int transTime) {
            this.transTime = transTime;
        }

        public List<SyncLabel> getSyncLabels() {
            return syncLabels;
        }

        public void setSyncLabels(List<SyncLabel> syncLabels) {
            this.syncLabels = syncLabels;
        }
    }

    private static class SyncLabel {
        private String mac;
        private int transTime;
        private int transTimeGap;
        private int[] times;
        private String[] aps;
        private int index;

        public boolean isCanMove() {
            return times.length > 1;
        }

        public String getMac() {
            return mac;
        }

        public void setMac(String mac) {
            this.mac = mac;
        }

        public int getTransTime() {
            return transTime;
        }

        public int getTransTimeGap() {
            return transTimeGap;
        }

        public int getNextIndex() {
            return index >= times.length - 1 ? index : index + 1;
        }

        public void setTimes(int... times) {
            this.times = times;
        }

        public String[] getAps() {
            return aps;
        }

        public void setAps(String... aps) {
            this.aps = aps;
        }

        public void setIndex(int index) {
            this.index = index;
            transTimeGap = (index >= times.length - 1) ? 0 : (times[index + 1] - times[index]);
            transTime = times[index];
        }
    }
}
