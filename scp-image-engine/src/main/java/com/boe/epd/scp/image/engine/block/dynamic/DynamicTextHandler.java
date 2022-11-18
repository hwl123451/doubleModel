package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.Block;
import com.boe.epd.scp.image.engine.block.DynamicTextBlock;
import com.boe.epd.scp.image.engine.block.TableBlock;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface DynamicTextHandler<S, T> {

    /**
     * Get the data source based on the source field in the blocks
     *
     * @param block   data block
     * @param source  source field in the blocks
     * @param srcObjs alternative data source list
     * @return data source
     */
    static Object chooseSourceObject(Block block, DynamicSource source, List<Object> srcObjs) {
        Object chooseObj = null;
        for (Object srcObj : srcObjs) {
            if (srcObj instanceof ConferenceEntity
                    && source == ConferenceRoomDynamicSource.CONFERENCE_ROOM_STATUS) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof ConferenceRoomEntity
                    && source instanceof ConferenceRoomDynamicSource
                    && source != ConferenceRoomDynamicSource.CONFERENCE_ROOM_STATUS) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof ConferenceEntity
                    && source instanceof ConferenceDynamicSource
                    && block instanceof DynamicTextBlock) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof List
                    && source instanceof ConferenceDynamicSource
                    && block instanceof TableBlock.TableColumnBlock) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof ConferenceEntity
                    && source instanceof ConferenceStatusDynamicSource) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof DoorplateEntity
                    && source instanceof DoorplateDynamicSource) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof CardEntity
                    && source instanceof DoorplateDynamicSource) {
                chooseObj = srcObj;
                break;
            }
        }
        return chooseObj;
    }

    /**
     * Get the dynamic text handler based on the dynamic source
     *
     * @param block  data block
     * @param source dynamic source
     * @return dynamic text handler
     */
    @SuppressWarnings("rawtypes")
    static DynamicTextHandler getInstance(Block block, DynamicSource source) {
        if (source instanceof ConferenceRoomDynamicSource) {
            return new ConferenceRoomDynamicTextHandler();
        } else if (source instanceof ConferenceDynamicSource
                && block instanceof DynamicTextBlock) {
            return new ConferenceDynamicTextHandler();
        } else if (source instanceof ConferenceDynamicSource
                && block instanceof TableBlock.TableColumnBlock) {
            return new ConferenceTableDynamicTextHandler();
        } else if (source instanceof ConferenceStatusDynamicSource) {
            return new ConferenceStatusDynamicTextHandler();
        } else if (source instanceof DoorplateDynamicSource) {
            return new DoorplateDynamicTextHandler();
        }
        return null;
    }

    /**
     * handle dynamic text
     *
     * @param source    dynamic source
     * @param sourceObj data source object
     * @param targetObj dynamic block
     */
    void handle(DynamicSource source, S sourceObj, T targetObj);
}
