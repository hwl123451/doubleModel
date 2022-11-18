package com.boe.epd.scp.image.engine.block.dynamic;

import com.boe.epd.scp.image.engine.block.TableBlock;
import com.boe.epd.scp.repository.entity.ConferenceEntity;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatterBuilder;
import java.util.List;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ConferenceTableDynamicTextHandler implements DynamicTextHandler<List<ConferenceEntity>, TableBlock.TableColumnBlock> {
    private static final String CONFERENCE_TIME_FORMAT = "HH:mm";

    @Override
    public void handle(DynamicSource source, List<ConferenceEntity> sourceObj, TableBlock.TableColumnBlock targetObj) {
        if (!(source instanceof ConferenceDynamicSource)) {
            return;
        }
        if (sourceObj == null || targetObj == null) {
            return;
        }
        ConferenceDynamicSource conferenceDynamicSource = (ConferenceDynamicSource) source;
        String textPrefix = StringUtils.trimToEmpty(targetObj.getBody().getTextPrefix());
        switch (conferenceDynamicSource) {
            case CONFERENCE_TIME:
                for (int i = 0; i < sourceObj.size(); i++) {
                    targetObj.getBody().addCellText(i, textPrefix + sourceObj.get(i).getStartTime()
                            .format(new DateTimeFormatterBuilder().appendPattern(CONFERENCE_TIME_FORMAT).toFormatter())
                            + "-" + sourceObj.get(i).getEndTime()
                            .format(new DateTimeFormatterBuilder().appendPattern(CONFERENCE_TIME_FORMAT).toFormatter()));
                }
                break;
            case CONFERENCE_SUBJECT:
                for (int i = 0; i < sourceObj.size(); i++) {
                    targetObj.getBody().addCellText(i, textPrefix + sourceObj.get(i).getName());
                }
                break;
            case CONFERENCE_BOOKING_USER:
                for (int i = 0; i < sourceObj.size(); i++) {
                    targetObj.getBody().addCellText(i, textPrefix + sourceObj.get(i).getBookerName());
                }
                break;
            case CONFERENCE_BOOKING_PHONE:
                for (int i = 0; i < sourceObj.size(); i++) {
                    targetObj.getBody().addCellText(i, textPrefix + sourceObj.get(i).getPhone());
                }
                break;
            default:
        }
    }
}
