package com.focusday.focusdayapi.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

public enum TaskPriority {
    ALTA("alta"),
    MEDIA("media"),
    BAJA("baja");

    private final String value;

    TaskPriority(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static TaskPriority fromValue(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "alta", "high" -> ALTA;
            case "media", "medium" -> MEDIA;
            case "baja", "low" -> BAJA;
            default -> throw new IllegalArgumentException("Prioridad de tarea no válida: " + value);
        };
    }
}
