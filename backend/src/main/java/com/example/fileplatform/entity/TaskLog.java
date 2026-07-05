package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@TableName("task_log")
@EqualsAndHashCode(callSuper = true)
public class TaskLog extends BaseEntity {
    @TableId
    private Long id;
    private Long taskId;
    private Long subTaskId;
    private String level;
    private String message;
}
