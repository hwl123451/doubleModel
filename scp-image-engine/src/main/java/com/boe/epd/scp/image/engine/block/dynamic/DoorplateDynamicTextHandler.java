package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.DynamicTextBlock;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class DoorplateDynamicTextHandler<S> implements DynamicTextHandler<S, DynamicTextBlock> {

    @Override
    public void handle(DynamicSource source, S sourceObj, DynamicTextBlock targetObj) {
        if (!(source instanceof DoorplateDynamicSource)) {
            return;
        }
        if (sourceObj == null || targetObj == null) {
            return;
        }
        DoorplateDynamicSource doorplateDynamicSource = (DoorplateDynamicSource) source;
        switch (doorplateDynamicSource) {
            case DOORPLATE_BATTERY:
                if (sourceObj instanceof DoorplateEntity) {
                    targetObj.setText(((DoorplateEntity) sourceObj).getBattery() + "");
                } else if (sourceObj instanceof CardEntity) {
                    targetObj.setText(((CardEntity) sourceObj).getBattery());
                }
            default:
        }
    }
}
