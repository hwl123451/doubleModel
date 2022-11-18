package com.boe.epd.scp.interfaces.rest.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultCodeClz implements ResultCodeInterface{

    private int code;
    private String message;

}
