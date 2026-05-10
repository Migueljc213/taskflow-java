package com.taskflow.service;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.entity.Task;
import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.domain.repository.ProjectRepository;
import com.taskflow.domain.repository.TaskRepository;
import com.taskflow.domain.repository.UserRepository;
import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.exception.BusinessException;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    @Transactional(readOnly = true)
    public List<TaskResponse> findByProject(Long projectId, User user) {
        var project = findProjectOrThrow(projectId);
        verifyMembership(project, user);

        return taskRepository.findByProjectOrderByCreatedAtDesc(project)
                .stream()
                // Demonstra Streams e method references
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Paginação + filtros combinados
    @Transactional(readOnly = true)
    public Page<TaskResponse> findByProjectFiltered(Long projectId, TaskStatus status,
                                                     TaskPriority priority, Long assigneeId,
                                                     User user, Pageable pageable) {
        var project = findProjectOrThrow(projectId);
        verifyMembership(project, user);

        return taskRepository.findByProjectWithFilters(project, status, priority, assigneeId, pageable)
                .map(taskMapper::toResponse);  // Page.map() aplica transformação mantendo paginação
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id, User user) {
        var task = findTaskOrThrow(id);
        verifyMembership(task.getProject(), user);
        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse create(CreateTaskRequest request, User reporter) {
        var project = findProjectOrThrow(request.getProjectId());
        verifyMembership(project, reporter);

        // Optional: trata assignee que pode ser nulo
        var assignee = Optional.ofNullable(request.getAssigneeId())
                .flatMap(userRepository::findById)
                .orElse(null);

        if (assignee != null && !project.isMember(assignee)) {
            throw new BusinessException("Usuário assignado não é membro do projeto");
        }

        Integer taskNumber = taskRepository.nextTaskNumber(project);

        var task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .storyPoints(request.getStoryPoints())
                .project(project)
                .assignee(assignee)
                .reporter(reporter)
                .taskNumber(taskNumber)
                .build();

        var saved = taskRepository.save(task);
        log.info("Tarefa criada: {} no projeto {}", saved.getTaskKey(), project.getCode());
        return taskMapper.toResponse(saved);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatus newStatus, User user) {
        var task = findTaskOrThrow(id);
        verifyMembership(task.getProject(), user);

        // Regra de negócio: apenas assignee ou dono do projeto podem mover tarefas
        boolean isAssignee = user.equals(task.getAssignee());
        boolean isOwner = user.equals(task.getProject().getOwner());
        boolean isAdmin = user.isAdmin();

        if (!isAssignee && !isOwner && !isAdmin) {
            throw new UnauthorizedException("Apenas o responsável ou dono pode mover esta tarefa");
        }

        // Delegamos a lógica de transição para a própria entidade (DDD)
        task.transitionTo(newStatus);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, CreateTaskRequest request, User user) {
        var task = findTaskOrThrow(id);
        verifyMembership(task.getProject(), user);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setStoryPoints(request.getStoryPoints());

        // Optional com flatMap para nullable
        var assignee = Optional.ofNullable(request.getAssigneeId())
                .flatMap(userRepository::findById)
                .orElse(null);
        task.setAssignee(assignee);

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id, User user) {
        var task = findTaskOrThrow(id);
        if (!task.getProject().getOwner().equals(user) && !user.isAdmin()) {
            throw new UnauthorizedException("Apenas o dono do projeto pode excluir tarefas");
        }
        taskRepository.delete(task);
    }

    // Tarefas atrasadas do usuário - demonstra LocalDate
    @Transactional(readOnly = true)
    public List<TaskResponse> findOverdueTasks(User user) {
        return taskRepository.findOverdueByUser(user, LocalDate.now())
                .stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }

    // Estatísticas por status - demonstra conversão de Object[] para Map
    @Transactional(readOnly = true)
    public java.util.Map<String, Long> getStatusStats(Long projectId, User user) {
        var project = findProjectOrThrow(projectId);
        verifyMembership(project, user);

        return taskRepository.countByStatusForProject(project)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((TaskStatus) row[0]).getDisplayName(),
                        row -> (Long) row[1]
                ));
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto", id));
    }

    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa", id));
    }

    private void verifyMembership(Project project, User user) {
        if (!project.isMember(user) && !user.isAdmin()) {
            throw new UnauthorizedException("Você não é membro deste projeto");
        }
    }
}
