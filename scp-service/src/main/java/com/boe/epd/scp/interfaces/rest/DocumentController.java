package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.DocumentCriteria;
import com.boe.epd.scp.application.service.DocumentApplication;
import com.boe.epd.scp.domain.common.BusinessException;
import com.boe.epd.scp.infrastructure.authorization.PrivilegeCheck;
import com.boe.epd.scp.infrastructure.config.file.UploadConfig;
import com.boe.epd.scp.interfaces.rest.common.PageResponseDto;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.dto.DocumentDto;
import com.boe.epd.scp.repository.enums.SysRoleEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.io.*;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/16 17:28
 */
@Api(tags = "文档管理")
@Slf4j
@RestController
@RequestMapping("/document")
public class DocumentController {
    @Autowired
    private DocumentApplication documentApplication;

    @Autowired
    private UploadConfig uploadConfig;

    @ApiOperation("文档上传")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @PostMapping("/upload")
    public ResultBody<Void> upload(@RequestParam(value = "file", required = false) MultipartFile file, @RequestParam String title, @RequestParam String lang) {
         documentApplication.upload(file,title,lang);
         return ResultBody.ok();
    }

    @ApiOperation("文档列表")
    @GetMapping("/page")
    public ResultBody<PageResponseDto<DocumentDto>> page(DocumentCriteria criteria) {
        PageResponseDto<DocumentDto> page = documentApplication.page(criteria);
        return ResultBody.ok().data(page);
    }

    @ApiOperation("文档删除")
    @PrivilegeCheck({SysRoleEnum.ROOT})
    @DeleteMapping("/delete")
    public ResultBody<Void> delete(@RequestParam Integer id) {
        documentApplication.delete(id);
        return ResultBody.ok();
    }

    @ApiOperation("文档下载")
    @GetMapping(value = "/download")
    public void download(@RequestParam Integer id, HttpServletResponse response) {
        String fileName = documentApplication.getDownloadFileName(id);
        if (fileName != null) {
            try {
                String path = uploadConfig.getDocumentPath() + File.separator + fileName;
                File file = new File(path);
                if (!file.exists()) {
                    response.sendError(404, "File not found!");
                    return;
                }
                BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
                byte[] buf = new byte[1024];
                int len;
                response.reset();
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=" + file.getName());
                OutputStream out = response.getOutputStream();
                while ((len = bufferedInputStream.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }
                bufferedInputStream.close();
                out.close();
            } catch (Exception e) {
                log.error("Document download error : ", e);
            }
        }
    }
}
