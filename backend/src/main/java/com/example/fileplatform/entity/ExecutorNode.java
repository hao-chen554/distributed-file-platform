package com.example.fileplatform.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.example.fileplatform.enums.ExecutorStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@TableName("executor_node")
@EqualsAndHashCode(callSuper = true)
public class ExecutorNode extends BaseEntity {
    @TableId
    private Long id;
    private String executorId;
    private String host;
    private Integer port;
    private ExecutorStatus status;
    private Integer currentLoad;
    private LocalDateTime lastHeartbeatTime;
}
