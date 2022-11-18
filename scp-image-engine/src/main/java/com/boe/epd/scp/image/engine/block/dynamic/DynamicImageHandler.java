package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.Block;
import com.boe.epd.scp.image.engine.block.DynamicImageBlock;
import com.boe.epd.scp.image.engine.block.DynamicImageBlockSubType;
import com.boe.epd.scp.image.engine.block.QrCodeImageBlock;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.ConferenceRoomEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;

import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public interface DynamicImageHandler<S, T> {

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
            if (srcObj instanceof ConferenceRoomEntity
                    && block instanceof QrCodeImageBlock
                    && ((QrCodeImageBlock) block).getSubType() == DynamicImageBlockSubType.CONFERENCE_ROOM_QRCODE) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof DoorplateEntity
                    && source instanceof DoorplateDynamicSource
                    && block instanceof DynamicImageBlock
                    && ((DynamicImageBlock) block).getSubType() == DynamicImageBlockSubType.DOORPLATE_BATTERY) {
                chooseObj = srcObj;
                break;
            } else if (srcObj instanceof CardEntity
                    && source instanceof DoorplateDynamicSource
                    && block instanceof DynamicImageBlock
                    && ((DynamicImageBlock) block).getSubType() == DynamicImageBlockSubType.DOORPLATE_BATTERY) {
                chooseObj = srcObj;
                break;
            }
        }
        return chooseObj;
    }

    /**
     * Get the dynamic image handler based on the dynamic source
     *
     * @param block  data block
     * @param source dynamic source
     * @return dynamic text handler
     */
    @SuppressWarnings("rawtypes")
    static DynamicImageHandler getInstance(Block block, DynamicSource source) {
        if (block instanceof QrCodeImageBlock) {
            return new QrCodeDynamicImageHandler();
        } else if (source instanceof DoorplateDynamicSource
                && block instanceof DynamicImageBlock) {
            return new DoorplateDynamicImageHandler();
        }
        return null;
    }

    /**
     * handle dynamic image
     *
     * @param source    dynamic source
     * @param sourceObj data source object
     * @param targetObj dynamic block
     */
    void handle(DynamicSource source, S sourceObj, T targetObj);
}
