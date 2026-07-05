package com.example.fileplatform.dto;

import com.example.fileplatform.enums.RoutingStrategy;
import com.example.fileplatform.enums.TaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTaskRequest(
        @NotNull Long fileId,
        @NotBlank String taskName,
        @NotNull TaskType taskType,
        String taskParam,
        Integer priority,
        RoutingStrategy routingStrategy
) {
}
