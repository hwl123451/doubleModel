package com.boe.epd.scp.scheduler;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ScheduleException extends Exception {
    
    public ScheduleException(String msg) {
        super(msg);
    }

    public ScheduleException(Throwable cause) {
        super(cause);
    }

    public ScheduleException(String message, Throwable cause) {
        super(message, cause);
    }

    public ScheduleException(Exception e) {
        super("An exception occurred in scheduler : "
                + e.getMessage());
    }
}
