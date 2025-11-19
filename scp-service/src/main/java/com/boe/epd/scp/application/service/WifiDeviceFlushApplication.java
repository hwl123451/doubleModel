package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.WifiDeviceAssembler;
import com.boe.epd.scp.application.criteria.WifiDeviceFlushCriteria;
import com.boe.epd.scp.application.criteria.WifiDeviceFlushListCriteria;
import com.boe.epd.scp.application.criteria.WifiFlushCriteria;
import com.boe.epd.scp.domain.authorization.AuthorizationDomainService;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.image.engine.StandardImageGenerator;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.util.TemplateUtils;
import com.boe.epd.scp.interfaces.rest.dto.*;
import com.boe.epd.scp.repository.bo.conference.DoorplateBo;
import com.boe.epd.scp.repository.bo.conference.DoorplateFlushBo;
import com.boe.epd.scp.domain.wifi.device.beans.doorplateFlush.DoorplateFlush;
import com.boe.epd.scp.domain.wifi.device.service.DoorplateService;
import com.boe.epd.scp.infrastructure.util.TimeUtils;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.repository.bo.doorplate.DoorplateflushInfoBo;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.entity.DoorplateFlushDoorplatesEntity;
import com.boe.epd.scp.repository.entity.DoorplateTemplateEntity;
import com.boe.epd.scp.repository.entity.TemplateEntity;
import com.boe.epd.scp.repository.enums.WifiDeviceEpdSizeEnum;
import com.boe.epd.scp.repository.mapper.*;
import com.boe.epd.scp.repository.qo.WifiDeviceFlushListQo;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModelProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.reflect.Array;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Service
@Slf4j
public class WifiDeviceFlushApplication {
    public static final List<String> EPD_SIZE = Arrays.asList("0", "1", "2");

    @Autowired
    private DoorplateService doorplateService;

    @Autowired
    private AuthorizationDomainService authorizationDomainService;

    @Autowired
    private DoorplateflushDoorplatesMapper doorplateflushDoorplatesMapper;

    @Autowired
    private DoorplateFlushMapper doorplateFlushMapper;

    @Autowired
    private TemplateMapper templateMapper;

    @Autowired
    private DoorplateMapper doorplateMapper;

    @Autowired
    private TemplateTypeMapper templateTypeMapper;

    private final static int MAX_CNT=50;

