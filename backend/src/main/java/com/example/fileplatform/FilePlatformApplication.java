package com.example.fileplatform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@MapperScan("com.example.fileplatform.mapper")
@SpringBootApplication
public class FilePlatformApplication {
    public static void main(String[] args) {
        SpringApplication.run(FilePlatformApplication.class, args);
    }
}
