package com.boe.epd.scp.image.engine;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class ImageEngineException extends Exception {

    public ImageEngineException(String msg) {
        super(msg);
    }

    public ImageEngineException(Throwable cause) {
        super(cause);
    }

    public ImageEngineException(String message, Throwable cause) {
        super(message, cause);
    }

    public ImageEngineException(Exception e) {
        super("An exception occurred in image engine : "
                + e.getMessage());
    }
}
