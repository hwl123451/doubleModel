package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.DynamicTextBlock;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatterBuilder;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ConferenceDynamicTextHandler implements DynamicTextHandler<ConferenceEntity, DynamicTextBlock> {

    private static final String CONFERENCE_TIME_FORMAT = "HH:mm";

    @Override
    public void handle(DynamicSource source, ConferenceEntity sourceObj, DynamicTextBlock targetObj) {
        if (!(source instanceof ConferenceDynamicSource)) {
            return;
        }
        if (targetObj == null) {
            return;
        }
        ConferenceDynamicSource conferenceDynamicSource = (ConferenceDynamicSource) source;
        switch (conferenceDynamicSource) {
            case CONFERENCE_SUBJECT:
                targetObj.setText(sourceObj == null ? "" : StringUtils.trimToEmpty(sourceObj.getName()));
                break;
            case CONFERENCE_TIME:
                StringBuilder timeBuilder = new StringBuilder();
                if (sourceObj != null) {
                    String startTime = sourceObj.getStartTime() == null ? "" : sourceObj.getStartTime()
                            .format(new DateTimeFormatterBuilder().appendPattern(CONFERENCE_TIME_FORMAT).toFormatter());
                    String endTime = sourceObj.getEndTime() == null ? "" : sourceObj.getEndTime()
                            .format(new DateTimeFormatterBuilder().appendPattern(CONFERENCE_TIME_FORMAT).toFormatter());
                    if (StringUtils.isNotEmpty(startTime) || StringUtils.isNotEmpty(endTime)) {
                        timeBuilder.append(startTime).append("-").append(endTime);
                    }
                }
                targetObj.setText(StringUtils.trimToEmpty(timeBuilder.toString()));
                break;
            default:
        }
    }
}
