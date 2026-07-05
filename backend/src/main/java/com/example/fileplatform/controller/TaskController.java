package com.example.fileplatform.controller;

import com.example.fileplatform.common.ApiResponse;
import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.dto.CreateTaskRequest;
import com.example.fileplatform.entity.ProcessTask;
import com.example.fileplatform.entity.SubTask;
import com.example.fileplatform.entity.TaskLog;
import com.example.fileplatform.service.TaskService;
import com.example.fileplatform.vo.DashboardVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "任务")
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @PostMapping
    public ApiResponse<Long> create(@RequestBody @Valid CreateTaskRequest request) {
        return ApiResponse.ok(taskService.create(request));
    }

    @GetMapping
    public ApiResponse<PageResult<ProcessTask>> list(@RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size) {
        return ApiResponse.ok(taskService.list(page, size));
    }

    @GetMapping("/{taskId}")
    public ApiResponse<ProcessTask> detail(@PathVariable Long taskId) {
        return ApiResponse.ok(taskService.detail(taskId));
    }

    @GetMapping("/{taskId}/subtasks")
    public ApiResponse<PageResult<SubTask>> subTasks(@PathVariable Long taskId,
                                                     @RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "50") long size) {
        return ApiResponse.ok(taskService.subTasks(taskId, page, size));
    }

    @GetMapping("/{taskId}/logs")
    public ApiResponse<PageResult<TaskLog>> logs(@PathVariable Long taskId,
                                                 @RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "50") long size) {
        return ApiResponse.ok(taskService.logs(taskId, page, size));
    }

    @PostMapping("/{taskId}/retry")
    public ApiResponse<Void> retry(@PathVariable Long taskId) {
        taskService.retry(taskId);
        return ApiResponse.ok();
    }

    @PostMapping("/{taskId}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long taskId) {
        taskService.cancel(taskId);
        return ApiResponse.ok();
    }

    @GetMapping("/{taskId}/result")
    public ResponseEntity<InputStreamResource> result(@PathVariable Long taskId) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(taskService.downloadResult(taskId));
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardVO> dashboard() {
        return ApiResponse.ok(taskService.dashboard());
    }
}
