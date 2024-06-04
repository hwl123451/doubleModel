package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.criteria.DrawImageCriteria;
import com.boe.epd.scp.application.criteria.OptimizeImageCriteria;
import com.boe.epd.scp.application.service.ImageProcessApplication;
import com.boe.epd.scp.application.service.PictureLibraryApplication;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @author 10064858
 * @date 2024/2/21 9:23
 */
@Api(tags = "图片处理模块")
@RestController
@RequestMapping("/image/process")
public class ImageProcessController {
    @Autowired
    ImageProcessApplication imageProcessApplication;

    @ApiOperation("图片绘制")
    @PostMapping("/draw")
    public void draw(@RequestBody DrawImageCriteria criteria, HttpServletResponse response) throws IOException {
        imageProcessApplication.drawImage(criteria, response);
    }

    @ApiOperation("图片优化处理")
    @PostMapping("/optimize")
    public void optimizeImage(@RequestBody OptimizeImageCriteria criteria, HttpServletResponse response) {
        imageProcessApplication.optimizeImage(criteria, response);
    }
}
