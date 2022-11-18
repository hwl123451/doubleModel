package com.boe.epd.scp.interfaces.rest.common;


import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "响应结果")
public class ResultBody<T> implements Serializable {
    /**
     * 响应编码
     */
    @ApiModelProperty(value = "响应编码:0-请求处理成功")
    private int code = 1000;
    /**
     * 提示消息
     */
    @ApiModelProperty(value = "提示消息")
    private String message;

    /**
     * 响应数据
     */
    @ApiModelProperty(value = "响应数据")
    private T data;

    public ResultBody() {
        super();
    }

    public static ResultBody ok() {
        return new ResultBody().code(ResultCode.OK.getCode()).msg(ResultCode.OK.getMessage());
    }

    public static ResultBody failed() {
        return new ResultBody().code(ResultCode.FAIL.getCode()).msg(ResultCode.FAIL.getMessage());
    }

    public static ResultBody failed(String message) {
        return new ResultBody().code(ResultCode.FAIL.getCode()).message(message);
    }

    public static ResultBody failed(ResultCodeInterface code) {
        return new ResultBody().code(code.getCode()).message(code.getMessage());
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @JSONField(serialize = false, deserialize = false)
    @JsonIgnore
    public boolean isOk() {
        return this.code == ResultCode.OK.getCode();
    }

    public ResultBody code(int code) {
        this.code = code;
        this.message = ResultCode.getResultEnum(this.code).getMessage();
        return this;
    }

    public ResultBody msg(String message) {
        this.message = ResultCode.getResultEnum(this.code).getMessage();
        return this;
    }

    public ResultBody message(String message) {
        this.message = message;
        return this;
    }

    public ResultBody data(T data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "ResultBody{" +
                "code=" + code +
                ", message='" + message + '\'' +
                '}';
    }
}
