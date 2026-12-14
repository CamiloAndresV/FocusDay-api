package com.focusday.focusdayapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título no puede estar vacío")
    @Column(nullable = false)
    private String titulo;

    @NotNull(message = "El estado es requerido")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus estado;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @NotNull(message = "La fecha límite es requerida")
    @Column(nullable = false)
    private LocalDate fecha;

    @NotNull(message = "La prioridad es requerida")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskPriority prioridad;

    protected Task() {
    }

    public Task(String titulo, TaskStatus estado, String descripcion, LocalDate fecha, TaskPriority prioridad) {
        this.titulo = titulo;
        this.estado = estado;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.prioridad = prioridad;
    }

    public void update(String titulo, TaskStatus estado, String descripcion, LocalDate fecha, TaskPriority prioridad) {
        this.titulo = titulo;
        this.estado = estado;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.prioridad = prioridad;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public TaskStatus getEstado() {
        return estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public TaskPriority getPrioridad() {
        return prioridad;
    }
}
