package com.focusday.focusdayapi.service;

import com.focusday.focusdayapi.dto.TaskRequest;
import com.focusday.focusdayapi.dto.TaskResponse;
import com.focusday.focusdayapi.exception.TaskNotFoundException;
import com.focusday.focusdayapi.model.Task;
import com.focusday.focusdayapi.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll() {
        return taskRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse create(TaskRequest request) {
        Task task = new Task(
                request.titulo().trim(),
                request.estado(),
                request.descripcion(),
                request.fecha(),
                request.prioridad()
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    public TaskResponse update(Long id, TaskRequest request) {
        Task task = findTask(id);
        task.update(
                request.titulo().trim(),
                request.estado(),
                request.descripcion(),
                request.fecha(),
                request.prioridad()
        );
        return TaskResponse.from(taskRepository.save(task));
    }

    public void delete(Long id) {
        taskRepository.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }
}
