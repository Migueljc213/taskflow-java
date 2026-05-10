package com.taskflow.dto.response;

import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(
        Long id,
        String taskKey,
        String title,
        String description,
        TaskStatus status,
        String statusDisplay,
        TaskPriority priority,
        String priorityDisplay,
        LocalDate dueDate,
        boolean overdue,
        Integer storyPoints,
        UserResponse assignee,
        UserResponse reporter,
        Long projectId,
        String projectName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
