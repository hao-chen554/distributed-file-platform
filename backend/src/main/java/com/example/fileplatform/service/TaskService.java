package com.example.fileplatform.service;

import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.dto.CreateTaskRequest;
import com.example.fileplatform.entity.ProcessTask;
import com.example.fileplatform.entity.SubTask;
import com.example.fileplatform.entity.TaskLog;
import com.example.fileplatform.vo.DashboardVO;
import org.springframework.core.io.InputStreamResource;

public interface TaskService {
    Long create(CreateTaskRequest request);

    PageResult<ProcessTask> list(long page, long size);

    ProcessTask detail(Long taskId);

    PageResult<SubTask> subTasks(Long taskId, long page, long size);

    PageResult<TaskLog> logs(Long taskId, long page, long size);

    void retry(Long taskId);

    void cancel(Long taskId);

    InputStreamResource downloadResult(Long taskId);

    DashboardVO dashboard();
}
