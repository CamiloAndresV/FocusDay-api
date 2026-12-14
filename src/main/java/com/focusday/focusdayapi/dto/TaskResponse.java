package com.focusday.focusdayapi.dto;

import com.focusday.focusdayapi.model.Task;

import java.time.LocalDate;

public record TaskResponse(
        Long id,
        String titulo,
        String estado,
        String descripcion,
        LocalDate fecha,
        String prioridad
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitulo(),
                task.getEstado().getValue(),
                task.getDescripcion(),
                task.getFecha(),
                task.getPrioridad().getValue()
        );
    }
}
