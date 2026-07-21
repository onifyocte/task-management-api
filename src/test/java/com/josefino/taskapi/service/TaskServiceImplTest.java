package com.josefino.taskapi.service;

import com.josefino.taskapi.dto.TaskRequest;
import com.josefino.taskapi.dto.TaskResponse;
import com.josefino.taskapi.exception.ResourceNotFoundException;
import com.josefino.taskapi.model.Task;
import com.josefino.taskapi.model.TaskStatus;
import com.josefino.taskapi.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;
    private TaskRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleTask = new Task("Write report", "Quarterly report", TaskStatus.TODO,
                LocalDate.now().plusDays(3), 2);
        sampleTask.setId(1L);

        sampleRequest = new TaskRequest();
        sampleRequest.setTitle("Write report");
        sampleRequest.setDescription("Quarterly report");
        sampleRequest.setStatus(TaskStatus.TODO);
        sampleRequest.setDueDate(LocalDate.now().plusDays(3));
        sampleRequest.setPriority(2);
    }

    @Test
    void createTask_savesAndReturnsTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskResponse response = taskService.createTask(sampleRequest);

        assertNotNull(response);
        assertEquals("Write report", response.getTitle());
        assertEquals(TaskStatus.TODO, response.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void getTaskById_whenExists_returnsTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        TaskResponse response = taskService.getTaskById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Write report", response.getTitle());
    }

    @Test
    void getTaskById_whenMissing_throwsNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(99L));
    }

    @Test
    void getAllTasks_returnsMappedList() {
        when(taskRepository.findAll()).thenReturn(List.of(sampleTask));

        List<TaskResponse> tasks = taskService.getAllTasks();

        assertEquals(1, tasks.size());
        assertEquals("Write report", tasks.get(0).getTitle());
    }

    @Test
    void getTasksByStatus_filtersByStatus() {
        when(taskRepository.findByStatus(TaskStatus.TODO)).thenReturn(List.of(sampleTask));

        List<TaskResponse> tasks = taskService.getTasksByStatus(TaskStatus.TODO);

        assertEquals(1, tasks.size());
        verify(taskRepository).findByStatus(TaskStatus.TODO);
    }

    @Test
    void updateTask_whenExists_updatesFields() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskRequest updateRequest = new TaskRequest();
        updateRequest.setTitle("Write report v2");
        updateRequest.setDescription("Updated");
        updateRequest.setStatus(TaskStatus.IN_PROGRESS);
        updateRequest.setDueDate(LocalDate.now().plusDays(5));
        updateRequest.setPriority(3);

        TaskResponse response = taskService.updateTask(1L, updateRequest);

        assertEquals("Write report v2", sampleTask.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, sampleTask.getStatus());
        assertNotNull(response);
    }

    @Test
    void updateTask_whenMissing_throwsNotFound() {
        when(taskRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTask(42L, sampleRequest));
    }

    @Test
    void deleteTask_whenExists_deletesTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));

        taskService.deleteTask(1L);

        verify(taskRepository, times(1)).delete(sampleTask);
    }

    @Test
    void deleteTask_whenMissing_throwsNotFound() {
        when(taskRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> taskService.deleteTask(7L));
    }
}
