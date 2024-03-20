package com.boe.epd.scp.application.service;

import ai.onnxruntime.OrtException;
import com.alibaba.fastjson.JSON;
import com.boe.epd.scp.application.assembler.PictureLibraryAssembler;
import com.boe.epd.scp.application.criteria.OptimizeImageCriteria;
import com.boe.epd.scp.application.criteria.PictureLibraryCriteria;
import com.boe.epd.scp.application.criteria.PictureLibraryPageCriteria;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.image.engine.ImageEngine;
import com.boe.epd.scp.image.engine.ImageEngineException;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.infrastructure.service.FileService;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.dto.PictureLibraryDto;
import com.boe.epd.scp.repository.entity.PictureLibraryEntity;
import com.boe.epd.scp.repository.enums.PictureLibrarySharedEnum;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import com.boe.epd.scp.repository.mapper.PictureLibraryMapper;
import com.boe.epd.scp.repository.qo.PictureLibraryQo;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jboss.marshalling.ByteInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

/**
 * @author panhong
 * @date 2022/2/15 15:41
 */
@Service
@Slf4j
public class PictureLibraryApplication {

    private static final Integer MAX_PIC_NUM = 50;

    @Autowired
    private FileService fileService;

    @Autowired
    private PictureLibraryMapper pictureLibraryMapper;

    @Autowired
    private ImageEngine imageEngine;


