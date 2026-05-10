package com.taskflow.service;

import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.domain.repository.ProjectRepository;
import com.taskflow.domain.repository.TaskRepository;
import com.taskflow.dto.response.DashboardResponse;
import com.taskflow.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(User user) {
        var projects = projectRepository.findAllByUser(user);
        var myTasks = taskRepository.findByAssignee(user);
        var overdueTasks = taskRepository.findOverdueByUser(user, LocalDate.now());

        // Streams: agrupa tarefas por status usando groupingBy + counting
        Map<String, Long> tasksByStatus = Arrays.stream(TaskStatus.values())
                .collect(Collectors.toMap(
                        TaskStatus::getDisplayName,
                        status -> myTasks.stream()
                                .filter(t -> t.getStatus() == status)
                                .count()
                ));

        long completedTasks = myTasks.stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();

        // Demonstra limit() e collect() em streams
        var recentTasks = myTasks.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(5)
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        var myTaskResponses = myTasks.stream()
                .filter(t -> !t.getStatus().isTerminal())
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        return new DashboardResponse(
                projects.size(),
                myTasks.size(),
                (int) completedTasks,
                overdueTasks.size(),
                tasksByStatus,
                recentTasks,
                myTaskResponses
        );
    }
}
