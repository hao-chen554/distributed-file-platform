package com.example.fileplatform.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("分布式大文件处理平台 API")
                .version("1.0.0")
                .description("分片上传、异步任务、执行器监控和结果下载接口文档"));
    }
}
