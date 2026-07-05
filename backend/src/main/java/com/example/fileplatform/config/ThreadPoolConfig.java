package com.example.fileplatform.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@RequiredArgsConstructor
public class ThreadPoolConfig {
    private final ThreadPoolProperties properties;

    @Bean("mergeExecutor")
    public Executor mergeExecutor() {
        return build("merge-", properties.getMerge());
    }

    @Bean("processExecutor")
    public Executor processExecutor() {
        return build("process-", properties.getProcess());
    }

    @Bean("scheduleExecutor")
    public Executor scheduleExecutor() {
        return build("schedule-", properties.getSchedule());
    }

    private ThreadPoolTaskExecutor build(String prefix, ThreadPoolProperties.Pool pool) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix(prefix);
        executor.setCorePoolSize(pool.getCoreSize());
        executor.setMaxPoolSize(pool.getMaxSize());
        executor.setQueueCapacity(pool.getQueueCapacity());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
