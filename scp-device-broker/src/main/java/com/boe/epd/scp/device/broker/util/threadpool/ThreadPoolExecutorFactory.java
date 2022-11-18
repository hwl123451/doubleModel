package com.boe.epd.scp.device.broker.util.threadpool;

/**
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2018/07/31
 */
public class ThreadPoolExecutorFactory {
    private int corePoolSize = 4;
    private int maximumPoolSize = 4;
    private long keepAliveTime = 300;
    private int queueCapacity = 100;

    public int getCorePoolSize() {
        return corePoolSize;
    }

    public void setCorePoolSize(int corePoolSize) {
        this.corePoolSize = corePoolSize;
    }

    public int getMaximumPoolSize() {
        return maximumPoolSize;
    }

    public void setMaximumPoolSize(int maximumPoolSize) {
        this.maximumPoolSize = maximumPoolSize;
    }

    public long getKeepAliveTime() {
        return keepAliveTime;
    }

    public void setKeepAliveTime(long keepAliveTime) {
        this.keepAliveTime = keepAliveTime;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public void setQueueCapacity(int queueCapacity) {
        this.queueCapacity = queueCapacity;
    }

    public ManageableThreadPoolExecutor newManageableThreadPoolExecutor() {
        return new ManageableThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, queueCapacity);
    }

    public ManageableThreadPoolExecutor newManageableThreadPoolExecutor(int fixedPoolSize) {
        return newManageableThreadPoolExecutor(fixedPoolSize, fixedPoolSize);
    }

    public ManageableThreadPoolExecutor newManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize) {
        return new ManageableThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, queueCapacity);
    }
}
