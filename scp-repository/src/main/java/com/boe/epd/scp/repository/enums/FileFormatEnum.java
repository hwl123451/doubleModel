package com.boe.epd.scp.repository.enums;

public enum FileFormatEnum {

    IMG(1,"JPG,BMP,PNG,GIF,SWF,TIF,GIF,JPEG,BLOB"),
    BIN(2,"BIN"),
    PDF(3,"PDF");

    private Integer code;
    private String msg;

    FileFormatEnum(Integer  code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
