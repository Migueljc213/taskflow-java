package com.taskflow.dto.response;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
        int totalProjects,
        int totalTasks,
        int completedTasks,
        int overdueTasks,
        Map<String, Long> tasksByStatus,
        List<TaskResponse> recentTasks,
        List<TaskResponse> myTasks
) {}
