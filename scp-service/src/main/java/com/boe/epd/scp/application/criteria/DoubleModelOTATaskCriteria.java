package com.boe.epd.scp.application.criteria;

import lombok.Data;

import java.util.List;

@Data
public class DoubleModelOTATaskCriteria {

    List<String> mac;

    Integer otaId;
}
