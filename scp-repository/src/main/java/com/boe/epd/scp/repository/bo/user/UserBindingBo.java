package com.boe.epd.scp.repository.bo.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 10507807
 * @version 1.0
 * @date 2022/5/5 16:03
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserBindingBo {
    private String id;

    private String username;

    private Integer roleId;

    private Integer binded;
}
