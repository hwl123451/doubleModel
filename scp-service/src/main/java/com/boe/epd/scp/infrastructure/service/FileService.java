package com.boe.epd.scp.infrastructure.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.image.engine.ImageEngine;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.infrastructure.interceptor.RequestHeaderContextHolder;
import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.repository.enums.FileFormatEnum;
import com.boe.epd.scp.repository.enums.PictureLibrarySharedEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.Base64;
import java.util.stream.Collectors;

/**
 * @Description: 文件上传
 * @author: JessieLzx
 * @date: 2021/4/21 8:51
 */
@Service
@Slf4j
public class FileService {

    @Autowired
    private UploadConfig uploadConfig;
    @Autowired
    private ImageEngine imageEngine;

    private String generateFilePathBg(String fileName, String userId) {
        String path = MessageFormat.format(uploadConfig.getTemplateBgPath(), userId) + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
            hideDir(dir);
        }
        return path + fileName;
    }

    private String generateFilePathShareBg(String filename) {
        String path = uploadConfig.getTemplateShareBgPath() + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return path + filename;
    }

    private String generateFilePathUserBg(String filename) {
        String path = uploadConfig.getTemplateUserBgPath() + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return path + filename;
    }

    private String generateFilePathUserBg(String fileName, String userId) {
        String path = MessageFormat.format(uploadConfig.getTemplateUserBgPath(), userId) + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
            hideDir(dir);
        }
        return path + fileName;
    }

    private String generateFilePathLogo(String fileName) {
        String path = MessageFormat.format(uploadConfig.getTemplateLogoPath(), RequestHeaderContextHolder.getUserId()) + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return path + fileName;
    }

    private String generateFilePathPlatform(String fileName) {
        String path = uploadConfig.getPlatformLogoPath() + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return path + fileName;
    }

    private String generateFilePathDocument(String fileName, String lang) {
        String path = uploadConfig.getDocumentPath() + File.separator + lang + File.separator;
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return path + fileName;
    }

    private void hideDir(File dir) {
        if (dir.isDirectory()) {
            String string = " attrib +H " + dir.getAbsolutePath();
            try {
                Runtime.getRuntime().exec(string);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 本地图片转换Base64的方法
     *
     * @param imgPath
     */
    public String imageToBase64(String imgPath) {
        byte[] data = null;
        // 读取图片字节数组
        try {
            InputStream in = new FileInputStream(imgPath);
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        // 对字节数组Base64编码
        Base64.Encoder encoder = Base64.getEncoder();
        String encode = encoder.encodeToString(data);
        // 返回Base64编码过的字节数组字符串
        System.out.println("本地图片转换Base64:" + encode);
        return encode;
    }

    /**
     * 保存文件--背景图
     *
     * @param file
     */
    public String uploadBg(MultipartFile file) {
        String fileName = checkFile(file);
        try {
            String path = generateFilePathUserBg(fileName, RequestHeaderContextHolder.getUserId());
            write(path, file.getInputStream());
            return fileName;
        } catch (Exception e) {
            log.error("上传文件出现异常", e);
            throw new BusinessException(ResultCode.PICTURE_LIBRARY_UPLOAD_FAILED);
        }
    }

    /**
     * 复制文件
     *
     * @param fileName
     * @param userId
     * @return
     */
    public String copy(String fileName, String userId) {
        // 源文件地址
        String srcPicPath = generateFilePathUserBg(fileName, userId);
        // 目标文件地址
        String desPicPath = generateFilePathShareBg(fileName);
        copyFile(srcPicPath, desPicPath);
        return fileName;
    }

    public void copyFile(String srcPicPath, String desPicPath) {
        try (var fis = new FileInputStream(srcPicPath); var fos = new FileOutputStream(desPicPath)) {
            var buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) != -1) {
                fos.write(buf, 0, len);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new BusinessException(e);
        }
    }

    public String copyBgToTemplate(String filename, String userId, boolean shareBg, int bgWidth, int bgHeight, String templateId, String colorValue) {
        String srcPicPath = shareBg ? generateFilePathShareBg(filename) : generateFilePathUserBg(filename, userId == null ? RequestHeaderContextHolder.getUserId() : userId);
        return copyBgToTemplate(srcPicPath, filename, bgWidth, bgHeight, templateId, colorValue);
    }

    public String copyBgToTemplate(String srcPath, String fileName, int bgWidth, int bgHeight, String templateId, String colorValue) {
        // 目标文件地址
        String destFileName = templateId + "-" + fileName;
        String desPicPath = generateFilePathBg(destFileName, RequestHeaderContextHolder.getUserId());
        try {
            imageEngine.resizeImage(new File(srcPath), new File(desPicPath), bgHeight, bgWidth, colorValue);
            return destFileName;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new BusinessException(e);
        }
    }

    /**
     * 删除文件-背景图
     *
     * @param path
     */
    public void delete(String path, Integer isShared, String userId) {
        if (isShared.equals(PictureLibrarySharedEnum.NOT_SHARED.getType())) {
            path = generateFilePathUserBg(path, userId);
        } else {
            path = generateFilePathShareBg(path);
        }
        try {
            Files.delete(Paths.get(path));
        } catch (IOException e) {
            log.error("删除文件-背景图失败", e);
            throw new BusinessException(e);
        }
    }

    public void deleteFilePathLogo(String fileName) {
        String path = generateFilePathLogo(fileName);
        try {
            Files.delete(Paths.get(path));
        } catch (IOException e) {
            log.error("删除文件-模板LOGO失败", e);
            throw new BusinessException(e);
        }
    }

    public void deleteFilePathBg(String fileName) {
        String path = generateFilePathBg(fileName, RequestHeaderContextHolder.getUserId());
        try {
            Files.delete(Paths.get(path));
        } catch (IOException e) {
            log.error("删除文件-背景图失败", e);
            throw new BusinessException(e);
        }
    }

    /**
     * 保存文件--LOGO
     *
     * @param file
     */
    public String uploadLogo(MultipartFile file) {
        String fileName = checkFile(file);
        try {
            String path = generateFilePathLogo(fileName);
            write(path, file.getInputStream());
            return fileName;
        } catch (Exception e) {
            log.error("上传文件出现异常", e);
            throw new BusinessException("上传文件出现异常");
        }
    }

    /**
     * 保存文件--系统设置
     *
     * @param file
     */
    public String uploadPlatformLogo(MultipartFile file) {
        String fileName = checkFile(file);
        try {
            String path = generateFilePathPlatform(fileName);
            write(path, file.getInputStream());
            return fileName;
        } catch (Exception e) {
            log.error("上传文件出现异常", e);
            throw new BusinessException("上传文件出现异常");
        }
    }

    /**
     * 上传pdf文件--系统设置
     *
     * @param file
     */
    public String uploadDocument(MultipartFile file, String lang) {
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename)) {
            throw new BusinessException(ResultCode.UPLOAD_FILE_TYPE_ERROR);
        }
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
        String properTypes = FileFormatEnum.PDF.getMsg();
        if (!properTypes.toLowerCase().contains(fileType.toLowerCase())) {
            throw new BusinessException(ResultCode.UPLOAD_FILE_TYPE_ERROR);
        }
        try {
            String path = generateFilePathDocument(originalFilename, lang);
            write(path, file.getInputStream());
            return originalFilename;
        } catch (Exception e) {
            log.error("上传文件出现异常", e);
            throw new BusinessException(ResultCode.UPLOAD_FILE_ERROR);
        }
    }

    public void deleteDocument(String filename, String lang) {
        String path = generateFilePathDocument(filename, lang);
        try {
            Files.delete(Paths.get(path));
        } catch (IOException e) {
            log.error("删除文件失败", e);
            throw new BusinessException(ResultCode.FAIL);
        }
    }

    public String renameUploadFileName(String fileName) {
        String fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
        return RandomStringUtils.randomNumeric(10) + "-" + DateTime.now().getMillis()
                + "." + fileType.toLowerCase();
    }

    private String checkFile(MultipartFile file) {
        if (file == null) {
            throw new BusinessException("文件为空");
        }
        log.info("参数传递全部完成");
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename)) {
            throw new BusinessException("上传文件类型错误");
        }
        String fileName = renameUploadFileName(originalFilename);
        String fileType = fileName.substring(fileName.lastIndexOf(".") + 1);
        String properTypes = FileFormatEnum.IMG.getMsg();
        if (!properTypes.toLowerCase().contains(fileType.toLowerCase())) {
            throw new BusinessException("上传文件类型错误");
        }
        return fileName;
    }

    /**
     * 写入文件
     *
     * @param target
     * @param src
     * @throws IOException
     */
    public void write(String target, InputStream src) throws IOException {
        try (OutputStream os = new FileOutputStream(target)) {
            byte[] buf = new byte[1024];
            int len;
            while (-1 != (len = src.read(buf))) {
                os.write(buf, 0, len);
            }
            os.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * 保存文件--升级文件
     *
     * @param file
     */
    public String uploadUpgradeFile(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String fileType = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
        if (!FileFormatEnum.BIN.getMsg().toLowerCase().equals(fileType)) {
            throw new BusinessException(ResultCode.UPLOAD_FILE_TYPE_ERROR);
        }
        try {
            byte[] bytes = file.getBytes();
            String fileMd5 = DigestUtils.md5Hex(bytes);
            String fileName = fileMd5 + "." + fileType.toLowerCase();
            String basePath = uploadConfig.getUpgradePath() + File.separator;
            File dir = new File(basePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String path = basePath + fileName;
            write(path, file.getInputStream());
            return fileName;
        } catch (Exception e) {
            log.error("上传文件出现异常", e);
            throw new BusinessException(ResultCode.UPLOAD_FILE_ERROR);
        }
    }

}
