package com.taskflow.dto.request;

import com.taskflow.domain.enums.TaskPriority;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
    private String title;

    @Size(max = 2000, message = "Descrição deve ter no máximo 2000 caracteres")
    private String description;

    private TaskPriority priority = TaskPriority.MEDIUM;

    @Future(message = "Data de vencimento deve ser no futuro")
    private LocalDate dueDate;

    @Min(value = 1, message = "Story points deve ser no mínimo 1")
    @Max(value = 100, message = "Story points deve ser no máximo 100")
    private Integer storyPoints;

    private Long assigneeId;

    @NotNull(message = "ID do projeto é obrigatório")
    private Long projectId;
}
