package com.example.fileplatform.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fileplatform.common.BizException;
import com.example.fileplatform.config.MinioProperties;
import com.example.fileplatform.entity.FileMetadata;
import com.example.fileplatform.entity.ProcessTask;
import com.example.fileplatform.entity.SubTask;
import com.example.fileplatform.entity.TaskLog;
import com.example.fileplatform.enums.SubTaskStatus;
import com.example.fileplatform.enums.TaskStatus;
import com.example.fileplatform.enums.TaskType;
import com.example.fileplatform.mapper.FileMetadataMapper;
import com.example.fileplatform.mapper.ProcessTaskMapper;
import com.example.fileplatform.mapper.SubTaskMapper;
import com.example.fileplatform.mapper.TaskLogMapper;
import com.example.fileplatform.storage.ObjectStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FileTaskProcessor {
    private static final int SHARD_LINE_SIZE = 5000;
    private final FileMetadataMapper fileMapper;
    private final ProcessTaskMapper taskMapper;
    private final SubTaskMapper subTaskMapper;
    private final TaskLogMapper logMapper;
    private final ObjectStorageService storageService;
    private final MinioProperties minioProperties;

    public void prepareShards(ProcessTask task) {
        if (subTaskMapper.selectCount(new LambdaQueryWrapper<SubTask>().eq(SubTask::getTaskId, task.getId())) > 0) {
            return;
        }
        FileMetadata file = fileMapper.selectById(task.getFileId());
        long totalLines = countLines(file.getObjectName());
        int shards = Math.max(1, (int) Math.ceil(totalLines * 1.0 / SHARD_LINE_SIZE));
        for (int i = 0; i < shards; i++) {
            SubTask subTask = new SubTask();
            subTask.setTaskId(task.getId());
            subTask.setFileId(task.getFileId());
            subTask.setShardIndex(i);
            subTask.setStartLine((long) i * SHARD_LINE_SIZE + 1);
            subTask.setEndLine(Math.min(totalLines, (long) (i + 1) * SHARD_LINE_SIZE));
            subTask.setStatus(SubTaskStatus.PENDING);
            subTask.setRetryCount(0);
            subTask.setProcessedCount(0L);
            subTaskMapper.insert(subTask);
        }
        task.setTotalShards(shards);
        task.setStatus(TaskStatus.RUNNING);
        task.setStartTime(LocalDateTime.now());
        taskMapper.updateById(task);
        log(task.getId(), null, "INFO", "任务拆分完成，共 " + shards + " 个分片");
    }

    public void processSubTask(ProcessTask task, SubTask subTask, String executorId) {
        subTask.setExecutorId(executorId);
        subTask.setStatus(SubTaskStatus.RUNNING);
        subTask.setStartTime(LocalDateTime.now());
        subTaskMapper.updateById(subTask);
        try {
            FileMetadata file = fileMapper.selectById(task.getFileId());
            List<String> output = new ArrayList<>();
            long processed = 0;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    storageService.getObject(file.getObjectName()).getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                long lineNo = 0;
                while ((line = reader.readLine()) != null) {
                    lineNo++;
                    if (lineNo < subTask.getStartLine() || lineNo > subTask.getEndLine()) {
                        continue;
                    }
                    processed++;
                    handleLine(task, line, output);
                }
            }
            String result = String.join(System.lineSeparator(), output);
            String objectName = "result/task-" + task.getId() + "/shard-" + subTask.getShardIndex() + ".txt";
            storageService.putObject(objectName, new ByteArrayInputStream(result.getBytes(StandardCharsets.UTF_8)),
                    result.getBytes(StandardCharsets.UTF_8).length, "text/plain");
            subTask.setResultObject(objectName);
            subTask.setProcessedCount(processed);
            subTask.setStatus(SubTaskStatus.SUCCESS);
            subTask.setEndTime(LocalDateTime.now());
            subTaskMapper.updateById(subTask);
            log(task.getId(), subTask.getId(), "INFO", "分片执行成功，处理行数 " + processed);
        } catch (Exception e) {
            subTask.setStatus(SubTaskStatus.FAILED);
            subTask.setRetryCount(subTask.getRetryCount() + 1);
            subTask.setFailReason(e.getMessage());
            subTask.setEndTime(LocalDateTime.now());
            subTaskMapper.updateById(subTask);
            log(task.getId(), subTask.getId(), "ERROR", "分片执行失败: " + e.getMessage());
        }
    }

    public void refreshTaskStatus(ProcessTask task) {
        List<SubTask> subs = subTaskMapper.selectList(new LambdaQueryWrapper<SubTask>().eq(SubTask::getTaskId, task.getId()));
        long success = subs.stream().filter(s -> s.getStatus() == SubTaskStatus.SUCCESS).count();
        long failed = subs.stream().filter(s -> s.getStatus() == SubTaskStatus.FAILED).count();
        long running = subs.stream().filter(s -> s.getStatus() == SubTaskStatus.RUNNING || s.getStatus() == SubTaskStatus.PENDING).count();
        long processed = subs.stream().mapToLong(s -> s.getProcessedCount() == null ? 0 : s.getProcessedCount()).sum();
        task.setSuccessShards((int) success);
        task.setFailedShards((int) failed);
        task.setProcessedCount(processed);
        if (running == 0) {
            task.setEndTime(LocalDateTime.now());
            task.setStatus(failed == 0 ? TaskStatus.SUCCESS : success > 0 ? TaskStatus.PARTIAL_SUCCESS : TaskStatus.FAILED);
            task.setResultBucket(minioProperties.getBucket());
            task.setResultObject("result/task-" + task.getId() + "/");
        }
        taskMapper.updateById(task);
    }

    private void handleLine(ProcessTask task, String line, List<String> output) {
        if (task.getTaskType() == TaskType.LINE_COUNT) {
            output.add("1");
        } else if (task.getTaskType() == TaskType.KEYWORD_FILTER) {
            String keyword = task.getTaskParam() == null ? "" : task.getTaskParam();
            if (line.contains(keyword)) {
                output.add(line);
            }
        } else if (task.getTaskType() == TaskType.CSV_VALIDATE) {
            int columns = parseExpectedColumns(task.getTaskParam());
            if (line.split(",", -1).length != columns) {
                output.add("INVALID: " + line);
            }
        }
    }

    private int parseExpectedColumns(String param) {
        try {
            return Integer.parseInt(param == null || param.isBlank() ? "3" : param);
        } catch (NumberFormatException e) {
            throw new BizException("CSV 校验参数应为列数");
        }
    }

    private long countLines(String objectName) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                storageService.getObject(objectName).getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().count();
        } catch (Exception e) {
            throw new BizException("读取原始文件失败: " + e.getMessage());
        }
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
