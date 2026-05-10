package com.taskflow.dto.response;

import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        String code,
        boolean active,
        UserResponse owner,
        int memberCount,
        long totalTasks,
        long completedTasks,
        LocalDateTime createdAt
) {
    // Cálculo derivado dentro do record - demonstra métodos em records
    public int completionPercentage() {
        if (totalTasks == 0) return 0;
        return (int) ((completedTasks * 100) / totalTasks);
    }
}
