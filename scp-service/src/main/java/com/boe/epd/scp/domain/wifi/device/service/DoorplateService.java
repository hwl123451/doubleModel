package com.boe.epd.scp.domain.wifi.device.service;

import com.boe.epd.scp.application.criteria.WifiDeviceCriteria;
import com.boe.epd.scp.application.criteria.WifiDeviceFlushTemplateCriteria;
import com.boe.epd.scp.application.criteria.WifiFlushCriteria;
import com.boe.epd.scp.application.service.DistributionTask;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.domain.common.BaseEntitiyTemplate;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.wifi.device.beans.doorplateFlush.DoorplateFlush;
import com.boe.epd.scp.domain.wifi.device.hooks.DoorplateHook;
import com.boe.epd.scp.image.engine.EpdCategory;
import com.boe.epd.scp.image.engine.StandardImageGenerator;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.PicturePathUtils;
import com.boe.epd.scp.infrastructure.util.ResultCodeUtils;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.bo.card.RefreshCardBo;
import com.boe.epd.scp.repository.bo.doorplate.DoorplateflushInfoBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.*;
import com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceFlushStatusEnum;
import com.boe.epd.scp.repository.enums.WifiDeviceStatusEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 门牌域
 *
 * @author: caoxuhao
 * @Date: 2022/1/14 11:01
 */
@Service
@Slf4j
public class DoorplateService implements DoorplateHook {


    public static final List<String> EPD_SIZE = Arrays.asList("0", "1", "2");

    @Resource
    DistributionTask distributionTask;

    @Resource
    private TemplateTypeMapper templateTypeMapper;

    @Autowired
    private DoorplateMapper doorplateMapper;

    @Autowired
    private DoorplateFlushMapper doorplateFlushMapper;

    @Autowired
    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private PicturePathUtils picturePathUtils;

    @Value("${application.bin-path}")
    private String binPath;

    /*****************************************************************************************
     * 门牌
     *****************************************************************************************/
    @Autowired
    private StandardImageGenerator standardImageGenerator;
    @Autowired
    private TemplateMapper templateMapper;

    @Autowired
    private WifiAndBluetoothDeviceMapper wifiAndBluetoothDeviceMapper;

    /**
     * 在线： report >= 当前时间-10min
     * 离线： report < 当前时间-10min
     *
     * @return
     */
    public static String changeReportTime2Status(LocalDateTime reportTime) {
        if (reportTime == null || reportTime.isBefore(LocalDateTime.now().minusMinutes(10))) {
            return WifiDeviceStatusEnum.OFF_LINE.getCode() + "";
        }

        return WifiDeviceStatusEnum.ON_LINE.getCode() + "";
    }

/*****************************************************************************************
 * 门牌刷新
 *****************************************************************************************/

