package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.WifiDeviceReportCriteria;
import com.boe.epd.scp.infrastructure.config.redis.RedisPrefix;
import com.boe.epd.scp.infrastructure.util.PicturePathUtils;
import com.boe.epd.scp.infrastructure.util.RedissionUtils;
import com.boe.epd.scp.repository.entity.ConferenceRoomDooplatesFlushEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.UpgradeHistoryEntity;
import com.boe.epd.scp.repository.enums.UpgradeStatusEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceFlushStatusEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceReportTypeEnum;
import com.boe.epd.scp.repository.mapper.ConferenceRoomDooplatesFlushMapper;
import com.boe.epd.scp.repository.mapper.DoorplateFlushMapper;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.repository.mapper.DoorplateflushDoorplatesMapper;
import com.boe.epd.scp.repository.mapper.UpgradeHistoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.redisson.api.RList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Service
@Slf4j
public class WifiDeviceBrokerApplication {

    private static final String M_IMG_DIR = "manual";
    private static final String S_IMG_DIR = "schedule";
    @Value("${application.network-success-dir}")
    private String networkSuccessDir;

    @Autowired
    private PicturePathUtils picturePathUtils;

    @Autowired
    private DoorplateMapper doorplateMapper;

    @Autowired
    private RedissionUtils redissionUtils;

    @Autowired
    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    @Autowired
    private DoorplateFlushMapper doorplateflushMapper;

    @Autowired
    private ConferenceRoomDooplatesFlushMapper conferenceRoomDooplatesFlushMapper;

    @Autowired
    private UpgradeHistoryMapper upgradeHistoryMapper;

    /**
     * configure network successful
     *
     * @param response http response
     */
    public void networkSuccess(WifiDeviceReportCriteria criteria, HttpServletResponse response) {
        if (criteria == null || StringUtils.isEmpty(criteria.getMac())) {
            return;
        }
        String url = networkSuccessDir;
        switch (criteria.getEpdsize()) {
            case 0:
                url += "network-success-97.bin";
                break;
            case 1:
                url += "network-success-122.bin";
                break;
            case 2:
                url += "network-success-74.bin";
                break;
            default:
//                log.error("Not support wifi device[{}] size : {}", criteria.getMac(), criteria.getEpdsize());
                url += "network-success-" + criteria.getEpdsize() + ".bin";
                return;
        }
        Map<String, String> headers = new HashMap<>(2);
        //0 : bin  1 : upgrade package
        headers.put("type", "0");
        //0 : all 1 : part
        headers.put("pattern", "0");
        try (FileInputStream fileInputStream = new FileInputStream(url)) {
            int length = fileInputStream.available();
            byte[] content = new byte[length];
            //noinspection ResultOfMethodCallIgnored
            fileInputStream.read(content);
            response(response, headers, content, null);
            log.info("Wifi device[{}] network success", criteria.getMac());
        } catch (IOException e) {
            log.error("Wifi device[{}] network error : ", criteria.getMac(), e);
        }
    }

    /**
     * report and fetch image or upgrade package
     *
     * @param criteria wifi device criteria
     * @param response http response
     */
    public void reportAndFetch(WifiDeviceReportCriteria criteria, HttpServletResponse response) {
        if (criteria == null || StringUtils.isEmpty(criteria.getMac())) {
            return;
        }
        // report
        doReport(criteria);
        //try to fetch image first. if not exsits, try to fetch upgrade package.
        if (!doFetchImage(criteria.getMac(), response)) {
            doFetchUpgradeFile(criteria.getMac(), response);
        }
    }

    /**
     * 删除上次缓存的文件
     *
     * @param mac wifi device mac
     */
    @Transactional(rollbackFor = Exception.class)
    public void cleanFileCache(String mac) {
        RList<String> rList = redissionUtils.getRList(RedisPrefix.REDIS_DOORPLATES_UPGRADE + mac);
        int size = rList.size();
        for (int i = 0; i < size; i++) {
            String absPath = rList.get(i);
            //最后一个是上次下发的bin，置相应的升级成功;置相应的升级失败
            UpgradeStatusEnum status = i == size - 1 ?
                    UpgradeStatusEnum.UPGRADED : UpgradeStatusEnum.FAILED;
            UpgradeHistoryEntity entity=upgradeHistoryMapper.selectByMac(mac);
            upgradeHistoryMapper.statusUpdate(status.getCode(),LocalDateTime.now(),entity.getId());
            doorplateMapper.updateVersion(mac,entity.getVersion());
            FileUtils.deleteQuietly(new File(absPath));
        }
    }

