package com.boe.epd.scp.repository.bo.tcp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmdTimeOutBO {
    String mac ;
    String uuid;
}
