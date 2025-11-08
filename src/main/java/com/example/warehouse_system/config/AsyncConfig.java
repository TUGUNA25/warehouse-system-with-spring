package com.example.warehouse_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean("orderIntakeExecutor")
    public TaskExecutor orderIntakeExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(4);
        exec.setMaxPoolSize(8);
        exec.setQueueCapacity(100);
        exec.setThreadNamePrefix("order-intake-");
        exec.initialize();
        return exec;
    }

    @Bean("workerExecutor")
    public TaskExecutor workerExecutor() {
        ThreadPoolTaskExecutor exec = new ThreadPoolTaskExecutor();
        exec.setCorePoolSize(2);       // we’ll start two workers
        exec.setMaxPoolSize(2);
        exec.setQueueCapacity(0);
        exec.setThreadNamePrefix("worker-");
        exec.initialize();
        return exec;
    }
}