    /**
     * clean fetched image and update flush status
     *
     * @param mac wifi device mac
     */
    @Transactional(rollbackFor = Exception.class)
    public void responseOk(String mac) {
        RList<String> rList = redissionUtils.getRList(RedisPrefix.REDIS_DOORPLATES_FLUSH + mac);
        int size = rList.size();
        for (int i = 0; i < size; i++) {
            String absPath = rList.get(i);
            //处理手动任务的状态
            if (absPath.contains(M_IMG_DIR)) {
                //手动任务文件名为doorplate_flush表id
                String fileName = FilenameUtils.getBaseName(absPath);
                //手动任务，最后一个是上次下发的bin，置相应的任务成功;最后一个，置相应的任务失败
                WifiDeviceFlushStatusEnum status = i == size - 1 ?
                        WifiDeviceFlushStatusEnum.SUCCESS : WifiDeviceFlushStatusEnum.FAIL;
                //不判断是否成功，因为该设备可能已经删除了。
                Integer id = Integer.valueOf(fileName);
                doorplateflushDoorplatesMapper.updateFlushStatusByMac(mac, id, status.getCode());
                if (WifiDeviceFlushStatusEnum.SUCCESS == status) {
                    doorplateflushMapper.updateCardsAndOkCards(id);
                }
            }
            FileUtils.deleteQuietly(new File(absPath));
        }
    }

    private void doReport(WifiDeviceReportCriteria criteria) {
        DoorplateEntity entity = DoorplateEntity.builder().mac(criteria.getMac()).battery(criteria.getBattery())
                .version(criteria.getVersion()).temperature(criteria.getTemperature())
                .rssi(criteria.getRssi() == null ? null : criteria.getRssi().toString())
                .epdsize(String.valueOf(criteria.getEpdsize())).build();
        doorplateMapper.updateDeviceInfoByMac(entity);
    }

    private String doSearchImage(String mac) {
        File dir = new File(picturePathUtils.getDoorplateRootPath(mac));
        if (!dir.exists() || !dir.isDirectory()) {
            //目录不存在 or 不是目录
            return null;
        }
        //获取最后修改的目录     schedule    manual
        File[] binFiles = dir.listFiles();
        if (ArrayUtils.isEmpty(binFiles)) {
            return null;
        }
        //可能要下发的所有文件
        //key:lastModified val:fileAbsPath
        TreeMap<Long, File> binFilesMap = new TreeMap<>();
        for (File binFile : binFiles) {
            if (binFile.isDirectory()) {
                //要下发的bin文件
                File[] bins = binFile.listFiles();
                if (ArrayUtils.isEmpty(bins)) {
                    continue;
                }
                for (File bin : bins) {
                    String binName = bin.getName();
                    if (binName.endsWith("bin")) {
                        long lastModified = bin.lastModified();
                        binFilesMap.put(lastModified, bin);
                    }
                }
            }
        }
        if (binFilesMap.size() == 0) {
            //没有要下发的图片
            return null;
        }
        //所有图片
        List<String> allBins = binFilesMap.values().stream().map(File::getAbsolutePath).collect(Collectors.toList());
        //所有图片存redis
        RList<String> rList = redissionUtils.getRList(RedisPrefix.REDIS_DOORPLATES_FLUSH + mac);
        //清空上一次缓存的文件列表
        rList.clear();
        //存储本次的文件
        rList.addAll(allBins);
        //修改时间最大的bin就是本次要下发的图片路径
        return binFilesMap.lastEntry().getValue().getAbsolutePath();
    }
    /**
     * 1. 获取本次要更新的文件地址
     * 2. 缓存要删除的文件
     */
    private String doSearchFile(String mac) {
        File dir = new File(picturePathUtils.getUpgradeFileRootPath(mac));
        if (!dir.exists() || !dir.isDirectory()) {
            //目录不存在 or 不是目录
            return null;
        }
        //获取最后修改的文件
        File[] binFiles = dir.listFiles();
        if (ArrayUtils.isEmpty(binFiles)) {
            return null;
        }
        //可能要下发的所有文件
        //key:lastModified val:fileAbsPath
        TreeMap<Long, File> binFilesMap = new TreeMap<>();
        for (File binFile : binFiles) {
            String binName = binFile.getName();
            if (binName.endsWith("bin")) {
                long lastModified = binFile.lastModified();
                binFilesMap.put(lastModified, binFile);
            }
        }
        if (binFilesMap.size() == 0) {
            //没有要更新的文件
            return null;
        }
        //所有文件
        List<String> allBins = binFilesMap.values().stream().map(File::getAbsolutePath).collect(Collectors.toList());
        //所有文件存redis
        RList<String> rList = redissionUtils.getRList(RedisPrefix.REDIS_DOORPLATES_UPGRADE + mac);
        //清空上一次缓存的文件列表
        rList.clear();
        //存储本次的文件
        rList.addAll(allBins);
        //修改时间最大的bin就是本次要升级的文件路径
        return binFilesMap.lastEntry().getValue().getAbsolutePath();
    }

