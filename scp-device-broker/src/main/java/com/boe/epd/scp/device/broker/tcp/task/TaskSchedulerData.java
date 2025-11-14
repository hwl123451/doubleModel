package com.boe.epd.scp.device.broker.tcp.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
@Slf4j
public class TaskSchedulerData {



    //key mac-taskId
    public final Map<String, ScheduledTask> scheduledTasks = new ConcurrentHashMap<>();

    public final Map<String, AtomicInteger> taskCounters = new ConcurrentHashMap<>();


    public boolean cancelTask(String taskId) {
        ScheduledTask scheduledTask = scheduledTasks.get(taskId);
        if (scheduledTask != null) {
            scheduledTask.cancel(); // 或者 scheduledTask.cancel(true)
            scheduledTasks.remove(taskId);
            log.info("任务取消执行:{}",taskId);
            return true;
        }
        return false;
    }

    public Set<String> getAllTaskIdsByMac(String mac) {
        return scheduledTasks.keySet()
                .stream()
                .filter(key -> key.startsWith(mac + "-"))
                .collect(Collectors.toSet());
    }
}
