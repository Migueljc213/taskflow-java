package com.taskflow.integration;

import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.Role;
import com.taskflow.domain.repository.ProjectRepository;
import com.taskflow.domain.repository.TaskRepository;
import com.taskflow.domain.repository.UserRepository;
import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

// @SpringBootTest: sobe contexto completo do Spring
// @ActiveProfiles("test"): usa H2 in-memory em vez de PostgreSQL
// @Transactional: rollback automático após cada teste
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("Integração: ProjectService + TaskService")
class TaskFlowIntegrationTest {

    @Autowired private ProjectService projectService;
    @Autowired private TaskService taskService;
    @Autowired private UserRepository userRepository;
    @Autowired private ProjectRepository projectRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        // Cria usuário real no H2 in-memory
        testUser = userRepository.save(User.builder()
                .username("integtest")
                .email("integtest@test.com")
                .password(passwordEncoder.encode("test123"))
                .fullName("Integration Test User")
                .role(Role.USER)
                .build());
    }

    @Test
    @DisplayName("deve criar projeto e tarefa e refletir no banco")
    void shouldCreateProjectAndTask() {
        // Cria projeto
        var projectRequest = new CreateProjectRequest("Projeto Integração", "Desc", "INTEG");
        var project = projectService.create(projectRequest, testUser);

        assertThat(project.id()).isNotNull();
        assertThat(project.code()).isEqualTo("INTEG");

        // Cria tarefa no projeto
        var taskRequest = new CreateTaskRequest();
        taskRequest.setTitle("Tarefa de Integração");
        taskRequest.setProjectId(project.id());

        var task = taskService.create(taskRequest, testUser);

        assertThat(task.taskKey()).isEqualTo("INTEG-1");
        assertThat(task.title()).isEqualTo("Tarefa de Integração");

        // Verifica no banco
        var savedTask = taskRepository.findById(task.id());
        assertThat(savedTask).isPresent();
        assertThat(savedTask.get().getTaskNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("números de tarefas devem ser sequenciais por projeto")
    void taskNumbersShouldBeSequentialPerProject() {
        var projectRequest = new CreateProjectRequest("Projeto Seq", null, "SEQ");
        var project = projectService.create(projectRequest, testUser);

        for (int i = 1; i <= 3; i++) {
            var taskReq = new CreateTaskRequest();
            taskReq.setTitle("Tarefa " + i);
            taskReq.setProjectId(project.id());
            var task = taskService.create(taskReq, testUser);
            assertThat(task.taskKey()).isEqualTo("SEQ-" + i);
        }
    }
}
