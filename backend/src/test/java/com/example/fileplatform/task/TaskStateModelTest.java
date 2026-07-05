package com.example.fileplatform.task;

import com.example.fileplatform.enums.SubTaskStatus;
import com.example.fileplatform.enums.TaskStatus;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.assertj.core.api.Assertions.assertThat;

class TaskStateModelTest {
    @Test
    void taskStatusContainsCompleteStateMachine() {
        assertThat(EnumSet.allOf(TaskStatus.class))
                .contains(TaskStatus.PENDING, TaskStatus.RUNNING, TaskStatus.PARTIAL_SUCCESS,
                        TaskStatus.SUCCESS, TaskStatus.FAILED, TaskStatus.CANCELED);
    }

    @Test
    void subTaskSupportsRetryLifecycle() {
        assertThat(EnumSet.allOf(SubTaskStatus.class))
                .contains(SubTaskStatus.PENDING, SubTaskStatus.RUNNING, SubTaskStatus.SUCCESS, SubTaskStatus.FAILED);
    }
}
