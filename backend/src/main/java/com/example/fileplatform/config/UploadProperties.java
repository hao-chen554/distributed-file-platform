package com.example.fileplatform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "platform.upload")
public class UploadProperties {
    private long chunkSize;
    private String tempDir;
}