    @Transactional(rollbackFor = Exception.class)
    public int save(WifiDeviceFlushCriteria criteria){

        DoorplateFlush doorplateFlush = WifiDeviceAssembler.INSTANCE.convert2DoorplateFlush(criteria);
        doorplateFlush.setId(null);
        Integer doorplateId = criteria.getWifis().get(0).getId();
        //根据wifi模板id取模板预览图,设备尺寸
        setDoorplateTemplateParams(doorplateFlush, doorplateId);

        //门牌刷新表
        int id = doorplateService.addDoorplateFlush(doorplateFlush);
        //门牌刷新与门牌关联表
        doorplateService.addDoorplateFlushDoorplates(id, criteria.getWifis());

        return id;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(WifiDeviceFlushCriteria criteria){

        DoorplateFlush doorplateFlush = WifiDeviceAssembler.INSTANCE.convert2DoorplateFlush(criteria);

        Integer doorplateId = criteria.getWifis().get(0).getId();
        //根据wifi模板id取模板预览图,设备尺寸
        setDoorplateTemplateParams(doorplateFlush, doorplateId);

        //门牌刷新表
        doorplateService.updateDoorplateFlush(doorplateFlush);

        //门牌刷新与门牌关联表
        doorplateService.updateDoorplateFlushDoorplates(doorplateFlush.getId(), criteria.getWifis());


    }

    public void delete(int id){
        //正在刷新的也可以删
        doorplateFlushMapper.delete(id);
    }


    public PageResponseDto<WifiDeviceFlushDto> page(WifiDeviceFlushListCriteria criteria) {

        WifiDeviceFlushListQo qo = new WifiDeviceFlushListQo();
        BeanUtils.copyProperties(criteria, qo);

        List<String> userIds = authorizationDomainService.getAuthorization();
        if(userIds != null && userIds.size() == 0){
            //没有权限
            return PageResponseDto.<WifiDeviceFlushDto>builder()
                    .total(0L).list(Lists.newArrayListWithCapacity(0)).current(0).build();
        }

        qo.setUserIds(userIds);

        PageInfo<DoorplateFlushBo> pageInfo = PageHelper.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> doorplateFlushMapper.selectList(qo));

        List<DoorplateFlushBo> entities = pageInfo.getList();
        List<WifiDeviceFlushDto> dtos = null;
        if (pageInfo.getTotal() > 0 && CollectionUtils.isNotEmpty(entities)) {
            //属性转化
            dtos = WifiDeviceAssembler.INSTANCE.convertBo2WifiDeviceFlushDtos(entities);

            //刷新时间
            List<Integer> doorplateFlushIds = entities.stream().map(DoorplateFlushBo::getId).collect(Collectors.toList());
            Map<Integer, LocalDateTime> flushTimeMap = doorplateService.getFlushTime(doorplateFlushIds);

            for (WifiDeviceFlushDto dto: dtos) {
                Integer id = dto.getId();
                LocalDateTime flushTime = flushTimeMap.get(id);
                dto.setFlushTime(TimeUtils.localDateTime2date(flushTime));
            }

            for (int i = 0; i < entities.size(); i++) {
                DoorplateFlushBo doorplateFlushBo = entities.get(i);
                if ("0".equals(doorplateFlushBo.getEpdsize())) {
                    dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("0")));
                } else if ("1".equals(doorplateFlushBo.getEpdsize())) {
                    dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("1")));
                } else if ("2".equals(doorplateFlushBo.getEpdsize())) {
                    dtos.get(i).setEpdSizeName(WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf("2")));
                } else {
                    TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(doorplateFlushBo.getEpdsize());
                    dtos.get(i).setEpdSizeName(templateTypeBo.getSizeName());
                }
            }
        }

        return PageResponseDto.<WifiDeviceFlushDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();

    }

    /**
     * 刷新
     * @param criteria
     * @return
     */
    public void flush(WifiFlushCriteria criteria){
        doorplateService.flush(criteria);
    }

    /**
     * 获取刷新状态
     * @param id
     * @return
     */
    public List<DoorplateflushInfoDto> flushInfo(int id){
        List<DoorplateflushInfoBo> list = doorplateService.getFlushInfo(id);
        return WifiDeviceAssembler.INSTANCE.convertBo2DoorplateflushInfoDtos(list);
    }

    /**
     * 详情
     * @param id
     * @return
     */
    public WifiDeviceFlushDetailDto detail(int id){

        WifiDeviceFlushDetailDto dto = new WifiDeviceFlushDetailDto();

        //设置刷新任务
        DoorplateFlushBo doorplateFlushBo = doorplateFlushMapper.selectById(id);

        dto.setDoorplateFlushId(doorplateFlushBo.getId());
        dto.setName(doorplateFlushBo.getName());

        //设置模板的参数
        String templateId = doorplateFlushBo.getDoorplateTemplateId();

        TemplateEntity templateEntity = templateMapper.selectById(templateId);
        if(templateEntity != null){
            dto.setTemplateId(templateId);
            dto.setPreviewPath(templateEntity.getBlocks());
            dto.setScreenType(templateEntity.getScreenType());
        }

        //设置设备参数
        List<DoorplateFlushDoorplatesEntity> entities = doorplateflushDoorplatesMapper.selectByDoorplateFlushId(id);
        if(!CollectionUtils.isEmpty(entities)){
            entities.forEach(t->{

                Integer doorplateId = t.getDoorplateId();
                String stringBlocks = t.getStringBlocks();
                List<String> params = TemplateUtils.convertStringBlocks2Params(stringBlocks);

                DoorplateEntity doorplateEntity = doorplateMapper.selectById(doorplateId);
                if(doorplateEntity == null){
                    return;
                }
                TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(doorplateEntity.getEpdsize());
                WifiDeviceFlushDetailDeviceDto deviceDto = WifiDeviceFlushDetailDeviceDto.builder().id(doorplateId)
                        .name(doorplateEntity.getName()).mac(doorplateEntity.getMac())
                        .status(DoorplateService.changeReportTime2Status(doorplateEntity.getReportTime()))
                        .epdSizeName(EPD_SIZE.contains(doorplateEntity.getEpdsize()) ?
                                WifiDeviceEpdSizeEnum.getNameByCode(Integer.valueOf(doorplateEntity.getEpdsize())) :
                                templateTypeBo.getSizeName()).params(params)
                        .build();

                dto.getDevices().add(deviceDto);
            });
        }

        return dto;
    }



    /**
     * 设置模板的参数
     * @param doorplateFlush
     */
    private void setDoorplateTemplateParams(DoorplateFlush doorplateFlush, Integer id){
        String doorplateTemplateId = doorplateFlush.getDoorplateTemplateId();
        TemplateEntity templateEntity = templateMapper.selectById(doorplateTemplateId);
        doorplateFlush.setPreviewPath(templateEntity.getBlocks());
        DoorplateEntity entity = doorplateMapper.selectById(id);
        TemplateTypeBo templateTypeBo = templateTypeMapper.selectByCardType(entity.getEpdsize());
        doorplateFlush.setEpdsize(templateTypeBo.getSizeName());
    }

    public boolean isExceed(){
        String userId= RequestHeaderContextHolder.getUserId();
        return doorplateFlushMapper.count(userId)>=MAX_CNT;
    }
}
