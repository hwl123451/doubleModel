package com.boe.epd.scp.repository.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.EnumMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Getter
public enum StatusMapping {

    START(CardRefreshStatusEnum.START,      WifiDeviceFlushStatusEnum.WAIT),
    REFRESHING(CardRefreshStatusEnum.REFRESHING, WifiDeviceFlushStatusEnum.FLUSHING),
    RETRY(CardRefreshStatusEnum.RETRY,      WifiDeviceFlushStatusEnum.FLUSHING),
    CMD_RECEIVE(CardRefreshStatusEnum.CMD_RECEIVE, WifiDeviceFlushStatusEnum.CMD_RECEIVE),
    DEVICE_OUTLINE(CardRefreshStatusEnum.DEVICE_OUTLINE, WifiDeviceFlushStatusEnum.DEVICE_OUTLINE),
    CMD_NOT_RECEIVE(CardRefreshStatusEnum.CMD_NOT_RECEIVE, WifiDeviceFlushStatusEnum.CMD_NOT_RECEIVE),
    PICTURE_DOWNLOAD(CardRefreshStatusEnum.PICTURE_DOWNLOAD_FAILED,WifiDeviceFlushStatusEnum.PICTURE_DOWNLOAD_FAILED),
    PICTURE_URL_ERROR(CardRefreshStatusEnum.PICTURE_URL_ERROR,WifiDeviceFlushStatusEnum.PICTURE_URL_ERROR),
    DEVICE_BATTERY_LEVEL(CardRefreshStatusEnum.DEVICE_BATTERY_LEVEL,WifiDeviceFlushStatusEnum.DEVICE_BATTERY_LEVEL),
    SCREEN_INIT_FAILED(CardRefreshStatusEnum.SCREEN_INIT_FAILED,WifiDeviceFlushStatusEnum.SCREEN_INIT_FAILED),

    // 前缀匹配
    OK(CardRefreshStatusEnum.OK,            WifiDeviceFlushStatusEnum.SUCCESS),
    NG(CardRefreshStatusEnum.NG,            WifiDeviceFlushStatusEnum.FAIL);

    private final CardRefreshStatusEnum src;
    private final WifiDeviceFlushStatusEnum target;

    /* -------------- 静态索引，O(1)命中 -------------- */
    private static final EnumMap<CardRefreshStatusEnum, StatusMapping> EXACT_MAP =
            Stream.of(values())
                    .collect(Collectors.toMap(
                            StatusMapping::getSrc,
                            Function.identity(),
                            (a, b) -> a,
                            () -> new EnumMap<>(CardRefreshStatusEnum.class)));

    /** 前缀匹配（只针对 OK/NG） */
    private static StatusMapping prefixMatch(String raw) {
        if (raw.startsWith(CardRefreshStatusEnum.OK.getStatus())) return OK;
        if (raw.startsWith(CardRefreshStatusEnum.NG.getStatus())) return NG;
        return null;
    }

    /** 对外唯一入口 */
    public static String convert(String raw) {
        if (raw == null) return "";
        // 1. 精确匹配
        StatusMapping m = EXACT_MAP.keySet()
                .stream()
                .filter(e -> raw.equals(e.getStatus()))
                .map(EXACT_MAP::get)
                .findFirst()
                .orElse(null);
        if (m != null) return m.getTarget().getType().toString();

        // 2. 前缀匹配（OK/NG 带后缀）
        m = prefixMatch(raw);
        if (m == null) return raw;          // 未命中映射，原样返回
        if (m == OK) {
            String suffix = raw.substring(raw.indexOf('-')); // 保留 "-xxx"
            return m.getTarget().getType() + suffix;
        }
        return String.valueOf(m.getTarget().getType());
    }
}
