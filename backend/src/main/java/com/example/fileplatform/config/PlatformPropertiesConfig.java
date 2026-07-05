package com.example.fileplatform.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        JwtProperties.class,
        MinioProperties.class,
        UploadProperties.class,
        ThreadPoolProperties.class
})
public class PlatformPropertiesConfig {
}
