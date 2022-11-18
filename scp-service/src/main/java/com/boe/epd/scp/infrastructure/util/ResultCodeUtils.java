package com.boe.epd.scp.infrastructure.util;

import com.boe.epd.scp.interfaces.rest.common.ResultCodeClz;
import com.boe.epd.scp.interfaces.rest.common.ResultCodeInterface;

/**
 * @author: caoxuhao
 * @Date: 2022/3/9 15:39
 */
public class ResultCodeUtils {

    /**
     * 在message结尾添加信息
     * @param msg
     * @return
     */
    public static ResultCodeInterface appendMessage(ResultCodeInterface resultCode, String msg){
        return ResultCodeClz.builder().code(resultCode.getCode()).message(resultCode.getMessage() + msg).build();
    }
}
