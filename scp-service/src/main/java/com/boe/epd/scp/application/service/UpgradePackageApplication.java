package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.criteria.*;
import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.domain.wifi.device.converter.UpgradePackageConverter;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.infrastructure.util.PicturePathUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.UpgradePackageDto;
import com.boe.epd.scp.repository.entity.UpgradeHistoryEntity;
import com.boe.epd.scp.repository.entity.UpgradePackageEntity;
import com.boe.epd.scp.repository.enums.UpgradeStatusEnum;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.repository.mapper.UpgradeHistoryMapper;
import com.boe.epd.scp.repository.mapper.UpgragePackageMapper;
import com.boe.epd.scp.repository.qo.UpgradePackageQo;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/11 12:05
 */
@Service
@Slf4j
public class UpgradePackageApplication {
    @Autowired
    private FileService fileService;

    @Autowired
    private UpgragePackageMapper upgragePackageMapper;

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    @Autowired
    private PicturePathUtils picturePathUtils;

    @Autowired
    private UploadConfig uploadConfig;

    @Autowired
    private UpgradeHistoryMapper upgradeHistoryMapper;

    @Autowired
    private ApBroker apBroker;


    @Resource
    DistributionTask distributionTask;

    public String upload(MultipartFile file) {
        return fileService.uploadUpgradeFile(file);
    }

    public  void otaDoubleModelDevice(DoubleModelOTATaskCriteria doubleModelOTATaskCriteria){
        distributionTask.otaDistributionTransactional(doubleModelOTATaskCriteria.getOtaId(),doubleModelOTATaskCriteria.getMac());
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer add(UpgradePackageCriteria criteria) {
        if(criteria.getType()!=null && criteria.getType().equals("CG_74")){
            log.error("进入双模");
            UpgradePackageEntity entity = UpgradePackageConverter.INSTANCE.criteriaConvertToEntity(criteria);
            String fileName = entity.getFileName();
            if(criteria.getFileName()!=null&& criteria.getBluetoothFileName()!=null){
                fileName =fileName+ "@" + criteria.getBluetoothFileName();
            }else {
                throw new BusinessException(ResultCode.UPLOAD_FILE_TYPE_ERROR);
            }
            log.error(fileName);
            entity.setFileName(fileName);
            entity.setCreateTime(LocalDateTime.now());
            entity.setUserId(RequestHeaderContextHolder.getUserId());
            entity.setUpdateTime(LocalDateTime.now());
            entity.setFwType(criteria.getFwType());
            entity.setDeviceType(criteria.getDeviceType());
            if (upgragePackageMapper.versionCheck(criteria.getVersion()) > 0) {
                if (criteria.getCover() == null || criteria.getCover() == 0) {
                    throw new BusinessException(ResultCode.VERSION_EXISTS);
                } else {
                    return upgragePackageMapper.updateByVersion(entity);
                }
            }
            return upgragePackageMapper.insert(entity);


        }else {
            UpgradePackageEntity entity = UpgradePackageConverter.INSTANCE.criteriaConvertToEntity(criteria);
            entity.setCreateTime(LocalDateTime.now());
            entity.setUserId(RequestHeaderContextHolder.getUserId());
            entity.setUpdateTime(LocalDateTime.now());
            if (upgragePackageMapper.versionCheck(criteria.getVersion()) > 0) {
                if (criteria.getCover() == null || criteria.getCover() == 0) {
                    throw new BusinessException(ResultCode.VERSION_EXISTS);
                } else {
                    return upgragePackageMapper.updateByVersion(entity);
                }
            }
            return upgragePackageMapper.insert(entity);
        }


    }

    public List<UpgradePackageDto> list(UpgradePackageQo qo) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        qo.setUserIds(userIds);
        List<UpgradePackageEntity> entities = upgragePackageMapper.list(qo);
        return UpgradePackageConverter.INSTANCE.convertToListDto(entities);
    }

    public PageResponseDto<UpgradePackageDto> page(UpgradeListCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        criteria.setUserIds(userIds);
        UpgradePackageQo qo = UpgradePackageQo.builder()
                //.userIds(userIds)
                .type(criteria.getType())
                .version(criteria.getVersion())
                .build();
        PageInfo<UpgradePackageEntity> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> upgragePackageMapper.page(qo));
        PageInfo<UpgradePackageDto> dtoPageInfo = UpgradePackageConverter.INSTANCE.convertToPageDto(pageInfo);
        return PageResponseDto.<UpgradePackageDto>builder()
                .total(dtoPageInfo.getTotal()).list(dtoPageInfo.getList()).current(criteria.getPageNum()).build();
    }

    public PageResponseDto<UpgradePackageDto> page1(UpgradeListCriteria criteria) {
        List<String> userIds = authorizationDomainService.getAuthorization();
        criteria.setUserIds(userIds);
        UpgradePackageQo qo = UpgradePackageQo.builder()
                //.userIds(userIds)
                .type(criteria.getType())
                .version(criteria.getVersion())
                .isValid(criteria.getIsValid())
                .build();
        PageInfo<UpgradePackageEntity> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> upgragePackageMapper.page1(qo));
        PageInfo<UpgradePackageDto> dtoPageInfo = UpgradePackageConverter.INSTANCE.convertToPageDto(pageInfo);
        return PageResponseDto.<UpgradePackageDto>builder()
                .total(dtoPageInfo.getTotal()).list(dtoPageInfo.getList()).current(criteria.getPageNum()).build();
    }

    public void valid(UpgradeValidCriteria criteria) {
        upgragePackageMapper.setValid(criteria.getId(), criteria.getValid());
    }

    @Transactional(rollbackFor = Exception.class)
    public void upgrade(Integer id, String mac) {
        UpgradePackageEntity entity = upgragePackageMapper.selectById(id);
        if (entity == null) {
            return;
        }
        File dir = new File(picturePathUtils.getUpgradeFileRootPath(mac));
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String source = uploadConfig.getUpgradePath() + File.separator + entity.getFileName();
        String dest = dir.getPath() + File.separator + entity.getFileName();
        fileService.copyFile(source, dest);
        String userId = RequestHeaderContextHolder.getUserId();
        UpgradeHistoryEntity upgradeHistoryEntity = UpgradeHistoryEntity.builder().mac(mac).version(entity.getVersion()).userId(userId).status(UpgradeStatusEnum.UPGRADING.getCode())
                .createTime(LocalDateTime.now()).updateTime(LocalDateTime.now()).build();
        upgradeHistoryMapper.insert(upgradeHistoryEntity);
    }

    public void upgradeAp(String mac) {
        String messageId = "sc-ota-" + System.currentTimeMillis() / 1000;
        apBroker.upgradeApBle(mac, messageId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void upgradeBatch(UpgradeBatchCriteria criteria) {
        String[] array = criteria.getMacs().split(",");
        if (ArrayUtils.isEmpty(array)) {
            throw new BusinessException(ResultCode.DEVICE_NULL);
        } else {
            Arrays.stream(array).forEach(mac -> upgrade(criteria.getId(), mac));
        }
    }
}
