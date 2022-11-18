package com.boe.epd.scp.device.broker.util.event;

import java.util.Collection;

/**
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2019/12/04
 */
public interface EventListenersRegistry<EVENTTYPE, EVENT, LISTENER> {

    void register(EVENTTYPE eventType, String name, LISTENER listener);

    LISTENER unregister(EVENTTYPE eventType, String name);

    LISTENER find(EVENTTYPE eventType, String name);

    Collection<LISTENER> find(EVENTTYPE eventType);

    void clear();

    void fireEvent(EVENTTYPE eventType, EVENT event);

}
