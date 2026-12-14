package com.focusday.focusdayapi.dto;

import com.focusday.focusdayapi.model.TaskPriority;
import com.focusday.focusdayapi.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "El título no puede estar vacío")
        String titulo,
        @NotNull(message = "El estado es requerido")
        TaskStatus estado,
        String descripcion,
        @NotNull(message = "La fecha límite es requerida")
        LocalDate fecha,
        @NotNull(message = "La prioridad es requerida")
        TaskPriority prioridad
) {
}
