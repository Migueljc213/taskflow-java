package com.taskflow.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.controller.api.TaskApiController;
import com.taskflow.domain.entity.User;
import com.taskflow.domain.enums.TaskPriority;
import com.taskflow.domain.enums.TaskStatus;
import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @WebMvcTest: carrega apenas a camada MVC (Controllers, Filters, etc.)
// Mais rápido que @SpringBootTest completo
@WebMvcTest(TaskApiController.class)
@DisplayName("TaskApiController")
class TaskApiControllerTest {

    @Autowired
    private MockMvc mockMvc;  // Simula requisições HTTP sem servidor real

    @Autowired
    private ObjectMapper objectMapper;  // Jackson para serializar/deserializar JSON

    @MockBean
    private TaskService taskService;  // Mock do service para isolar o controller

    private static final TaskResponse SAMPLE_TASK = new TaskResponse(
            1L, "PROJ-1", "Tarefa Teste", "Descrição",
            TaskStatus.TODO, "A Fazer", TaskPriority.MEDIUM, "Média",
            null, false, 3, null, null,
            1L, "Projeto", null, null
    );

    @Test
    @WithMockUser(username = "testuser")  // Simula usuário autenticado
    @DisplayName("GET /api/tasks deve retornar 200 com lista paginada")
    void shouldReturnTasksWhenAuthenticated() throws Exception {
        given(taskService.findByProjectFiltered(anyLong(), any(), any(), any(), any(), any()))
                .willReturn(new org.springframework.data.domain.PageImpl<>(List.of(SAMPLE_TASK)));

        mockMvc.perform(get("/api/tasks")
                        .param("projectId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content[0].taskKey").value("PROJ-1"))
                .andExpect(jsonPath("$.content[0].title").value("Tarefa Teste"));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/tasks deve criar tarefa com dados válidos")
    void shouldCreateTaskWithValidData() throws Exception {
        var request = new CreateTaskRequest();
        request.setTitle("Nova Tarefa");
        request.setProjectId(1L);
        request.setPriority(TaskPriority.HIGH);

        given(taskService.create(any(CreateTaskRequest.class), any(User.class)))
                .willReturn(SAMPLE_TASK);

        mockMvc.perform(post("/api/tasks")
                        .with(csrf())  // CSRF token para POST
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.taskKey").value("PROJ-1"));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/tasks deve retornar 422 com dados inválidos")
    void shouldReturn422WithInvalidData() throws Exception {
        var request = new CreateTaskRequest();
        // título vazio - violação de @NotBlank
        request.setTitle("");
        request.setProjectId(1L);

        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("GET /api/tasks deve retornar 401 sem autenticação")
    void shouldReturn401WithoutAuth() throws Exception {
        mockMvc.perform(get("/api/tasks").param("projectId", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("PATCH /api/tasks/{id}/status deve atualizar status")
    void shouldUpdateTaskStatus() throws Exception {
        var updatedTask = new TaskResponse(1L, "PROJ-1", "Tarefa Teste", null,
                TaskStatus.IN_PROGRESS, "Em Progresso", TaskPriority.MEDIUM, "Média",
                null, false, null, null, null, 1L, "Projeto", null, null);

        given(taskService.updateStatus(anyLong(), any(TaskStatus.class), any(User.class)))
                .willReturn(updatedTask);

        mockMvc.perform(patch("/api/tasks/1/status")
                        .with(csrf())
                        .param("newStatus", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusDisplay").value("Em Progresso"));
    }
}
