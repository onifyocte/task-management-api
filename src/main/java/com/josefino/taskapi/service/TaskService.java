package com.josefino.taskapi.service;

import com.josefino.taskapi.dto.TaskRequest;
import com.josefino.taskapi.dto.TaskResponse;
import com.josefino.taskapi.model.TaskStatus;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse getTaskById(Long id);

    List<TaskResponse> getAllTasks();

    List<TaskResponse> getTasksByStatus(TaskStatus status);

    TaskResponse updateTask(Long id, TaskRequest request);

    void deleteTask(Long id);
}
