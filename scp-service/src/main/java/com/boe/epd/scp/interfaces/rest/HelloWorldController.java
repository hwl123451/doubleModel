package com.boe.epd.scp.interfaces.rest;

import com.boe.epd.scp.application.service.HelloWorldApplication;
import com.boe.epd.scp.interfaces.rest.common.ResultBody;
import com.boe.epd.scp.interfaces.rest.dto.ImageDto;
import com.boe.epd.scp.interfaces.rest.dto.RefreshCardsPictureDto;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Api(tags = "Hello World")
@Slf4j
//@RestController
//@RequestMapping("/helloworld")
public class HelloWorldController {

    @Resource
    private HelloWorldApplication helloWorldApplication;
    @Value("${application.template-share-bg-path}")
    private String templateShareBgPath;

    //@GetMapping("/bin/{bin}")
    @ApiOperation("Get Bin File")
    public void getBin(@PathVariable String bin, HttpServletResponse response) {
        log.info("Get bin : " + bin);
        File binFile = new File("E:\\项目\\智能会议\\bin\\" + bin);
        try {
            FileInputStream fileInputStream = new FileInputStream(binFile);
            ServletOutputStream outputStream = response.getOutputStream();
            response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.addHeader(HttpHeaders.CONNECTION, "keep-alive");
            response.addHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + bin);
            response.addHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
            response.setStatus(200);
            int length = fileInputStream.available();
            byte[] content = new byte[length];
            response.setContentLength(length);
            fileInputStream.read(content);
            outputStream.write(content);
            outputStream.flush();
        } catch (Exception ex) {
            log.error("Get bin file error", ex);
        }
    }

    //@PostMapping("/card/picture/refresh")
    @ApiOperation("Refresh Cards Picture")
    public ResultBody refreshCardsPicture(@RequestBody RefreshCardsPictureDto refreshCardsPictureDto) {
        helloWorldApplication.refreshCardsPicture(refreshCardsPictureDto);
        return ResultBody.ok();
    }

    //@PostMapping("/ap/{mac}/report/listener")
    @ApiOperation("Add Ap Report Listener")
    public ResultBody addApReportListener(@PathVariable String mac) {
        helloWorldApplication.addApReportListener(mac);
        return ResultBody.ok();
    }

    //@PostMapping("/card/{mac}/bin")
    @ApiOperation("Generate card image bin")
    public ResultBody generateCardBin(@PathVariable String mac,
                                      @RequestBody ImageDto dto) {
        helloWorldApplication.generateCardBinFile(mac, dto);
        return ResultBody.ok();
    }

    //@PostMapping("/conferenceroom/doorplate/bin")
    @ApiOperation("Generate card image bin")
    public ResultBody generateConferenceRoomDoorplateBinFile(@RequestBody ImageDto dto) {
        helloWorldApplication.generateConferenceRoomDoorplateBinFile(dto);
        return ResultBody.ok();
    }

    //@PostMapping("/conference/{id}/booking/{conferenceRoomId}")
    @ApiOperation("Book conference")
    public ResultBody bookConference(@PathVariable Integer id,
                                     @PathVariable Integer conferenceRoomId) {
        long conferenceStartTimestamp = System.currentTimeMillis() + id * 120000L;
        long conferenceEndTimestamp = conferenceStartTimestamp + 120000L;
        long refreshingIntervalMillisBeforeConferenceStart = 60000L;
        long refreshingIntervalMillisBeforeConferenceEnd = 60000L;
        helloWorldApplication.bookConference(id, conferenceRoomId,
                conferenceStartTimestamp, conferenceEndTimestamp,
                refreshingIntervalMillisBeforeConferenceStart, refreshingIntervalMillisBeforeConferenceEnd);
        return ResultBody.ok();
    }

    //@PostMapping("/bg/bin")
    @ApiOperation("Generate bg image bin file")
    public ResultBody generateBgBinFile(@RequestBody ImageDto imageDto) {
        File imgFile = new File(templateShareBgPath + File.separator + imageDto.getBackgoundImageName());
        helloWorldApplication.generateBinFile(imgFile, imageDto.getScreenSize(), imageDto.getCategory());
        return ResultBody.ok();
    }
}
