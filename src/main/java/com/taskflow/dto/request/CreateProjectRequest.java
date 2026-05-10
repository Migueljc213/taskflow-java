package com.taskflow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data  // Lombok: gera getters, setters, equals, hashCode, toString
@NoArgsConstructor
@AllArgsConstructor
public class CreateProjectRequest {

    @NotBlank(message = "Nome do projeto é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String name;

    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    private String description;

    @NotBlank(message = "Código do projeto é obrigatório")
    @Size(min = 2, max = 10, message = "Código deve ter entre 2 e 10 caracteres")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Código deve conter apenas letras maiúsculas e números")
    private String code;
}