    /**
     * 插入门牌表
     *
     * @param criteria
     * @return
     */
    public int add(WifiDeviceCriteria criteria) {

        Integer count = doorplateMapper.countByMac(criteria.getMac());
        if (count > 0) {
            throw new BusinessException(ResultCode.DOORPLATE_ADD_ERROR_ID_ALREADY_EXIST);
        }
        DoorplateEntity entity = DoorplateEntity.builder().name(criteria.getName()).mac(criteria.getMac()).build();
        WifiAndBluetoothDeviceEntity wifiAndBluetoothDeviceEntity = wifiAndBluetoothDeviceMapper.getByMac(criteria.getMac());
        if (wifiAndBluetoothDeviceEntity != null) {
            entity.setBattery(Integer.valueOf(wifiAndBluetoothDeviceEntity.getBattery()));
            entity.setRssi(wifiAndBluetoothDeviceEntity.getRssi());
            entity.setReportTime(wifiAndBluetoothDeviceEntity.getReportTime());
        }

        BaseEntitiyTemplate.addCreateParam(entity);
        doorplateMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 更新门牌表
     *
     * @param criteria
     * @return
     */
    public void update(WifiDeviceCriteria criteria) {

        Integer id = criteria.getId();
        String mac = criteria.getMac();
        String name = criteria.getName();
        DoorplateEntity old = doorplateMapper.selectById(id);
        // 双模设备同步更新card表
        CardEntity entity = cardMapper.getCardByMac(mac);
        String userId = RequestHeaderContextHolder.getUserId();
        if (entity != null) {
            entity.setName(name);
            cardMapper.update(entity);
        }

        //编辑了非设备本身的属性
        if (!old.getName().equals(name)) {
            doorplateMapper.update(id, name, userId);
        }

        //mac编辑了
        if (!old.getMac().equalsIgnoreCase(mac)) {
            doorplateMapper.updateMac(id, mac);
        }
    }

    /**
     * 添加wifi门牌刷新表
     *
     * @return
     */
    public int addDoorplateFlush(DoorplateFlush doorplateFlush) {
        DoorplateFlushEntity entity = DoorplateFlushEntity.builder().build();
        BeanUtils.copyProperties(doorplateFlush, entity);
        BaseEntitiyTemplate.addCreateParam(entity);
        doorplateFlushMapper.insert(entity);
        return entity.getId();
    }

    /**
     * 添加wifi门牌刷新表 与 wifi门牌表的关联关系表
     */
    public void addDoorplateFlushDoorplates(Integer doorplateFlushId, List<WifiDeviceFlushTemplateCriteria> wifis) {

        if (CollectionUtils.isEmpty(wifis)) {
            return;
        }

        List<DoorplateFlushDoorplatesEntity> entities = new ArrayList<>(wifis.size());
        LocalDateTime now = LocalDateTime.now();

        for (WifiDeviceFlushTemplateCriteria wifi : wifis) {
            Integer doorplateId = wifi.getId();
            String stringBlocks = TemplateUtils.convertParams2StringBlocks(wifi.getParams());
            DoorplateFlushDoorplatesEntity entity = DoorplateFlushDoorplatesEntity.builder().
                    doorplateFlushId(doorplateFlushId).doorplateId(doorplateId).stringBlocks(stringBlocks).build();
            entity.setCreateTime(now);
            entities.add(entity);
        }

        doorplateflushDoorplatesMapper.insertBatch(entities);
    }

    /**
     * 更新wifi门牌刷新表
     *
     * @return
     */
    public int updateDoorplateFlush(DoorplateFlush doorplateFlush) {
        DoorplateFlushEntity entity = DoorplateFlushEntity.builder().build();
        BeanUtils.copyProperties(doorplateFlush, entity);
        System.out.println(entity);
        doorplateFlushMapper.update(entity);
        return entity.getId();
    }


    public void updateDoorplateFlushDoorplates(int doorplateFlushId, List<WifiDeviceFlushTemplateCriteria> wifis) {
        List<DoorplateFlushDoorplatesEntity> olds = doorplateflushDoorplatesMapper.selectByDoorplateFlushId(doorplateFlushId);
        Map<Integer, DoorplateFlushDoorplatesEntity> map =
                olds.stream().collect(Collectors.toMap(DoorplateFlushDoorplatesEntity::getDoorplateId, t -> t));

        List<WifiDeviceFlushTemplateCriteria> addList = new ArrayList<>();

        for (WifiDeviceFlushTemplateCriteria wifi : wifis) {
            Integer doorplateId = wifi.getId();
            DoorplateFlushDoorplatesEntity old = map.get(doorplateId);
            if (old == null) {
                //以前没有这个设备,需要新增设备
                addList.add(wifi);
                continue;
            }

            String stringBlocks = TemplateUtils.convertParams2StringBlocks(wifi.getParams());
            if (stringBlocks.equals(old.getStringBlocks())) {
                //以前和现在相同，不需要更新
                continue;
            }

            //更新
            DoorplateFlushDoorplatesEntity entity = DoorplateFlushDoorplatesEntity.builder().
                    doorplateFlushId(doorplateFlushId).doorplateId(doorplateId).stringBlocks(stringBlocks).id(old.getId()).build();
            doorplateflushDoorplatesMapper.update(entity);
        }

        //新增
        addDoorplateFlushDoorplates(doorplateFlushId, addList);

        //删除
        List<Integer> doorplateIds = wifis.stream().map(WifiDeviceFlushTemplateCriteria::getId).collect(Collectors.toList());
        Set<Integer> oldKeys = map.keySet();
        oldKeys.removeAll(doorplateIds);
        List<Integer> deleteIds = oldKeys.stream().map(key -> map.get(key).getId()).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(deleteIds)) {
            doorplateflushDoorplatesMapper.delete(new ArrayList<>(deleteIds));
        }

        //更新刷新状态
        doorplateFlushMapper.updateCardsAndOkCards(doorplateFlushId);
    }

