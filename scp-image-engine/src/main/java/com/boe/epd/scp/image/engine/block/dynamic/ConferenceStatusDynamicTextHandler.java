package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.TableBlock;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import org.apache.commons.lang3.StringUtils;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ConferenceStatusDynamicTextHandler implements DynamicTextHandler<ConferenceEntity, TableBlock.TableColumnBlock> {

    @Override
    public void handle(DynamicSource source, ConferenceEntity sourceObj, TableBlock.TableColumnBlock targetObj) {
        if (!(source instanceof ConferenceStatusDynamicSource)) {
            return;
        }
        if (targetObj == null) {
            return;
        }
        ConferenceStatusDynamicSource conferenceStatusDynamicSource = (ConferenceStatusDynamicSource) source;
        String textPrefix = StringUtils.trimToEmpty(targetObj.getBody().getTextPrefix());
        ConferenceRoomState state = sourceObj == null || sourceObj.getId() == null || sourceObj.getRoomId() == null ?
                ConferenceRoomState.IDLE : ConferenceRoomState.OCCUPIED;
        switch (conferenceStatusDynamicSource) {
            case CONFERENCE_SUBJECT:
                String subject = state == ConferenceRoomState.OCCUPIED ? sourceObj.getName() : "";
                targetObj.getBody().addCellText(0, textPrefix + subject);
                break;
            case CONFERENCE_BOOKING_USER:
                String bookerName = state == ConferenceRoomState.OCCUPIED ? sourceObj.getBookerName() : "";
                targetObj.getBody().addCellText(0, textPrefix + bookerName);
                break;
            case CONFERENCE_BOOKING_PHONE:
                String phone = state == ConferenceRoomState.OCCUPIED ? sourceObj.getPhone() : "";
                targetObj.getBody().addCellText(0, textPrefix + phone);
                break;
            case CONFERENCE_STATUS:
                String status = state == ConferenceRoomState.OCCUPIED ?
                        state.getState() + " : " + sourceObj.getName() : state.getState();
                targetObj.getBody().addCellText(0, textPrefix + status);
                break;
            default:
        }
    }
}
