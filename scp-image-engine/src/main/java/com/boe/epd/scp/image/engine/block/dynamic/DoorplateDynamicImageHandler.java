package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.DynamicImageBlock;
import com.boe.epd.scp.repository.entity.CardEntity;
import com.boe.epd.scp.repository.entity.DoorplateEntity;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.io.File;
import java.text.MessageFormat;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class DoorplateDynamicImageHandler<S> implements DynamicImageHandler<S, DynamicImageBlock> {
    private static final Integer DEFAULT_BATTERY = 50;

    @Override
    public void handle(DynamicSource source, S sourceObj, DynamicImageBlock targetObj) {
        if (!(source instanceof DoorplateDynamicSource)) {
            return;
        }
        if (sourceObj == null || targetObj == null) {
            return;
        }
        DoorplateDynamicSource doorplateDynamicSource = (DoorplateDynamicSource) source;
        Integer battery = DEFAULT_BATTERY;
        switch (doorplateDynamicSource) {
            case DOORPLATE_BATTERY:
                if (sourceObj instanceof DoorplateEntity) {
                    battery = ((DoorplateEntity) sourceObj).getBattery();
                    battery = battery == null ? DEFAULT_BATTERY : battery;
                } else if (sourceObj instanceof CardEntity) {
                    String batteryStr = ((CardEntity) sourceObj).getBattery();
                    battery = StringUtils.isEmpty(batteryStr) || !NumberUtils.isDigits(batteryStr)
                            ? DEFAULT_BATTERY : Integer.parseInt(batteryStr);
                }
                String batteryIcon = "battery-{0}.png";
                String batteryIconPath = targetObj.getPath();
                if (battery >= 80) {
                    targetObj.setPath(batteryIconPath + File.separator +
                            MessageFormat.format(batteryIcon, 3));
                } else if (battery <= 30) {
                    targetObj.setPath(batteryIconPath + File.separator +
                            MessageFormat.format(batteryIcon, 1));
                } else {
                    targetObj.setPath(batteryIconPath + File.separator +
                            MessageFormat.format(batteryIcon, 2));
                }
            default:
        }
    }
}
