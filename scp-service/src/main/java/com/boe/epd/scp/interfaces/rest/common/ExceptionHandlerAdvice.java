package com.boe.epd.scp.interfaces.rest.common;

import com.boe.epd.scp.domain.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice(value = "com.boe")
@Slf4j
@ResponseBody
public class ExceptionHandlerAdvice {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultBody<?> validationErrorHandler(MethodArgumentNotValidException ex) {
        List<String> errorInformation = ex.getBindingResult().getAllErrors().stream().map(ObjectError::getDefaultMessage).collect(Collectors.toList());
        log.error(errorInformation.toString());
        return ResultBody.failed("校验失败，异常信息：" + errorInformation.toString());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResultBody<?> validationErrorHandler(ConstraintViolationException ex) {
        List<String> errorInformation = ex.getConstraintViolations().stream().map(ConstraintViolation::getMessage).collect(Collectors.toList());
        log.error(errorInformation.toString());
        return ResultBody.failed("校验失败，异常信息：" + errorInformation.toString());
    }

    @ExceptionHandler(Exception.class)
    public ResultBody<?> handleException(Exception e) {
        String stackTrace = ExceptionUtils.getStackTrace(e);
        log.error(stackTrace);
        if (stackTrace.contains("com.netflix.client.ClientException")) {
            if (stackTrace.contains("Read timed out")) {
                return ResultBody.failed("微服务异常: 服务请求超时");
            }
            return ResultBody.failed("微服务请求异常");
        }
        return ResultBody.failed("服务器异常, 请联系管理员!");
    }

    @ExceptionHandler(IOException.class)
    public ResultBody<?> handleIOException(IOException e) {
        log.error(e.getMessage());
        return ResultBody.failed("IO异常");
    }

    @ExceptionHandler(SQLException.class)
    public ResultBody<?> handleSQLException(SQLException e) {
        log.error(e.getMessage());
        return ResultBody.failed("数据库异常");
    }

    @ExceptionHandler(BusinessException.class)
    public ResultBody<?> handleBusinessException(BusinessException e) {
        log.error(e.getMessage());

        ResultCodeInterface code = e.getCode();
        if(code != null){
            return ResultBody.failed(code);
        }

        return ResultBody.failed(e.getMessage());
    }

    @ExceptionHandler(UncategorizedSQLException.class)
    public ResultBody<?> handleUncategorizedSQLException(UncategorizedSQLException e) {
        log.error(e.getMessage());
        ResultBody responseBody = ResultBody.failed("服务器异常, 请联系管理员!");
        Map<String, String> map = new HashMap<>();
        map.put("sql", e.getSql());
        responseBody.setData(map);
        return responseBody;
    }
}
