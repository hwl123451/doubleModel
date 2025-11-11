package com.boe.epd.scp.device.broker.tcp.redis;

/**
 * @author 10064858
 * @date 2024/11/22 17:08
 */
public class RedisKey {
    /**
     * 图形验证码
     */
    public static final String REDIS_USER_IMAGE_CODE = "IMAGE_CODE_LOCK:";
    /**
     * 用户图形验证码过期时间 单位s 24小时（一天）
     */
    public static final long IMAGE_CODE_TIME_TO_LIVE = 24 * 60 * 60;
    /**
     * 用户id的token前缀
     */
    public static final String TOKEN_USER_ID_KEY = "TOKEN-USERID:";

    /**
     * 用户名密码输错次数
     */
    public static final String USER_PWD_IP_ERROR_COUNT = "user-pwd-error-count-ip:";
    public static final String USER_ID_CAPTCHA = "USER_ID_CAPTCHA:";
    public static final String REGISTER_ID_CAPTCHA_APP = "REGISTER_ID_CAPTCHA_APP:";
    public static final String DEVICE_DETECTION_STATE = "DEVICE_DETECTION_STATE:";
    public static final String IMAGE_DISTRIBUTION = "IMAGE_DISTRIBUTION:";
    //任务下发刷图，命令回复确认用的
    public static final String CMD_RECEIVE = "CMD_RECEIVE:";
    //OTA任务下发，命令回复确认用的
    public static final String OTA_CMD_RECEIVE = "OTA_CMD_RECEIVE:";

    public static final String OTA_DEVICE_COUNT = "OTA_DEVICE_COUNT:";

    public static final String IMAGE_DEVICE_COUNT = "IMAGE_DEVICE_COUNT:";
    public static final String IMAGE_CAROUSEL = "IMAGE_CAROUSEL:";
    public static final String OTA_DISTRIBUTION = "OTA_DISTRIBUTION:";

    public static final String TASK_TIME_OUT="TASK_TIME_OUT";

    //刷图下发任务重发使用
    public static final String TASK_SEND_MESSAGE="TASK_SEND_MESSAGE:";

    //ota下发重发使用
    public static final String OTA_TASK_SEND_MESSAGE="OTA_TASK_SEND_MESSAGE:";
}
