package com.boe.epd.scp.application.service;

import com.boe.epd.scp.application.assembler.PlatformSettingAssembler;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.interfaces.rest.dto.PlatformSettingDto;
import com.boe.epd.scp.repository.entity.PlatformSettingEntity;
import com.boe.epd.scp.repository.mapper.AuthorizationMapper;
import com.boe.epd.scp.repository.mapper.PlatformSettingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

/**
 * @author JessieLzx
 * @since  2022/2/8
 */
@Service
@Slf4j
public class PlatformSettingApplication {

    @Autowired
    private PlatformSettingMapper platformSettingMapper;

    @Autowired
    private AuthorizationMapper authorizationMapper;

    @Autowired
    private FileService fileService;

    public Integer addOrUpdate(MultipartFile file, String title) {
        String userId = RequestHeaderContextHolder.getUserId();
        //查数据库里有没有这个用户下的数据
        PlatformSettingEntity entity = platformSettingMapper.selectByUserId(userId);
        if (entity == null) {
            String path = fileService.uploadPlatformLogo(file);
            PlatformSettingEntity platformSettingEntity = new PlatformSettingEntity();
            platformSettingEntity.setUserId(userId);
            platformSettingEntity.setCreateTime(LocalDateTime.now());
            platformSettingEntity.setLogo(path);
            platformSettingEntity.setTitle(title);
            return platformSettingMapper.insert(platformSettingEntity);
        }
        if (entity != null) {
            entity.setCreateTime(LocalDateTime.now());
            if (file == null) {
                entity.setLogo(entity.getLogo());
            }
            if (file != null) {
                String path = fileService.uploadPlatformLogo(file);
                entity.setLogo(path);
            }
            entity.setTitle(title);
            return platformSettingMapper.update(entity);
        }
        //it is never gonna happen
        return null;
    }

    public PlatformSettingDto getByNormalAdminId() {
        //找到当前登录者是普通管理员 or 普通用户
        Integer roleId = RequestHeaderContextHolder.getRoleId();
        String normalAdminUserId = null;
        //如果是普通管理员
        if (roleId == 3) {
            normalAdminUserId = RequestHeaderContextHolder.getUserId();
        }
        //如果是普通用户
        if (roleId == 4) {
            //先找到此用户对应的普通管理员
            normalAdminUserId = authorizationMapper.selectParentUserIdByUserId(RequestHeaderContextHolder.getUserId());
        }
        PlatformSettingEntity entity = platformSettingMapper.selectAllByUserId(normalAdminUserId);
        return PlatformSettingAssembler.INSTANCE.convertToDto(entity);
    }
}
