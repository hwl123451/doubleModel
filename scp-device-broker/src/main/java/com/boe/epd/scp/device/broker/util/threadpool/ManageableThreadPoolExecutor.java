package com.boe.epd.scp.device.broker.util.threadpool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author : Zongxin.Mao
 * @version : 1.0
 * @date : 2018/07/31
 */
public class ManageableThreadPoolExecutor extends ThreadPoolExecutor {

    private static final Logger logger = LoggerFactory.getLogger(ManageableThreadPoolExecutor.class);

    private final Latch activeTasksLatch = new Latch();
    private final ReentrantLock pauseLock = new ReentrantLock();
    private final Condition unpaused = pauseLock.newCondition();
    private boolean isStopped;


    public ManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, new TaskThreadFactory(), new RejectLogHandler());
    }

    public ManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, new RejectLogHandler());
    }

    public ManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, new TaskThreadFactory(), handler);
    }

    public ManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, TimeUnit unit, BlockingQueue<Runnable> workQueue, ThreadFactory threadFactory, RejectedExecutionHandler handler) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, unit, workQueue, threadFactory, handler);
    }

    public ManageableThreadPoolExecutor(int corePoolSize, int maximumPoolSize, long keepAliveTime, int queueCapacity) {
        super(corePoolSize, maximumPoolSize, keepAliveTime, TimeUnit.SECONDS, new BufferQueue(queueCapacity), new TaskThreadFactory(), new RejectLogHandler());
    }

    public int getActiveTaskCount() {
        return activeTasksLatch.count;
    }

    @Override
    public void execute(Runnable command) {
        execute(command, 0, TimeUnit.MILLISECONDS);
    }

    public void execute(Runnable command, long timeout, TimeUnit unit) {
        try {
            super.execute(command);
        } catch (RejectedExecutionException rx) {
            if (super.getQueue() instanceof BufferQueue) {
                final BufferQueue queue = (BufferQueue) super.getQueue();
                try {
                    if (!queue.force(command, timeout, unit)) {
                        throw new RejectedExecutionException("Buffer queue is full!");
                    }
                } catch (InterruptedException x) {
                    Thread.interrupted();
                    throw new RejectedExecutionException(x);
                }
            } else {
                throw rx;
            }
        }
    }

    @Override
    protected void beforeExecute(Thread t, Runnable r) {
        activeTasksLatch.countUp();
        super.beforeExecute(t, r);
        pauseLock.lock();
        try {
            while (isStopped) {
                unpaused.await();
            }
        } catch (InterruptedException ie) {
            t.interrupt();
        } finally {
            pauseLock.unlock();
        }
    }

    @Override
    protected void afterExecute(Runnable r, Throwable t) {
        try {
            super.afterExecute(r, t);
            if (t != null) {
                logger.error("Executing runnable error", t);
            }
        } finally {
            activeTasksLatch.countDown();
        }
    }

    public void start() {
        pauseLock.lock();
        try {
            isStopped = false;
            unpaused.signalAll();
        } finally {
            pauseLock.unlock();
        }
    }

    public void stop() {
        pauseLock.lock();
        try {
            isStopped = true;
        } finally {
            pauseLock.unlock();
        }
    }

    public boolean isRunning() {
        return !isStopped;
    }

    public void resizePool(int corePoolSize, int maximumPoolSize) {
        setCorePoolSize(corePoolSize);
        setMaximumPoolSize(maximumPoolSize);
    }

    public void resizeQueue(int capacity) {
        synchronized (getQueue()) {
            int size = getQueue().size();
            if (size > capacity) {
                return;
            }
            BufferQueue queue = new BufferQueue(capacity);
            queue.addAll(getQueue());
            queue.setExecutor(this);
        }
    }

    public boolean await(long timeoutMS) {
        try {
            return activeTasksLatch.await(timeoutMS);
        } catch (InterruptedException e) {
        }
        return false;
    }

    private static final class RejectLogHandler implements RejectedExecutionHandler {
        @Override
        public void rejectedExecution(Runnable r,
                                      ThreadPoolExecutor executor) {
            logger.warn("Task[" + r.toString() + "] is rejected!");
            throw new RejectedExecutionException();
        }

    }

    public static final class TaskThreadFactory implements ThreadFactory {

        private final ThreadGroup group;
        private final AtomicInteger threadNumber = new AtomicInteger(1);
        private final String namePrefix = "SCP-Thread-";
        private final boolean daemon = true;
        private final int threadPriority = Thread.NORM_PRIORITY;

        public TaskThreadFactory() {
            SecurityManager s = System.getSecurityManager();
            group = (s != null) ? s.getThreadGroup() : Thread.currentThread().getThreadGroup();
        }

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(group, r, namePrefix + threadNumber.getAndIncrement());
            thread.setDaemon(daemon);
            thread.setPriority(threadPriority);
            return thread;
        }
    }

    private static class Latch {
        private final Object synchObj = new Object();
        private int count;

        public boolean await(long waitMs) throws InterruptedException {
            long startTime = System.currentTimeMillis();
            synchronized (synchObj) {
                while (count > 0) {
                    if (waitMs != 0) {
                        synchObj.wait(waitMs);
                        long curTime = System.currentTimeMillis();
                        if ((curTime - startTime) > waitMs) {
                            return count <= 0;
                        }
                    } else {
                        synchObj.wait();
                    }
                }
                return true;
            }
        }

        public void countDown() {
            synchronized (synchObj) {
                if (--count <= 0) {
                    synchObj.notifyAll();
                }
            }
        }

        public void countUp() {
            synchronized (synchObj) {
                count++;
            }
        }

    }
}
