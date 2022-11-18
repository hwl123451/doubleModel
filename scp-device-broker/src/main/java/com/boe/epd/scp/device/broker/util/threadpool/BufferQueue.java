package com.boe.epd.scp.device.broker.util.threadpool;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2018/07/31
 */
public class BufferQueue extends LinkedBlockingQueue<Runnable> {

    private ManageableThreadPoolExecutor executor;

    public BufferQueue(int capacity) {
        super(capacity);
    }

    public void setExecutor(ManageableThreadPoolExecutor executor) {
        this.executor = executor;
    }

    public boolean force(Runnable runnable) {
        if (executor.isShutdown()) {
            throw new RejectedExecutionException("Thread pool is shutdown!");
        }
        return super.offer(runnable);
    }

    public boolean force(Runnable o, long timeout, TimeUnit unit) throws InterruptedException {
        if (executor.isShutdown()) {
            throw new RejectedExecutionException("Thread pool is shutdown!");
        }
        return super.offer(o, timeout, unit);
    }

    @Override
    public boolean offer(Runnable o) {
        if (executor == null) {
            return super.offer(o);
        }
        if (executor.getPoolSize() == executor.getMaximumPoolSize()) {
            return super.offer(o);
        }
        if (executor.getActiveTaskCount() < (executor.getPoolSize())) {
            return super.offer(o);
        }
        return executor.getPoolSize() >= executor.getMaximumPoolSize() && super.offer(o);
    }

}
