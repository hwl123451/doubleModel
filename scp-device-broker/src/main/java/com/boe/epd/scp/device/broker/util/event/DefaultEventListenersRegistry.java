package com.boe.epd.scp.device.broker.util.event;

import com.boe.epd.scp.device.broker.util.threadpool.ManageableThreadPoolExecutor;
import com.boe.epd.scp.device.broker.util.threadpool.ThreadPoolExecutorFactory;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2021/04/23
 */
public class DefaultEventListenersRegistry<EVENTTYPE extends Enum<EVENTTYPE>, EVENT extends AbstractEvent<EVENTTYPE>, LISTENER extends EventListener<EVENTTYPE, EVENT>> implements EventListenersRegistry<EVENTTYPE, EVENT, LISTENER> {

    private final HashMap<EVENTTYPE, HashMap<String, LISTENER>> eventListenersMap = new HashMap<>();

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    private final ReentrantReadWriteLock.ReadLock readLock = lock.readLock();

    private final ReentrantReadWriteLock.WriteLock writeLock = lock.writeLock();

    ThreadPoolExecutorFactory threadPoolExecutorFactory = new ThreadPoolExecutorFactory();

    ManageableThreadPoolExecutor executor = threadPoolExecutorFactory.newManageableThreadPoolExecutor();

    @Override
    public void register(EVENTTYPE eventType, String name, LISTENER listener) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type is illegal");
        }
        if (StringUtils.isEmpty(name)) {
            throw new IllegalArgumentException("Listener name is illegal");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener is illegal");
        }
        writeLock.lock();
        try {
            HashMap<String, LISTENER> listenerMap = eventListenersMap.get(eventType);
            if (MapUtils.isEmpty(listenerMap)) {
                listenerMap = new HashMap<>();
                eventListenersMap.put(eventType, listenerMap);
            }
            if (!listenerMap.containsKey(name)) {
                listenerMap.put(name, listener);
            }
        } finally {
            writeLock.unlock();
        }
    }

    @Override
    public LISTENER unregister(EVENTTYPE eventType, String name) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type is illegal");
        }
        if (StringUtils.isEmpty(name)) {
            throw new IllegalArgumentException("Listener name is illegal");
        }
        writeLock.lock();
        try {
            HashMap<String, LISTENER> listenerMap = eventListenersMap.get(eventType);
            if (MapUtils.isEmpty(listenerMap)) {
                return null;
            }
            return listenerMap.remove(name);
        } finally {
            writeLock.unlock();
        }
    }

    @Override
    public LISTENER find(EVENTTYPE eventType, String name) {
        if (eventType == null) {
            throw new IllegalArgumentException("Event type is illegal");
        }
        if (StringUtils.isEmpty(name)) {
            throw new IllegalArgumentException("Listener name is illegal");
        }
        readLock.lock();
        try {
            HashMap<String, LISTENER> listenerMap = eventListenersMap.get(eventType);
            if (MapUtils.isEmpty(listenerMap)) {
                return null;
            }
            return listenerMap.get(name);
        } finally {
            readLock.unlock();
        }
    }

    @Override
    public Collection<LISTENER> find(EVENTTYPE eventType) {
        readLock.lock();
        try {
            HashMap<String, LISTENER> listenerMap = eventListenersMap.get(eventType);
            if (MapUtils.isEmpty(listenerMap)) {
                return null;
            }
            return listenerMap.values();
        } finally {
            readLock.unlock();
        }
    }

    @Override
    public void clear() {
        writeLock.lock();
        try {
            eventListenersMap.clear();
        } finally {
            writeLock.unlock();
        }
    }

    @Override
    public void fireEvent(EVENTTYPE eventType, EVENT event) {
        Collection<LISTENER> listeners = find(eventType);
        if (CollectionUtils.isEmpty(listeners)) {
            return;
        }
        for (LISTENER listener : listeners) {
            listener.onEvent(event);
        }
    }

    public void asyncFireEvent(EVENTTYPE eventType, EVENT event) {
        Collection<LISTENER> listeners = find(eventType);
        if (CollectionUtils.isEmpty(listeners)) {
            return;
        }
        for (LISTENER listener : listeners) {
            executor.execute(() -> listener.onEvent(event), 5, TimeUnit.MINUTES);
        }
    }

}
