package com.boe.epd.scp.application.service;

import com.alibaba.fastjson.JSONArray;
import com.boe.epd.scp.domain.helloworld.service.HelloWorldDomainService;
import com.boe.epd.scp.interfaces.rest.dto.ImageDto;
import com.boe.epd.scp.interfaces.rest.dto.RefreshCardsPictureDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Service
@Slf4j
public class HelloWorldApplication {
    @Resource
    private HelloWorldDomainService helloWorldDomainService;

    public void refreshCardsPicture(RefreshCardsPictureDto refreshCardsPictureDto) {
        helloWorldDomainService.refreshCardsPicture(refreshCardsPictureDto.getCards(), refreshCardsPictureDto.getSide(), refreshCardsPictureDto.getSerId());
    }

    public void addApReportListener(String apMac) {
        helloWorldDomainService.addApReportListener(apMac);
    }

    public void generateCardBinFile(String mac, ImageDto dto) {
        List<String> cardStringBlocks = dto.getStringBlocks();
        JSONArray cardStringBlocksJson = (JSONArray) JSONArray.toJSON(cardStringBlocks);
        List<Map<String, Object>> blocks = dto.getBlocks();
        JSONArray blocksJson = (JSONArray) JSONArray.toJSON(blocks);
        helloWorldDomainService.generateCardBinFile(dto.getScreenSize(), blocksJson.toJSONString(),
                dto.getUserId(), mac, cardStringBlocksJson.toJSONString(), dto.getBackgoundImageName());
    }

    public void generateConferenceRoomDoorplateBinFile(ImageDto dto) {
        List<Map<String, Object>> blocks = dto.getBlocks();
        JSONArray blocksJson = (JSONArray) JSONArray.toJSON(blocks);
        helloWorldDomainService.generateConferenceRoomDoorplateBinFile(dto.getScreenSize(), blocksJson.toJSONString(),
                dto.getUserId(), dto.getDeviceId(), dto.getConferenceRoomId(), dto.getBackgoundImageName());
    }

    public void bookConference(Integer conferenceId, Integer conferenceRoomId,
                               Long conferenceStartTimestamp, Long conferenceEndTimestamp,
                               Long refreshingIntervalMillisBeforeConference,
                               Long refreshingIntervalMillisBeforeConferenceEnd) {
        helloWorldDomainService.bookConference(conferenceId, conferenceRoomId,
                conferenceStartTimestamp, conferenceEndTimestamp,
                refreshingIntervalMillisBeforeConference, refreshingIntervalMillisBeforeConferenceEnd);
    }

    public void generateBinFile(File imgFile, int size, int category) {
        try {
            helloWorldDomainService.generateBinFile(imgFile, size, category);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
