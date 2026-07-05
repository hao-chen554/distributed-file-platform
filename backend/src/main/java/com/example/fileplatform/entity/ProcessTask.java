package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.fileplatform.enums.RoutingStrategy;
import com.example.fileplatform.enums.TaskStatus;
import com.example.fileplatform.enums.TaskType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("process_task")
@EqualsAndHashCode(callSuper = true)
public class ProcessTask extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private Long fileId;
    private String taskName;
    private TaskType taskType;
    private String taskParam;
    private TaskStatus status;
    private Integer priority;
    private RoutingStrategy routingStrategy;
    private Integer totalShards;
    private Integer successShards;
    private Integer failedShards;
    private Long processedCount;
    private String resultBucket;
    private String resultObject;
    private String failReason;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
