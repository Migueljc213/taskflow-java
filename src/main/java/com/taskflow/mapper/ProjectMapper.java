package com.taskflow.mapper;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.dto.response.ProjectResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface ProjectMapper {

    @Mapping(target = "memberCount", expression = "java(project.getMembers().size())")
    @Mapping(target = "totalTasks", expression = "java((long) project.getTasks().size())")
    @Mapping(target = "completedTasks",
             expression = "java(project.countTasksByStatus(com.taskflow.domain.enums.TaskStatus.DONE))")
    ProjectResponse toResponse(Project project);

    List<ProjectResponse> toResponseList(List<Project> projects);
}
