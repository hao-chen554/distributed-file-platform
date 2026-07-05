package com.example.fileplatform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "platform.jwt")
public class JwtProperties {
    private String secret;
    private long expirationMinutes;
}