    /**
     * 获取每个任务，最新的刷新时间
     *
     * @param doorplateFlushIds
     * @return key:doorplateFlushId val:FlushTime
     */
    public Map<Integer, LocalDateTime> getFlushTime(List<Integer> doorplateFlushIds) {
        List<DoorplateFlushDoorplatesEntity> entities = doorplateflushDoorplatesMapper.selectFlushTimeByDoorplateFlushIds(doorplateFlushIds);
        if (CollectionUtils.isEmpty(entities))
            return new HashMap<>();

        Map<Integer, LocalDateTime> map = entities.stream().filter(t -> t.getFlushTime() != null).collect(Collectors.toMap(DoorplateFlushDoorplatesEntity::getDoorplateFlushId, DoorplateFlushDoorplatesEntity::getFlushTime));
        return map;
    }

    /**
     * 刷新门牌
     *
     * @param criteria
     */


    private static final Map<Integer, String> INPUT_SIDE_MAP = Map.of(
            0, "a",
            1, "b",
            2, "ab"

    );

    public static boolean within30Seconds(LocalDateTime a, LocalDateTime b) {
        if (a == null || b == null) {
            return false;
        }
        long delta = ChronoUnit.SECONDS.between(a, b); // 负值表示 b 早于 a
        return Math.abs(delta) <= 15;
    }


    @Autowired
    DoorplateService doorplateService;

    public void handDOUBLEMODEL(DoorplateFlushEntity doorplateFlushEntity,DoorplateEntity doorplateEntity, Integer doorplateId, Integer doorplateFlushId,
                                String templateBlocks, String mac, String templateBgPath, String templateUserId, String stringBlocks,String uuid,String side) {

        log.error("进入双模设备");
        RefreshCardBo cardBo = RefreshCardBo.builder()
                .mac(mac)
                .cardType(doorplateEntity.getEpdsize())
                //.cardType(String.valueOf(doorplateEntity.getEpdsize()))
                .build();
        int picValue = 0;
        //更新下发状态
        doorplateflushDoorplatesMapper.updateFlushStatus(doorplateFlushId, doorplateId,
                WifiDeviceFlushStatusEnum.FLUSHING.getCode());

        //下发刷新任务
        // String doorplatePath = picturePathUtils.getDoorplatePathManual(mac, doorplateFlushId);
        List<TemplateTypeBo> templateTypeBoList = templateTypeMapper.list();


        TemplateTypeBo templateTypeBo = templateTypeBoList.stream()
                //  .filter(o -> o.getCardType().equals(doorplateEntity.getEpdsize()))
                .filter(o -> o.getCardType().equals(doorplateEntity.getEpdsize()))
                .findFirst()
                .orElse(null);

       // templateTypeBo.setCompressVer(0);
        String binName = "WIFI_" + MacUtils.format(mac, true, "") + ".bin";
        standardImageGenerator.generateFromTemplate(picValue, templateBlocks, templateUserId,
                stringBlocks, templateBgPath,
                binPath + File.separator + "WIFI_" + MacUtils.format(mac, true, "") + ".bin", EpdCategory.BLUETOOTH, templateTypeBo);


        //发送

        String rid = "1";


        //OrderEntity orderEntity = new OrderEntity(String.valueOf(doorplateFlushEntity.getId()),criteria.getSide(),rid,binName);
        OrderEntity orderEntity = new OrderEntity(String.valueOf(doorplateFlushEntity.getId()), side, rid, binName);
       // doorplateFlushMapper.updateReportId(uuid,orderEntity.getCmdId());
        distributionTask.sendMessage2DeviceWIFIWeb(orderEntity, cardBo, uuid);


    }

    public void handWIFI(DoorplateEntity doorplateEntity, Integer doorplateId, Integer doorplateFlushId,
                         String templateBlocks, String mac, String templateBgPath, String templateUserId, String stringBlocks) {
        int picValue = WifiDeviceEpdSizeEnum.getPicValueByCode(Integer.valueOf(doorplateEntity.getEpdsize()));
        log.error("进入wifi门派");
        try {

            //更新下发状态
            doorplateflushDoorplatesMapper.updateFlushStatus(doorplateFlushId, doorplateId,
                    WifiDeviceFlushStatusEnum.FLUSHING.getCode());

            //下发刷新任务
            String doorplatePath = picturePathUtils.getDoorplatePathManual(mac, doorplateFlushId);
            TemplateTypeBo templateTypeBo = TemplateTypeBo.builder()
                    .compressVer(1)
                    .colorValue("[{\"name\":\"白色;White\",\"value\":-1},{\"name\":\"黑色;Black\",\"value\":-16777216},{\"name\":\"红色;Red\",\"value\":-65536}]")
                    .build();
            standardImageGenerator.generateFromTemplate(picValue, templateBlocks, templateUserId,
                    stringBlocks, templateBgPath, doorplatePath, EpdCategory.WIFI, templateTypeBo);
        } catch (Exception e) {
            log.error("门牌刷新失败mac:{}, 异常:{}", mac, e);
        }
    }

