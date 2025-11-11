package com.boe.epd.scp.device.broker.tcp;

import org.springframework.stereotype.Service;

@Service
public class NettySendCallbackImpl implements NettySendCallback {
    Boolean state = false;

    @Override
    public void finish(boolean success) {
        state = success;
    }

    @Override
    public Boolean getState() {
        return state;
    }


}
