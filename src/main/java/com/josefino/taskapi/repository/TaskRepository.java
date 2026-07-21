package com.josefino.taskapi.repository;

import com.josefino.taskapi.model.Task;
import com.josefino.taskapi.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);
}
