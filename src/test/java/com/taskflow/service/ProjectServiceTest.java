package com.taskflow.service;

import com.taskflow.domain.entity.Project;
import com.taskflow.domain.entity.User;
import com.taskflow.domain.repository.ProjectRepository;
import com.taskflow.domain.repository.UserRepository;
import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.dto.response.ProjectResponse;
import com.taskflow.dto.response.UserResponse;
import com.taskflow.exception.BusinessException;
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.mapper.ProjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectService")
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectService projectService;

    private User owner;
    private User otherUser;
    private Project project;
    private ProjectResponse projectResponse;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("owner").build();
        otherUser = User.builder().id(2L).username("other").build();

        project = Project.builder()
                .id(10L)
                .name("Projeto Teste")
                .code("TESTE")
                .owner(owner)
                .members(new ArrayList<>(List.of(owner)))
                .tasks(new ArrayList<>())
                .active(true)
                .build();

        var ownerResponse = new UserResponse(1L, "owner", "owner@test.com",
                "Owner", "USER", true, null);
        projectResponse = new ProjectResponse(10L, "Projeto Teste", null, "TESTE",
                true, ownerResponse, 1, 0, 0, null);
    }

    @Test
    @DisplayName("deve criar projeto quando código é único")
    void shouldCreateProjectWhenCodeIsUnique() {
        var request = new CreateProjectRequest("Novo Projeto", "Desc", "NOVO");

        given(projectRepository.existsByCode("NOVO")).willReturn(false);
        given(projectRepository.save(any(Project.class))).willReturn(project);
        given(projectMapper.toResponse(project)).willReturn(projectResponse);

        var result = projectService.create(request, owner);

        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo("TESTE");
        then(projectRepository).should().save(any(Project.class));
    }

    @Test
    @DisplayName("deve lançar BusinessException quando código já existe")
    void shouldThrowWhenCodeAlreadyExists() {
        var request = new CreateProjectRequest("Projeto", "Desc", "TESTE");

        given(projectRepository.existsByCode("TESTE")).willReturn(true);

        assertThatThrownBy(() -> projectService.create(request, owner))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("TESTE");
    }

    @Test
    @DisplayName("deve retornar projetos do usuário")
    void shouldReturnUserProjects() {
        given(projectRepository.findAllByUser(owner)).willReturn(List.of(project));
        given(projectMapper.toResponseList(List.of(project))).willReturn(List.of(projectResponse));

        var result = projectService.findAllByUser(owner);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).code()).isEqualTo("TESTE");
    }

    @Test
    @DisplayName("não deve permitir que não-dono delete projeto")
    void shouldNotAllowNonOwnerToDelete() {
        given(projectRepository.findById(10L)).willReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.delete(10L, otherUser))
                .isInstanceOf(UnauthorizedException.class);
    }
}
