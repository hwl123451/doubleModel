package com.boe.epd.scp.device.broker;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public class Device {
    private final String id;
    private final Category category;

    public Device(String id, Category category) {
        this.id = id;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public enum Category {
        AP, DOORPLATE;
    }
}