    @Transactional(rollbackFor = Exception.class)
    public Integer upload(MultipartFile file, String size) {
        // 判断个人图片数量(未共享)
        if (count() >= MAX_PIC_NUM) {
            //ResultCode.PICTURE_LIBRARY_MAX_50
            throw new BusinessException(ResultCode.EXCEED_LIMITS);
        }
        // 判断文件名是否已存在
        if (StringUtils.isEmpty(file.getOriginalFilename())) {
            throw new BusinessException(ResultCode.PICTURE_LIBRARY_UPLOAD_FAILED);
        }
        // 上传图片
        String path = fileService.uploadBg(file);
        // 保存数据库
        try {
            return add(path, path, size);
        } catch (Exception e) {
            // 删除图片
            deleteFile(path, PictureLibrarySharedEnum.NOT_SHARED.getType(), RequestHeaderContextHolder.getUserId());
            throw new BusinessException(ResultCode.PICTURE_LIBRARY_UPLOAD_FAILED);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer share(Integer id) {
        // 获取文件信息
        PictureLibraryEntity entity = pictureLibraryMapper.selectByPrimaryKey(id);
        // 复制文件
        String path = fileService.copy(entity.getPath(), entity.getUserId());
        // 删除文件
        fileService.delete(entity.getPath(), PictureLibrarySharedEnum.NOT_SHARED.getType(), entity.getUserId());
        // 更改图片信息
        entity = PictureLibraryEntity.builder().id(id).path(path)
                .isShared(PictureLibrarySharedEnum.SHARED.getType()).build();
        return updateByPrimaryKey(entity);
    }

    public Integer edit(PictureLibraryCriteria criteria) {
        // 获取图片格式
        PictureLibraryEntity entity = pictureLibraryMapper.selectByPrimaryKey(criteria.getId());
        if (RequestHeaderContextHolder.getRoleId() == SysRoleEnum.NORMAL_ADMIN && entity.getIsShared().equals(PictureLibrarySharedEnum.SHARED.getType())) {
            throw new BusinessException("普通管理员不具备该权限");
        }
        String name = criteria.getName() + entity.getName().substring(entity.getName().lastIndexOf("."));

        boolean isExist = isExist(criteria.getId(), name);
        if (isExist) {
            throw new BusinessException(ResultCode.PICTURE_LIBRARY_ALREADY_EXISTS);
        }
        entity = PictureLibraryEntity.builder().id(criteria.getId()).name(name).build();
        return updateByPrimaryKey(entity);
    }

    @Transactional(rollbackFor = Exception.class)
    public Integer remove(Integer id) {
        // 获取图片路径
        PictureLibraryEntity entity = pictureLibraryMapper.selectByPrimaryKey(id);
        if (RequestHeaderContextHolder.getRoleId() == SysRoleEnum.NORMAL_ADMIN && entity.getIsShared().equals(PictureLibrarySharedEnum.SHARED.getType())) {
            throw new BusinessException(ResultCode.ROLE_ERROR);
        }
        String path = entity.getPath();
        // 删除操作
        int res = pictureLibraryMapper.deleteByPrimaryKey(id);
        if (res > 0) {
            deleteFile(path, entity.getIsShared(), entity.getUserId());
        }
        return res;
    }

    public PageResponseDto<PictureLibraryDto> page(PictureLibraryPageCriteria criteria) {
        PictureLibraryQo qo = PictureLibraryQo.builder()
                .name(criteria.getName())
                .isShared(criteria.getIsShared()).size(criteria.getSize()).build();
        if (RequestHeaderContextHolder.getRoleId() == SysRoleEnum.NORMAL_ADMIN && criteria.getIsShared().equals(PictureLibrarySharedEnum.NOT_SHARED.getType())) {
            qo.setUserId(RequestHeaderContextHolder.getUserId());
        }

        PageInfo<PictureLibraryEntity> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> pictureLibraryMapper.list(qo));
        List<PictureLibraryEntity> entities = pageInfo.getList();
        entities.forEach(e ->
                e.setName(e.getName().substring(0, e.getName().lastIndexOf(".")))
        );
        List<PictureLibraryDto> dtos = PictureLibraryAssembler.INSTANCE.convert2Dtos(entities);
        return PageResponseDto.<PictureLibraryDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    /**
     * 可供模板使用的底图
     *
     * @param criteria
     * @return
     */
    public PageResponseDto<PictureLibraryDto> pageAvailable(PictureLibraryPageCriteria criteria) {
        PictureLibraryQo qo = PictureLibraryQo.builder()
                .name(criteria.getName()).userId(RequestHeaderContextHolder.getUserId()).build();

        PageInfo<PictureLibraryEntity> pageInfo = PageMethod.startPage(criteria.getPageNum(), criteria.getPageSize(), true).
                doSelectPageInfo(() -> pictureLibraryMapper.listAvailable(qo));
        List<PictureLibraryEntity> entities = pageInfo.getList();
        entities.forEach(e ->
                e.setName(e.getName().substring(0, e.getName().lastIndexOf(".")))
        );
        List<PictureLibraryDto> dtos = PictureLibraryAssembler.INSTANCE.convert2Dtos(entities);
        return PageResponseDto.<PictureLibraryDto>builder()
                .total(pageInfo.getTotal()).list(dtos).current(criteria.getPageNum()).build();
    }

    /**
     * 用户已建图片数量（未共享）
     *
     * @return
     */
    public int count() {
        return pictureLibraryMapper.count(RequestHeaderContextHolder.getUserId());
    }

    public void optimizeImage(OptimizeImageCriteria criteria, HttpServletResponse response) {
        String image = criteria.getImage();
        String colorValue = JSON.toJSONString(criteria.getColors());
        BufferedImage src;
        try {
            if (image.startsWith("http")) {
                src = ImageIO.read(new URL(image));
            } else {
                byte[] decode = Base64.getDecoder().decode(image);
                ByteArrayInputStream inputStream = new ByteArrayInputStream(decode);
                src = ImageIO.read(inputStream);
                inputStream.close();
            }
            if (src != null) {
                BufferedImage dst = imageEngine.optimizeImage(src, colorValue);
                ServletOutputStream outputStream = response.getOutputStream();
                ImageIO.write(dst, "png", outputStream);
                outputStream.close();
            }
        } catch (IOException | OrtException e) {
            log.error("optimize image error:", e);
        }
    }

    private boolean isExist(Integer id, String name) {
        PictureLibraryQo qo = PictureLibraryQo.builder()
                .id(id)
                .name(name)
                .isShared(PictureLibrarySharedEnum.NOT_SHARED.getType())
                .userId(RequestHeaderContextHolder.getUserId())
                .build();
        PictureLibraryEntity entity = pictureLibraryMapper.isExist(qo);
        return entity != null;
    }

    private Integer add(String name, String path, String size) {
        PictureLibraryEntity entity = PictureLibraryEntity.builder()
                .name(name).path(path).isShared(PictureLibrarySharedEnum.NOT_SHARED.getType()).size(size).build();
        entity.setUserId(RequestHeaderContextHolder.getUserId());
        entity.setCreateBy(RequestHeaderContextHolder.getUserName());
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateTime(LocalDateTime.now());
        pictureLibraryMapper.insert(entity);
        return entity.getId();
    }

    private Integer updateByPrimaryKey(PictureLibraryEntity entity) {
        entity.setUpdateBy(RequestHeaderContextHolder.getUserName());
        entity.setUpdateTime(LocalDateTime.now());
        return pictureLibraryMapper.updateByPrimaryKey(entity);
    }

    private void deleteFile(String path, Integer isShared, String userId) {
        fileService.delete(path, isShared, userId);
    }

}
