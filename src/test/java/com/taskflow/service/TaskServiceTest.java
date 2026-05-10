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
import com.taskflow.exception.UnauthorizedException;
import com.taskflow.mapper.TaskMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

// @ExtendWith(MockitoExtension): inicializa mocks sem Spring context (mais rápido)
// Demonstra: JUnit 5, Mockito, testes unitários isolados
@ExtendWith(MockitoExtension.class)
@DisplayName("TaskService")
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private TaskMapper taskMapper;

    // @InjectMocks: injeta os mocks na instância real do serviço
    @InjectMocks
    private TaskService taskService;

    private User owner;
    private User member;
    private User outsider;
    private Project project;
    private Task task;

    @BeforeEach
    void setUp() {
        owner = User.builder().id(1L).username("owner").build();
        member = User.builder().id(2L).username("member").build();
        outsider = User.builder().id(3L).username("outsider").build();

        project = Project.builder()
                .id(10L)
                .name("Test Project")
                .code("TEST")
                .owner(owner)
                .members(List.of(owner, member))
                .build();

        task = Task.builder()
                .id(100L)
                .title("Test Task")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.MEDIUM)
                .project(project)
                .reporter(owner)
                .taskNumber(1)
                .build();
    }

    // @Nested: agrupa testes relacionados - melhora organização
    @Nested
    @DisplayName("createTask")
    class CreateTask {

        @Test
        @DisplayName("deve criar tarefa quando usuário é membro do projeto")
        void shouldCreateTaskWhenUserIsMember() {
            // Given (Arrange) - BDD style
            var request = new CreateTaskRequest();
            request.setTitle("Nova Tarefa");
            request.setPriority(TaskPriority.HIGH);
            request.setProjectId(10L);

            given(projectRepository.findById(10L)).willReturn(Optional.of(project));
            given(taskRepository.nextTaskNumber(project)).willReturn(2);
            given(taskRepository.save(any(Task.class))).willReturn(task);

            var expectedResponse = new TaskResponse(100L, "TEST-1", "Nova Tarefa", null,
                    TaskStatus.TODO, "A Fazer", TaskPriority.MEDIUM, "Média",
                    null, false, null, null, null, 10L, "Test Project", null, null);
            given(taskMapper.toResponse(task)).willReturn(expectedResponse);

            // When (Act)
            var result = taskService.create(request, member);

            // Then (Assert) - AssertJ: fluent assertions mais legíveis que assertEquals
            assertThat(result).isNotNull();
            assertThat(result.taskKey()).isEqualTo("TEST-1");

            // Verifica que o save foi chamado uma vez
            then(taskRepository).should(times(1)).save(any(Task.class));
        }

        @Test
        @DisplayName("deve lançar UnauthorizedException quando usuário não é membro")
        void shouldThrowWhenUserIsNotMember() {
            // Given
            var request = new CreateTaskRequest();
            request.setTitle("Tarefa");
            request.setProjectId(10L);

            given(projectRepository.findById(10L)).willReturn(Optional.of(project));

            // When & Then
            assertThatThrownBy(() -> taskService.create(request, outsider))
                    .isInstanceOf(UnauthorizedException.class);

            // Verifica que save NUNCA foi chamado
            then(taskRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("deve lançar BusinessException quando assignee não é membro")
        void shouldThrowWhenAssigneeIsNotMember() {
            // Given
            var request = new CreateTaskRequest();
            request.setTitle("Tarefa");
            request.setProjectId(10L);
            request.setAssigneeId(outsider.getId());

            given(projectRepository.findById(10L)).willReturn(Optional.of(project));
            given(userRepository.findById(outsider.getId())).willReturn(Optional.of(outsider));

            // When & Then
            assertThatThrownBy(() -> taskService.create(request, owner))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("não é membro");
        }
    }

    @Nested
    @DisplayName("updateStatus")
    class UpdateStatus {

        @Test
        @DisplayName("deve atualizar status quando transição é válida")
        void shouldUpdateStatusWhenTransitionIsValid() {
            // TODO → IN_PROGRESS é transição válida
            task.setAssignee(member);

            given(taskRepository.findById(100L)).willReturn(Optional.of(task));
            given(taskRepository.save(task)).willReturn(task);

            var response = new TaskResponse(100L, "TEST-1", "Test Task", null,
                    TaskStatus.IN_PROGRESS, "Em Progresso", TaskPriority.MEDIUM, "Média",
                    null, false, null, null, null, 10L, "Test Project", null, null);
            given(taskMapper.toResponse(task)).willReturn(response);

            var result = taskService.updateStatus(100L, TaskStatus.IN_PROGRESS, member);

            assertThat(result.status()).isEqualTo(TaskStatus.IN_PROGRESS);
            assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("deve lançar IllegalStateException em transição inválida")
        void shouldThrowOnInvalidTransition() {
            // DONE → TODO é transição inválida
            task.setStatus(TaskStatus.DONE);
            task.setAssignee(member);

            given(taskRepository.findById(100L)).willReturn(Optional.of(task));

            assertThatThrownBy(() -> taskService.updateStatus(100L, TaskStatus.TODO, member))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("não deve permitir que outsider mova tarefa")
        void shouldNotAllowOutsiderToMoveTask() {
            given(taskRepository.findById(100L)).willReturn(Optional.of(task));

            assertThatThrownBy(() -> taskService.updateStatus(100L, TaskStatus.IN_PROGRESS, outsider))
                    .isInstanceOf(UnauthorizedException.class);
        }
    }
}
