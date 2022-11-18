package com.boe.epd.scp.device.broker.util.event;

/**
 *
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2021/04/23
 */
public interface EventListener<TYPE extends Enum<TYPE>, EVENT extends AbstractEvent<TYPE>> extends java.util.EventListener {

    void onEvent(EVENT event);

}
