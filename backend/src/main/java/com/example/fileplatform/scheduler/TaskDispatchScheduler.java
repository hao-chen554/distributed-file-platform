package com.example.fileplatform.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fileplatform.entity.ProcessTask;
import com.example.fileplatform.entity.SubTask;
import com.example.fileplatform.enums.RoutingStrategy;
import com.example.fileplatform.enums.SubTaskStatus;
import com.example.fileplatform.enums.TaskStatus;
import com.example.fileplatform.executor.ExecutorRegistry;
import com.example.fileplatform.mapper.ProcessTaskMapper;
import com.example.fileplatform.mapper.SubTaskMapper;
import com.example.fileplatform.task.FileTaskProcessor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.Executor;

@Component
@RequiredArgsConstructor
public class TaskDispatchScheduler {
    private final ProcessTaskMapper taskMapper;
    private final SubTaskMapper subTaskMapper;
    private final FileTaskProcessor processor;
    private final ExecutorRegistry executorRegistry;
    private final StringRedisTemplate redisTemplate;
    @Qualifier("processExecutor")
    private final Executor processExecutor;
    @Value("${platform.scheduler.lock-ttl-seconds:30}")
    private long lockTtlSeconds;
    @Value("${platform.scheduler.max-dispatch-count:5}")
    private int maxDispatchCount;

    @Scheduled(fixedDelayString = "${platform.scheduler.scan-interval-ms:5000}")
    public void scan() {
        Boolean locked = redisTemplate.opsForValue().setIfAbsent("lock:task-scheduler", "1", Duration.ofSeconds(lockTtlSeconds));
        if (!Boolean.TRUE.equals(locked)) {
            return;
        }
        try {
            List<ProcessTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<ProcessTask>()
                    .in(ProcessTask::getStatus, TaskStatus.PENDING, TaskStatus.RUNNING, TaskStatus.PARTIAL_SUCCESS)
                    .orderByDesc(ProcessTask::getPriority)
                    .orderByAsc(ProcessTask::getCreateTime)
                    .last("limit " + maxDispatchCount));
            for (ProcessTask task : tasks) {
                dispatch(task);
            }
        } finally {
            redisTemplate.delete("lock:task-scheduler");
        }
    }

    private void dispatch(ProcessTask task) {
        if (task.getStatus() == TaskStatus.PENDING) {
            processor.prepareShards(task);
        }
        // 断点续跑：只挑选 PENDING 或 FAILED 的分片再次提交，不重复执行已成功分片。
        List<SubTask> subTasks = subTaskMapper.selectList(new LambdaQueryWrapper<SubTask>()
                .eq(SubTask::getTaskId, task.getId())
                .in(SubTask::getStatus, SubTaskStatus.PENDING, SubTaskStatus.FAILED)
                .lt(SubTask::getRetryCount, 3)
                .last("limit " + maxDispatchCount));
        for (SubTask subTask : subTasks) {
            String executorId = task.getRoutingStrategy() == RoutingStrategy.LEAST_LOAD
                    ? executorRegistry.chooseLeastLoad()
                    : executorRegistry.chooseRoundRobin();
            executorRegistry.increaseLoad(executorId);
            processExecutor.execute(() -> {
                try {
                    processor.processSubTask(task, subTask, executorId);
                    processor.refreshTaskStatus(taskMapper.selectById(task.getId()));
                } finally {
                    executorRegistry.decreaseLoad(executorId);
                }
            });
        }
    }
}
