package com.focusday.focusdayapi.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum TaskStatus {
    PENDIENTE("pendiente"),
    EN_PROCESO("en-proceso"),
    COMPLETADA("completada");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static TaskStatus fromValue(String value) {
        String normalized = value == null
                ? ""
                : value.trim().toLowerCase(Locale.ROOT).replace('_', '-').replace(' ', '-');

        return switch (normalized) {
            case "pendiente", "pending" -> PENDIENTE;
            case "en-proceso", "in-progress" -> EN_PROCESO;
            case "completada", "done" -> COMPLETADA;
            default -> throw new IllegalArgumentException("Estado de tarea no válido: " + value);
        };
    }
}
