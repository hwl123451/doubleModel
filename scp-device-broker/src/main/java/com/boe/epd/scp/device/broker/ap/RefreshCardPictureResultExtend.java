package com.boe.epd.scp.device.broker.ap;

import lombok.*;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
@Builder
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
public class RefreshCardPictureResultExtend {
    private Result result;
    private String cardMac;

    public enum Result {
        /**
         * NG: refreshing card picture failed, OK: refreshing card picture successful
         */
        NG("PictureUpdateNG"), OK("PictureUpdateOK"),TIME_OUT("PictureUpdateTimeOut"),DOWNLOAD_ERROR("PictureDownLoadError");
        private final String result;

        Result(String result) {
            this.result = result;
        }

        public static Result getInstance(String result) {
            for (Result r : Result.values()) {
                if (r.result.equalsIgnoreCase(result)) {
                    return r;
                }
            }
            return null;
        }
    }
}
