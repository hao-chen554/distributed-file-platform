package com.example.fileplatform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "platform.thread-pools")
public class ThreadPoolProperties {
    private Pool merge = new Pool();
    private Pool process = new Pool();
    private Pool schedule = new Pool();

    @Data
    public static class Pool {
        private int coreSize;
        private int maxSize;
        private int queueCapacity;
    }
}
