package com.boe.epd.scp.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {
    String cmdId;    //对应meeting 的id

    String side;
    String serId;
    String binPath;
}
