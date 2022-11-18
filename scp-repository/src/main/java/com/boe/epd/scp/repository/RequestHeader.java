package com.boe.epd.scp.repository;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 请求头
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestHeader {

    private String userId;

    private Integer roleId;

    private String roleName;

    private String userName;

}
