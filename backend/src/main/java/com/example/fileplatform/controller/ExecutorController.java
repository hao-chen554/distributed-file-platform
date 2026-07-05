package com.example.fileplatform.controller;

import com.example.fileplatform.common.ApiResponse;
import com.example.fileplatform.entity.ExecutorNode;
import com.example.fileplatform.executor.ExecutorRegistry;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "执行器")
@RestController
@RequestMapping("/api/executors")
@RequiredArgsConstructor
public class ExecutorController {
    private final ExecutorRegistry executorRegistry;

    @GetMapping
    public ApiResponse<List<ExecutorNode>> list() {
        return ApiResponse.ok(executorRegistry.onlineNodes());
    }
}
