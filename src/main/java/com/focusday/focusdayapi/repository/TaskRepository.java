package com.focusday.focusdayapi.repository;

import com.focusday.focusdayapi.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
