package com.boe.epd.scp.application.service;

import com.boe.epd.scp.repository.mapper.CardMapper;
import com.boe.epd.scp.repository.mapper.DoorplateMapper;
import com.boe.epd.scp.repository.mapper.MeetingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author caoxuhao
 * @since 1.0
 */
@Service
@Slf4j
public class DeviceCtrlApplication {

    @Autowired
    private CardMapper cardMapper;

    @Autowired
    private MeetingMapper meetingMapper;

    @Autowired
    private DoorplateMapper doorplateMapper;

    @Transactional(rollbackFor = Exception.class)
    public void deleteCards(List<String> ids) {
        cardMapper.deletebyIds(ids);
        meetingMapper.deleteMeetingCardsByCardIds(ids);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteWifiDevices(List<Integer> ids) {
        doorplateMapper.deleteByIds(ids);
    }
}
