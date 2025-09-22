package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for TaskController
 * @author sanskriti
 */
@ExtendWith(MockitoExtension.class)
public class TaskControllerTest {
    
    @Mock
    private TaskService taskService;
    
    @InjectMocks
    private TaskController taskController;
    
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    
    private Task testTask;
    private TaskRequest testTaskRequest;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(taskController).build();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        // Create test task
        testTask = new Task();
        testTask.setId(1L);
        testTask.setTitle("Test Task");
        testTask.setDescription("Test Description");
        testTask.setPriority(Task.Priority.HIGH);
        testTask.setStatus(Task.Status.PENDING);
        testTask.setCreatedAt(LocalDateTime.now());
        testTask.setDueDate(LocalDateTime.now().plusDays(7));
        
        // Create test task request
        testTaskRequest = new TaskRequest();
        testTaskRequest.setTitle("Test Task");
        testTaskRequest.setDescription("Test Description");
        testTaskRequest.setPriority(Task.Priority.HIGH);
        testTaskRequest.setStatus(Task.Status.PENDING);
        testTaskRequest.setDueDate(LocalDateTime.now().plusDays(7));
    }
    
    @Test
    void createTask_ValidRequest_ReturnsCreatedTask() throws Exception {
        // Given
        when(taskService.createTask(any(TaskRequest.class))).thenReturn(testTask);
        
        // When & Then
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Task"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("PENDING"));
        
        verify(taskService, times(1)).createTask(any(TaskRequest.class));
    }
    
    @Test
    void createTask_InvalidRequest_ReturnsBadRequest() throws Exception {
        // Given
        TaskRequest invalidRequest = new TaskRequest();
        invalidRequest.setTitle(""); // Invalid: empty title
        
        // When & Then
        mockMvc.perform(post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
        
        verify(taskService, never()).createTask(any(TaskRequest.class));
    }
    
    @Test
    void getAllTasks_ReturnsTaskList() throws Exception {
        // Given
        List<Task> tasks = Arrays.asList(testTask);
        when(taskService.getAllTasks()).thenReturn(tasks);
        
        // When & Then
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Task"));
        
        verify(taskService, times(1)).getAllTasks();
    }
    
    @Test
    void getTaskById_ExistingId_ReturnsTask() throws Exception {
        // Given
        when(taskService.getTaskById(1L)).thenReturn(Optional.of(testTask));
        
        // When & Then
        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Task"));
        
        verify(taskService, times(1)).getTaskById(1L);
    }
    
    @Test
    void getTaskById_NonExistingId_ReturnsNotFound() throws Exception {
        // Given
        when(taskService.getTaskById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound());
        
        verify(taskService, times(1)).getTaskById(999L);
    }
    
    @Test
    void updateTask_ValidRequest_ReturnsUpdatedTask() throws Exception {
        // Given
        Task updatedTask = new Task();
        updatedTask.setId(1L);
        updatedTask.setTitle("Updated Task");
        updatedTask.setDescription("Updated Description");
        updatedTask.setPriority(Task.Priority.URGENT);
        updatedTask.setStatus(Task.Status.IN_PROGRESS);
        
        when(taskService.updateTask(anyLong(), any(TaskRequest.class))).thenReturn(updatedTask);
        
        // When & Then
        mockMvc.perform(put("/api/tasks/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.priority").value("URGENT"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        
        verify(taskService, times(1)).updateTask(eq(1L), any(TaskRequest.class));
    }
    
    @Test
    void updateTask_NonExistingId_ReturnsNotFound() throws Exception {
        // Given
        when(taskService.updateTask(anyLong(), any(TaskRequest.class)))
                .thenThrow(new RuntimeException("Task not found"));
        
        // When & Then
        mockMvc.perform(put("/api/tasks/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testTaskRequest)))
                .andExpect(status().isNotFound());
        
        verify(taskService, times(1)).updateTask(eq(999L), any(TaskRequest.class));
    }
    
    @Test
    void deleteTask_ExistingId_ReturnsNoContent() throws Exception {
        // Given
        doNothing().when(taskService).deleteTask(1L);
        
        // When & Then
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());
        
        verify(taskService, times(1)).deleteTask(1L);
    }
    
    @Test
    void deleteTask_NonExistingId_ReturnsNotFound() throws Exception {
        // Given
        doThrow(new RuntimeException("Task not found")).when(taskService).deleteTask(999L);
        
        // When & Then
        mockMvc.perform(delete("/api/tasks/999"))
                .andExpect(status().isNotFound());
        
        verify(taskService, times(1)).deleteTask(999L);
    }
    
    @Test
    void getTasksByStatus_ReturnsFilteredTasks() throws Exception {
        // Given
        List<Task> pendingTasks = Arrays.asList(testTask);
        when(taskService.getTasksByStatus(Task.Status.PENDING)).thenReturn(pendingTasks);
        
        // When & Then
        mockMvc.perform(get("/api/tasks/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
        
        verify(taskService, times(1)).getTasksByStatus(Task.Status.PENDING);
    }
    
    @Test
    void getTasksByPriority_ReturnsFilteredTasks() throws Exception {
        // Given
        List<Task> highPriorityTasks = Arrays.asList(testTask);
        when(taskService.getTasksByPriority(Task.Priority.HIGH)).thenReturn(highPriorityTasks);
        
        // When & Then
        mockMvc.perform(get("/api/tasks/priority/HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].priority").value("HIGH"));
        
        verify(taskService, times(1)).getTasksByPriority(Task.Priority.HIGH);
    }
    
    @Test
    void getOverdueTasks_ReturnsOverdueTasks() throws Exception {
        // Given
        List<Task> overdueTasks = Arrays.asList(testTask);
        when(taskService.getOverdueTasks()).thenReturn(overdueTasks);
        
        // When & Then
        mockMvc.perform(get("/api/tasks/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        
        verify(taskService, times(1)).getOverdueTasks();
    }
    
    @Test
    void searchTasks_ReturnsMatchingTasks() throws Exception {
        // Given
        List<Task> searchResults = Arrays.asList(testTask);
        when(taskService.searchTasksByTitle("test")).thenReturn(searchResults);
        
        // When & Then
        mockMvc.perform(get("/api/tasks/search")
                .param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].title").value("Test Task"));
        
        verify(taskService, times(1)).searchTasksByTitle("test");
    }
    
    @Test
    void getTaskStatistics_ReturnsStatistics() throws Exception {
        // Given
        TaskService.TaskStatistics statistics = new TaskService.TaskStatistics(10, 5, 3, 2, 0);
        when(taskService.getTaskStatistics()).thenReturn(statistics);
        
        // When & Then
        mockMvc.perform(get("/api/tasks/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").value(10))
                .andExpect(jsonPath("$.pendingTasks").value(5))
                .andExpect(jsonPath("$.inProgressTasks").value(3))
                .andExpect(jsonPath("$.completedTasks").value(2))
                .andExpect(jsonPath("$.cancelledTasks").value(0));
        
        verify(taskService, times(1)).getTaskStatistics();
    }
}
