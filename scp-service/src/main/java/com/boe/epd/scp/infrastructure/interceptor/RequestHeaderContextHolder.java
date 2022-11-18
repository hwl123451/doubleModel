package com.boe.epd.scp.infrastructure.interceptor;


import com.boe.epd.scp.repository.RequestHeader;

public class RequestHeaderContextHolder {

    private static final ThreadLocal<RequestHeader> REQUEST_HEADER_THREAD_LOCAL = new ThreadLocal<RequestHeader>();

    public static RequestHeader get() {
        return REQUEST_HEADER_THREAD_LOCAL.get();
    }

    public static void set(RequestHeader header) {
        REQUEST_HEADER_THREAD_LOCAL.set(header);
    }

    public static void remove() {
        REQUEST_HEADER_THREAD_LOCAL.remove();
    }

    public static String getUserId() {
        return get().getUserId();
    }

    public static Integer getRoleId() {
        return get().getRoleId();
    }

    public static String getRoleName() {
        return get().getRoleName();
    }

    public static String getUserName() {
        return get().getUserName();
    }

}