    private boolean doFetchImage(String mac, HttpServletResponse response) {
        String imgUrl = doSearchImage(mac);
        if (StringUtils.isEmpty(imgUrl) || !FileUtils.getFile(imgUrl).exists()) {
            return false;
        }
        WifiDeviceReportTypeEnum status = WifiDeviceReportTypeEnum.RESPONSE_UNKONWN;
        Map<String, String> headers = new HashMap<>(1);
        //早6点前 晚10点后，上报时间间隔设为30分钟，其他时间上报间隔为默认3分钟
        LocalDateTime start=LocalDateTime.now().toLocalDate().atTime(22,0);
        LocalDateTime end=LocalDateTime.now().toLocalDate().atTime(6,0);
        if(LocalDateTime.now().isAfter(start)||LocalDateTime.now().isBefore(end)){
            headers.put("sleep-time","1800");
        }
        //0 : bin  1 : upgrade package
        headers.put("type", "0");
        try {
            byte[] imageBytes = FileUtils.readFileToByteArray(new File(imgUrl));
            log.info("Wifi device[{}] fetch image : {}", mac, imgUrl);
            response(response, headers, imageBytes, "utf-8");
            status = WifiDeviceReportTypeEnum.RESPONSE_OK;
        } catch (IOException e) {
            status = WifiDeviceReportTypeEnum.RESPONSE_NG;
            log.error("Wifi device[{}] fetch image error : {}", mac, e);
        } finally {
            if (imgUrl.contains(S_IMG_DIR)) {
                log.info("Wifi device update status: {}", imgUrl);
                String[] ids = FilenameUtils.getBaseName(imgUrl).split("_");
                if (ArrayUtils.isNotEmpty(ids) && ids.length == 2) {
                    ConferenceRoomDooplatesFlushEntity conferenceRoomDooplatesFlushEntity =
                            ConferenceRoomDooplatesFlushEntity.builder().
                                    conferenceRoomId(Integer.valueOf(ids[0])).conferenceId(Integer.valueOf(ids[1]))
                                    .doorplateMac(mac).createTime(LocalDateTime.now()).status(status.getName()).build();
                    conferenceRoomDooplatesFlushMapper.insert(conferenceRoomDooplatesFlushEntity);
                }
            }
        }
        return true;
    }

    private void doFetchUpgradeFile(String mac, HttpServletResponse response) {
        String fileUrl = doSearchFile(mac);
        if (StringUtils.isEmpty(fileUrl) || !FileUtils.getFile(fileUrl).exists()) {
            return;
        }
        Map<String, String> headers = new HashMap<>(1);
        //0 : bin  1 : upgrade package
        headers.put("type", "1");
        try {
            byte[] fileBytes = FileUtils.readFileToByteArray(new File(fileUrl));
            log.info("Wifi device[{}] fetch upgrade file : {}", mac, fileUrl);
            response(response, headers, fileBytes, "utf-8");
        } catch (IOException e) {
            log.error("Wifi device[{}] fetch upgrade file error : {}", mac, e);
        }
    }

    private void response(HttpServletResponse response, Map<String, String> header, byte[] bytes, String charset) throws IOException {
        for (Map.Entry<String, String> entry : header.entrySet()) {
            response.setHeader(entry.getKey(), entry.getValue());
        }
        if (StringUtils.isNotEmpty(charset)) {
            response.setCharacterEncoding(charset);
        }
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            response.setContentLength(bytes.length);
            outputStream.write(bytes);
            outputStream.flush();
        }
    }

}
