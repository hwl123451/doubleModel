package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.DynamicTextBlock;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ConferenceRoomDynamicTextHandler<S> implements DynamicTextHandler<S, DynamicTextBlock> {

    @Override
    public void handle(DynamicSource source, S sourceObj, DynamicTextBlock targetObj) {
        if (!(source instanceof ConferenceRoomDynamicSource)) {
            return;
        }
        if (targetObj == null) {
            return;
        }
        ConferenceRoomDynamicSource conferenceRoomDynamicSource = (ConferenceRoomDynamicSource) source;
        switch (conferenceRoomDynamicSource) {
            case CONFERENCE_ROOM_NAME:
                if (sourceObj instanceof ConferenceRoomEntity) {
                    targetObj.setText(((ConferenceRoomEntity) sourceObj).getRoomName());
                }
                break;
            case CONFERENCE_ROOM_STATUS:
                ConferenceRoomState state = ConferenceRoomState.IDLE;
                if (sourceObj instanceof ConferenceEntity) {
                    ConferenceEntity conferenceEntity = (ConferenceEntity) sourceObj;
                    state = conferenceEntity.getId() != null && conferenceEntity.getRoomId() != null ?
                            ConferenceRoomState.OCCUPIED : state;
                }
                targetObj.setText(state.getState());
            default:
        }
    }
}
