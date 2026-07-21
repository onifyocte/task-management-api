package com.josefino.taskapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.josefino.taskapi.dto.TaskRequest;
import com.josefino.taskapi.dto.TaskResponse;
import com.josefino.taskapi.exception.ResourceNotFoundException;
import com.josefino.taskapi.model.TaskStatus;
import com.josefino.taskapi.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    private TaskResponse sampleResponse() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write report");
        request.setDescription("Quarterly report");
        request.setStatus(TaskStatus.TODO);
        request.setDueDate(LocalDate.now().plusDays(3));
        request.setPriority(2);

        // Build a response the way the service would return it
        return TaskResponse.fromEntity(
                new com.josefino.taskapi.model.Task(
                        request.getTitle(), request.getDescription(),
                        request.getStatus(), request.getDueDate(), request.getPriority()
                )
        );
    }

    @Test
    void createTask_returns201() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write report");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(2);

        when(taskService.createTask(any(TaskRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Write report"));
    }

    @Test
    void createTask_withBlankTitle_returns400() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle("");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(2);

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    void getTaskById_whenFound_returns200() throws Exception {
        when(taskService.getTaskById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Write report"));
    }

    @Test
    void getTaskById_whenMissing_returns404() throws Exception {
        when(taskService.getTaskById(99L))
                .thenThrow(new ResourceNotFoundException("Task not found with id: 99"));

        mockMvc.perform(get("/api/v1/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task not found with id: 99"));
    }

    @Test
    void getTasks_withoutStatus_returnsAll() throws Exception {
        when(taskService.getAllTasks()).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Write report"));
    }

    @Test
    void getTasks_withStatus_filters() throws Exception {
        when(taskService.getTasksByStatus(eq(TaskStatus.TODO))).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/tasks").param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("TODO"));
    }

    @Test
    void updateTask_returns200() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write report v2");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setPriority(3);

        when(taskService.updateTask(eq(1L), any(TaskRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteTask_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/1"))
                .andExpect(status().isNoContent());
    }
}
