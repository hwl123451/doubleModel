package com.boe.epd.scp.infrastructure.config.redis;

/**
 * @author: caoxuhao
 * @Date: 2022/2/7 15:33
 */
public class RedisPrefix {

    /**
     * 图形验证码
     */
    public static final String REDIS_USER_IMAGE_CODE = "IMAGE_CODE_LOCK:";

    /**
     * 登录锁
     */
    public static final String REDIS_LOGIN_KEY = "LOGIN_LOCK:";

    /**
     * 用户登录信息缓存（去掉单点登录限制）
     */
//    public static final String REDIS_USER_ID = "user-id:";

    /**
     * 用户token缓存
     */
    public static final String REDIS_USER_TOKEN = "user-token:";

    /**
     * 用户token过期时间 2h
     */
    public static final long TOKEN_TIME_TO_LIVE = 7200;
    /**
     * 用户图形验证码过期时间 单位s 24小时（一天）
     */
    public static final long IMAGE_CODE_TIME_TO_LIVE = 24 * 60 * 60;

    /**
     * 本次扫描到的门牌目录中所有文件路径的缓存，按时间先后顺序排列
     */
    public static final String REDIS_DOORPLATES_FLUSH = "doorplates-flush:";

    /**
     * 本次扫描到的门牌目录中所有文件路径的缓存，按时间先后顺序排列
     */
    public static final String REDIS_DOORPLATES_UPGRADE = "doorplates-upgrade:";

    /**
     * 用户名密码输错次数
     */
    public static final String USER_PWD_IP_ERROR_COUNT = "user-pwd-error-count-ip:";

    /**
     * template_type缓存
     */
    public static final String TEMPLATE_TYPE_LIST_CACHE = "template-type-list:";

}
