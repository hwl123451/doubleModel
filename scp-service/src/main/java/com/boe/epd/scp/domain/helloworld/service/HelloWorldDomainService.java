package com.boe.epd.scp.domain.helloworld.service;

import com.boe.epd.scp.device.broker.ap.ApBroker;
import com.boe.epd.scp.device.broker.util.MacUtils;
import com.boe.epd.scp.image.engine.*;
import com.boe.epd.scp.image.engine.block.BlockType;
import com.boe.epd.scp.image.engine.block.BufferedImageBlock;
import com.boe.epd.scp.repository.bo.template.TemplateTypeBo;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import com.boe.epd.scp.repository.mapper.ConferenceMapper;
import com.boe.epd.scp.repository.mapper.ConferenceRoomMapper;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.scheduler.ConferenceCardScheduler;
import com.boe.epd.scp.scheduler.ConferenceRoomDoorplateScheduler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Service
@Slf4j
public class HelloWorldDomainService {
    @Resource
    private ApBroker apBroker;
    @Resource
    private ImageEngine imageEngine;
    @Resource
    private StandardImageGenerator standardImageGenerator;
    @Resource
    private ConferenceRoomDoorplateImageGenerator conferenceRoomDoorplateImageGenerator;
    @Resource
    private ConferenceCardScheduler conferenceCardScheduler;
    @Resource
    private ConferenceRoomDoorplateScheduler conferenceRoomDoorplateScheduler;
    @Resource
    private DoorplateMapper doorplateMapper;
    @Resource
    private ConferenceRoomMapper conferenceRoomMapper;
    @Resource
    private ConferenceMapper conferenceMapper;
    @Value("${application.bin-path}")
    private String binPath;

    public void refreshCardsPicture(List<String> cardMacList, String side, String serId) {
//        apBroker.refreshCardPicture(cardMacList, side, serId);
    }

    public void addApReportListener(String apMac) {
        apBroker.addSharedReportListener(apMac, true);
    }

    public void generateCardBinFile(int screenSize, String blocks, String userId, String cardMac, String cardStringBlocks, String bgImgName) {
        standardImageGenerator.generateFromTemplate(screenSize, blocks, userId, cardStringBlocks, bgImgName,
                binPath + File.separator + MacUtils.format(cardMac, true, "") + ".bin", EpdCategory.BLUETOOTH, null);
    }

    public void generateBinFile(File imgFile, int size, int category) throws ImageEngineException {
        BufferedImageBlock block = BufferedImageBlock.bufferedImageBlockBuilder()
                .type(BlockType.BACKGROUND).path(imgFile.getAbsolutePath()).build();
        imageEngine.generateImageBinFile(block, null, size,
                new File(binPath + File.separator + imgFile.getName().replace("jpg", "bin")),
                category == 1 ? EpdCategory.BLUETOOTH : EpdCategory.WIFI, null);
    }

    public void generateConferenceRoomDoorplateBinFile(int screenSize, String blocks, String userId,
                                                       Integer doorplateId, Integer conferenceRoomId, String bgImgName) {
        DoorplateEntity doorplateEntity = doorplateMapper.selectById(doorplateId);
        ConferenceRoomEntity conferenceRoomEntity = conferenceRoomMapper.selectById(conferenceRoomId);
        List<ConferenceEntity> conferenceEntities = conferenceMapper.selectFutureByConferenceRoomAndTime(conferenceRoomId,
                DateTime.now().toDate(),
                DateTime.now().withTimeAtStartOfDay().plusHours(24).toDate());
        ConferenceEntity conferenceEntity = CollectionUtils.isEmpty(conferenceEntities) ? null : conferenceEntities.get(0);
        String mac = MacUtils.format(doorplateEntity.getMac(), true, "");
        String binPath = this.binPath + File.separator + mac + ".bin";
        TemplateTypeBo templateTypeBo = TemplateTypeBo.builder()
                .compressVer(1)
                .colorValue("[{\"name\":\"白色;White\",\"value\":-1},{\"name\":\"黑色;Black\",\"value\":-16777216},{\"name\":\"红色;Red\",\"value\":-65536}]")
                .build();
        conferenceRoomDoorplateImageGenerator.generate(screenSize, blocks, userId,
                doorplateEntity, conferenceRoomEntity, conferenceEntities, conferenceEntity, bgImgName, binPath,templateTypeBo);
    }

    public void bookConference(Integer conferenceId, Integer conferenceRoomId,
                               Long conferenceStartTimestamp, Long conferenceEndTimestamp,
                               Long refreshingIntervalMillisBeforeConference,
                               Long refreshingIntervalMillisBeforeConferenceEnd) {
        try {
            conferenceCardScheduler.refreshCardsPicture(conferenceId, conferenceStartTimestamp, refreshingIntervalMillisBeforeConference);
            conferenceRoomDoorplateScheduler.refreshDoorplatePicture(conferenceId, conferenceRoomId,
                    conferenceStartTimestamp, conferenceEndTimestamp,
                    refreshingIntervalMillisBeforeConference, refreshingIntervalMillisBeforeConferenceEnd);
        } catch (Exception ex) {
            log.error("Book conference error", ex);
        }
    }
}
