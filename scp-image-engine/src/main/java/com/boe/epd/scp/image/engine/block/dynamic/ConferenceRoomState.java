package com.boe.epd.scp.image.engine.block.dynamic;

/**
 * @author Mao Zongxin
 * @since 1.0
 */
public enum ConferenceRoomState {
    /**
     *
     */
    OCCUPIED("会议中"),IDLE("空闲");

    private final String state;

    ConferenceRoomState(String state) {
        this.state = state;
    }

    public String getState() {
        return state;
    }
}
