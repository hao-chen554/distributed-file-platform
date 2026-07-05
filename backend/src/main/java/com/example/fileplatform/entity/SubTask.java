package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.fileplatform.enums.SubTaskStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("sub_task")
@EqualsAndHashCode(callSuper = true)
public class SubTask extends BaseEntity {
    @TableId
    private Long id;
    private Long taskId;
    private Long fileId;
    private Integer shardIndex;
    private Long startLine;
    private Long endLine;
    private SubTaskStatus status;
    private Integer retryCount;
    private Long processedCount;
    private String resultObject;
    private String executorId;
    private String failReason;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
