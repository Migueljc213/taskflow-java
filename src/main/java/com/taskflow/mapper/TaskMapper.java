package com.taskflow.mapper;

import com.taskflow.domain.entity.Task;
import com.taskflow.dto.response.TaskResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface TaskMapper {

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "project.name", target = "projectName")
    @Mapping(target = "taskKey", expression = "java(task.getTaskKey())")
    @Mapping(target = "statusDisplay", expression = "java(task.getStatus().getDisplayName())")
    @Mapping(target = "priorityDisplay", expression = "java(task.getPriority().getDisplayName())")
    @Mapping(target = "overdue", expression = "java(task.isOverdue())")
    TaskResponse toResponse(Task task);

    List<TaskResponse> toResponseList(List<Task> tasks);
}
