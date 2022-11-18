package com.boe.epd.scp.device.broker.util.event;

/**
 *  Interface Defining Events API
 *
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2017-03-03
 */
public interface Event<TYPE extends Enum<TYPE>> {

    TYPE getType();

    long getTimestamp();

}
