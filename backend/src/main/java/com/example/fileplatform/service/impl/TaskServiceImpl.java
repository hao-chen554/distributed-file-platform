package com.example.fileplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.fileplatform.common.BizException;
import com.example.fileplatform.common.PageResult;
import com.example.fileplatform.dto.CreateTaskRequest;
import com.example.fileplatform.entity.FileMetadata;
import com.example.fileplatform.entity.ProcessTask;
import com.example.fileplatform.entity.SubTask;
import com.example.fileplatform.entity.TaskLog;
import com.example.fileplatform.enums.FileStatus;
import com.example.fileplatform.enums.RoutingStrategy;
import com.example.fileplatform.enums.SubTaskStatus;
import com.example.fileplatform.enums.TaskStatus;
import com.example.fileplatform.mapper.FileMetadataMapper;
import com.example.fileplatform.mapper.ProcessTaskMapper;
import com.example.fileplatform.mapper.SubTaskMapper;
import com.example.fileplatform.mapper.TaskLogMapper;
import com.example.fileplatform.security.SecurityUtils;
import com.example.fileplatform.service.TaskService;
import com.example.fileplatform.storage.ObjectStorageService;
import com.example.fileplatform.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    private final ProcessTaskMapper taskMapper;
    private final SubTaskMapper subTaskMapper;
    private final TaskLogMapper logMapper;
    private final FileMetadataMapper fileMapper;
    private final ObjectStorageService storageService;

    @Override
    @Transactional
    public Long create(CreateTaskRequest request) {
        Long userId = SecurityUtils.currentUserId();
        FileMetadata file = fileMapper.selectById(request.fileId());
        if (file == null || !file.getUserId().equals(userId) || file.getStatus() != FileStatus.COMPLETED) {
            throw new BizException("文件不存在或未上传完成");
        }
        ProcessTask task = new ProcessTask();
        task.setUserId(userId);
        task.setFileId(request.fileId());
        task.setTaskName(request.taskName());
        task.setTaskType(request.taskType());
        task.setTaskParam(request.taskParam());
        task.setPriority(request.priority() == null ? 0 : request.priority());
        task.setRoutingStrategy(request.routingStrategy() == null ? RoutingStrategy.LEAST_LOAD : request.routingStrategy());
        task.setStatus(TaskStatus.PENDING);
        task.setTotalShards(0);
        task.setSuccessShards(0);
        task.setFailedShards(0);
        task.setProcessedCount(0L);
        taskMapper.insert(task);
        log(task.getId(), null, "INFO", "任务创建成功，等待调度");
        return task.getId();
    }

    @Override
    public PageResult<ProcessTask> list(long page, long size) {
        Page<ProcessTask> p = taskMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getUserId, SecurityUtils.currentUserId())
                        .orderByDesc(ProcessTask::getCreateTime));
        return new PageResult<>(p.getTotal(), p.getRecords());
    }

    @Override
    public ProcessTask detail(Long taskId) {
        ProcessTask task = taskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(SecurityUtils.currentUserId())) {
            throw new BizException("任务不存在");
        }
        return task;
    }

    @Override
    public PageResult<SubTask> subTasks(Long taskId, long page, long size) {
        detail(taskId);
        Page<SubTask> p = subTaskMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<SubTask>().eq(SubTask::getTaskId, taskId).orderByAsc(SubTask::getShardIndex));
        return new PageResult<>(p.getTotal(), p.getRecords());
    }

    @Override
    public PageResult<TaskLog> logs(Long taskId, long page, long size) {
        detail(taskId);
        Page<TaskLog> p = logMapper.selectPage(Page.of(page, size),
                new LambdaQueryWrapper<TaskLog>().eq(TaskLog::getTaskId, taskId).orderByDesc(TaskLog::getCreateTime));
        return new PageResult<>(p.getTotal(), p.getRecords());
    }

    @Override
    public void retry(Long taskId) {
        ProcessTask task = detail(taskId);
        List<SubTask> failed = subTaskMapper.selectList(new LambdaQueryWrapper<SubTask>()
                .eq(SubTask::getTaskId, taskId).eq(SubTask::getStatus, SubTaskStatus.FAILED));
        for (SubTask subTask : failed) {
            subTask.setStatus(SubTaskStatus.PENDING);
            subTask.setFailReason(null);
            subTaskMapper.updateById(subTask);
        }
        task.setStatus(TaskStatus.RUNNING);
        taskMapper.updateById(task);
        log(taskId, null, "INFO", "失败分片已重置，等待断点续跑调度");
    }

    @Override
    public void cancel(Long taskId) {
        ProcessTask task = detail(taskId);
        task.setStatus(TaskStatus.CANCELED);
        taskMapper.updateById(task);
        log(taskId, null, "WARN", "任务已取消");
    }

    @Override
    public InputStreamResource downloadResult(Long taskId) {
        ProcessTask task = detail(taskId);
        if (task.getStatus() != TaskStatus.SUCCESS && task.getStatus() != TaskStatus.PARTIAL_SUCCESS) {
            throw new BizException("任务尚未生成结果");
        }
        SubTask first = subTaskMapper.selectOne(new LambdaQueryWrapper<SubTask>()
                .eq(SubTask::getTaskId, taskId).eq(SubTask::getStatus, SubTaskStatus.SUCCESS)
                .orderByAsc(SubTask::getShardIndex).last("limit 1"));
        if (first == null) {
            throw new BizException("结果文件不存在");
        }
        return storageService.getObject(first.getResultObject());
    }

    @Override
    public DashboardVO dashboard() {
        Long userId = SecurityUtils.currentUserId();
        long fileCount = fileMapper.selectCount(new LambdaQueryWrapper<FileMetadata>().eq(FileMetadata::getUserId, userId));
        List<ProcessTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<ProcessTask>().eq(ProcessTask::getUserId, userId));
        long success = tasks.stream().filter(t -> t.getStatus() == TaskStatus.SUCCESS).count();
        double successRate = tasks.isEmpty() ? 0 : success * 100.0 / tasks.size();
        double avgDuration = tasks.stream()
                .filter(t -> t.getStartTime() != null && t.getEndTime() != null)
                .mapToLong(t -> Duration.between(t.getStartTime(), t.getEndTime()).toSeconds())
                .average().orElse(0);
        List<DashboardVO.TrendPoint> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            long count = tasks.stream().filter(t -> t.getCreateTime() != null && t.getCreateTime().toLocalDate().equals(date)).count();
            trend.add(new DashboardVO.TrendPoint(date.toString(), count));
        }
        return new DashboardVO(fileCount, tasks.size(), successRate, avgDuration, trend);
    }

    private void log(Long taskId, Long subTaskId, String level, String message) {
        TaskLog log = new TaskLog();
        log.setTaskId(taskId);
        log.setSubTaskId(subTaskId);
        log.setLevel(level);
        log.setMessage(message);
        logMapper.insert(log);
    }
}
