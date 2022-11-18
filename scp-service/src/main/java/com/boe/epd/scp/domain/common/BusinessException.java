package com.boe.epd.scp.domain.common;

import com.boe.epd.scp.interfaces.rest.common.ResultCode;
import com.boe.epd.scp.interfaces.rest.common.ResultCodeInterface;

/**
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2021/09/18
 */
public class BusinessException extends RuntimeException {

    private ResultCodeInterface code;

    public BusinessException(String msg) {
        super(msg);
    }

    public BusinessException(ResultCodeInterface code) {
        super(code.getMessage());
        this.code = code;
    }

    public BusinessException(Throwable cause) {
        super(cause);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessException(Exception e) {
        super("An exception occurred in business domain : "
                + e.getMessage());
    }

    public ResultCodeInterface getCode() {
        return code;
    }
}