    public void flush(WifiFlushCriteria criteria) {

        Integer doorplateFlushId = criteria.getId();
        DoorplateFlushEntity doorplateFlushEntity = doorplateFlushMapper.selectTemplateById(doorplateFlushId);
        if (doorplateFlushEntity == null) {
            throw new BusinessException(ResultCodeUtils.appendMessage(ResultCode.DOORPLATE_TASK_NOT_EXIST, String.valueOf(doorplateFlushId)));

        }

// 关键：用“现在”比“上次时间”
        if (within30Seconds(doorplateFlushEntity.getUpdateTime(), LocalDateTime.now())) {
            throw new BusinessException("操作过于频繁，请 10 秒后再试");
        }

// 3. 刷新锁时间并提交
        doorplateFlushEntity.setUpdateTime(LocalDateTime.now());
        doorplateFlushMapper.update1(doorplateFlushEntity);   // 需事务提交
        //取模板内容
        String doorplateTemplateId = doorplateFlushEntity.getDoorplateTemplateId();
        TemplateEntity templateEntity = templateMapper.selectById(doorplateTemplateId);
        String templateBlocks = templateEntity.getBlocks();
        String templateBgPath = templateEntity.getPath();
        String templateUserId = templateEntity.getUserId();

        //取要刷新的设备内容
        List<DoorplateFlushDoorplatesEntity> flushDevices = doorplateflushDoorplatesMapper.selectByDoorplateFlushId(doorplateFlushId);
        log.error("asdas" + criteria.getSide());
        String side = INPUT_SIDE_MAP.get(criteria.getSide());
        List<Integer> wifiIds = criteria.getWifiIds();
        String uuid = String.valueOf(UUID.randomUUID());


        flushDevices.forEach(flushDevice -> {
            //只处理本次要刷新的wifi设备
            Integer doorplateId = flushDevice.getDoorplateId();
            if (!wifiIds.contains(doorplateId)) {
                return;
            }

            //刷新参数
            String stringBlocks = flushDevice.getStringBlocks();

            DoorplateEntity doorplateEntity = doorplateMapper.selectById(doorplateId);
            if (doorplateEntity == null) {
                return;
            }
            String mac = doorplateEntity.getMac();
            //wifi 处理
            String epdsize = doorplateEntity.getEpdsize();


            if (!EPD_SIZE.contains(epdsize)) {
               handDOUBLEMODEL(doorplateFlushEntity,doorplateEntity, doorplateId, doorplateFlushId, templateBlocks, mac, templateBgPath, templateUserId, stringBlocks,uuid,side);

            }else {
                handWIFI(doorplateEntity, doorplateId, doorplateFlushId, templateBlocks, mac, templateBgPath, templateUserId, stringBlocks);
            }


        });
    }

    public List<DoorplateflushInfoBo> getFlushInfo(int doorplateFlushId) {
        List<DoorplateflushInfoBo> list = doorplateflushDoorplatesMapper.selectFlushInfoByDoorplateFlushId(doorplateFlushId);
        return CollectionUtils.isEmpty(list) ? Lists.newArrayListWithCapacity(0) : list;
    }

    private ThreadLocal<List<Integer>> doorplateIdsTL = new ThreadLocal<>();

    /**
     * 删除门牌前的回调
     *
     * @param doorplateId
     */
    public void beforeDeleteDoorplateCallback(int doorplateId) {
        //删门牌刷新任务中的设备，需要更新刷新任务的统计数量
        List<Integer> doorplateIds = doorplateflushDoorplatesMapper.selectDoorplateFlushIdByDoorplateId(doorplateId);
        if (!CollectionUtils.isEmpty(doorplateIds)) {
            doorplateIdsTL.set(doorplateIds);
        }
    }

    public void afterDeleteDoorplateCallback(int doorplateId) {
        //删门牌刷新任务中的设备，需要更新刷新任务的统计数量
        List<Integer> doorplateIds = doorplateIdsTL.get();
        if (!CollectionUtils.isEmpty(doorplateIds)) {
            doorplateIds.forEach(id -> doorplateFlushMapper.updateCardsAndOkCards(id));
            doorplateIdsTL.remove();
        }
    }

    /**
     * 更新预览图
     *
     * @param templateId
     * @param previewPath
     */
    public void updatePreviewPath(String templateId, String previewPath) {
        doorplateFlushMapper.updatePreviewPath(templateId, previewPath);
    }


}
