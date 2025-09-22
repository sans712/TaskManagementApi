package com.example.taskmanagement.service;

import com.example.taskmanagement.dto.TaskRequest;
import com.example.taskmanagement.entity.Task;
import com.example.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService
 * @author sanskriti
 */
@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {
    
    @Mock
    private TaskRepository taskRepository;
    
    @InjectMocks
    private TaskService taskService;
    
    private Task testTask;
    private TaskRequest testTaskRequest;
    
    @BeforeEach
    void setUp() {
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
    void createTask_ValidRequest_ReturnsCreatedTask() {
        // Given
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.createTask(testTaskRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertEquals(Task.Priority.HIGH, result.getPriority());
        assertEquals(Task.Status.PENDING, result.getStatus());
        assertNotNull(result.getCreatedAt());
        
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void createTask_WithStatus_ReturnsTaskWithStatus() {
        // Given
        testTaskRequest.setStatus(Task.Status.IN_PROGRESS);
        testTask.setStatus(Task.Status.IN_PROGRESS);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.createTask(testTaskRequest);
        
        // Then
        assertEquals(Task.Status.IN_PROGRESS, result.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void createTask_WithDueDate_ReturnsTaskWithDueDate() {
        // Given
        LocalDateTime dueDate = LocalDateTime.now().plusDays(10);
        testTaskRequest.setDueDate(dueDate);
        testTask.setDueDate(dueDate);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.createTask(testTaskRequest);
        
        // Then
        assertEquals(dueDate, result.getDueDate());
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void createTask_WithoutStatus_ReturnsTaskWithDefaultStatus() {
        // Given
        testTaskRequest.setStatus(null);
        testTask.setStatus(Task.Status.PENDING); // Default status
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.createTask(testTaskRequest);
        
        // Then
        assertEquals(Task.Status.PENDING, result.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void getAllTasks_ReturnsAllTasks() {
        // Given
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findAll()).thenReturn(tasks);
        
        // When
        List<Task> result = taskService.getAllTasks();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
        verify(taskRepository, times(1)).findAll();
    }
    
    @Test
    void getAllTasks_EmptyRepository_ReturnsEmptyList() {
        // Given
        when(taskRepository.findAll()).thenReturn(Arrays.asList());
        
        // When
        List<Task> result = taskService.getAllTasks();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(taskRepository, times(1)).findAll();
    }
    
    @Test
    void getTaskById_ExistingId_ReturnsTask() {
        // Given
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        
        // When
        Optional<Task> result = taskService.getTaskById(1L);
        
        // Then
        assertTrue(result.isPresent());
        assertEquals("Test Task", result.get().getTitle());
        verify(taskRepository, times(1)).findById(1L);
    }
    
    @Test
    void getTaskById_NonExistingId_ReturnsEmpty() {
        // Given
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When
        Optional<Task> result = taskService.getTaskById(999L);
        
        // Then
        assertFalse(result.isPresent());
        verify(taskRepository, times(1)).findById(999L);
    }
    
    @Test
    void updateTask_ExistingTask_ReturnsUpdatedTask() {
        // Given
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setTitle("Original Title");
        existingTask.setDescription("Original Description");
        existingTask.setPriority(Task.Priority.LOW);
        existingTask.setStatus(Task.Status.PENDING);
        
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.updateTask(1L, testTaskRequest);
        
        // Then
        assertNotNull(result);
        assertEquals("Test Task", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertEquals(Task.Priority.HIGH, result.getPriority());
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void updateTask_NonExistingTask_ThrowsException() {
        // Given
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            taskService.updateTask(999L, testTaskRequest);
        });
        
        assertEquals("Task not found with id: 999", exception.getMessage());
        verify(taskRepository, times(1)).findById(999L);
        verify(taskRepository, never()).save(any(Task.class));
    }
    
    @Test
    void updateTask_WithNullStatus_KeepsOriginalStatus() {
        // Given
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setStatus(Task.Status.IN_PROGRESS);
        
        testTaskRequest.setStatus(null);
        
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.updateTask(1L, testTaskRequest);
        
        // Then
        assertNotNull(result);
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void updateTask_WithNullDueDate_KeepsOriginalDueDate() {
        // Given
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setDueDate(LocalDateTime.now().plusDays(5));
        
        testTaskRequest.setDueDate(null);
        
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);
        
        // When
        Task result = taskService.updateTask(1L, testTaskRequest);
        
        // Then
        assertNotNull(result);
        verify(taskRepository, times(1)).findById(1L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }
    
    @Test
    void deleteTask_ExistingTask_DeletesTask() {
        // Given
        when(taskRepository.existsById(1L)).thenReturn(true);
        doNothing().when(taskRepository).deleteById(1L);
        
        // When
        taskService.deleteTask(1L);
        
        // Then
        verify(taskRepository, times(1)).existsById(1L);
        verify(taskRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void deleteTask_NonExistingTask_ThrowsException() {
        // Given
        when(taskRepository.existsById(999L)).thenReturn(false);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            taskService.deleteTask(999L);
        });
        
        assertEquals("Task not found with id: 999", exception.getMessage());
        verify(taskRepository, times(1)).existsById(999L);
        verify(taskRepository, never()).deleteById(anyLong());
    }
    
    @Test
    void getTasksByStatus_ReturnsFilteredTasks() {
        // Given
        List<Task> pendingTasks = Arrays.asList(testTask);
        when(taskRepository.findByStatus(Task.Status.PENDING)).thenReturn(pendingTasks);
        
        // When
        List<Task> result = taskService.getTasksByStatus(Task.Status.PENDING);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Task.Status.PENDING, result.get(0).getStatus());
        verify(taskRepository, times(1)).findByStatus(Task.Status.PENDING);
    }
    
    @Test
    void getTasksByPriority_ReturnsFilteredTasks() {
        // Given
        List<Task> highPriorityTasks = Arrays.asList(testTask);
        when(taskRepository.findByPriority(Task.Priority.HIGH)).thenReturn(highPriorityTasks);
        
        // When
        List<Task> result = taskService.getTasksByPriority(Task.Priority.HIGH);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(Task.Priority.HIGH, result.get(0).getPriority());
        verify(taskRepository, times(1)).findByPriority(Task.Priority.HIGH);
    }
    
    @Test
    void getOverdueTasks_ReturnsOverdueTasks() {
        // Given
        List<Task> overdueTasks = Arrays.asList(testTask);
        when(taskRepository.findOverdueTasks()).thenReturn(overdueTasks);
        
        // When
        List<Task> result = taskService.getOverdueTasks();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(taskRepository, times(1)).findOverdueTasks();
    }
    
    @Test
    void searchTasksByTitle_ReturnsMatchingTasks() {
        // Given
        List<Task> searchResults = Arrays.asList(testTask);
        when(taskRepository.findByTitleContaining("test")).thenReturn(searchResults);
        
        // When
        List<Task> result = taskService.searchTasksByTitle("test");
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Task", result.get(0).getTitle());
        verify(taskRepository, times(1)).findByTitleContaining("test");
    }
    
    @Test
    void searchTasksByTitle_EmptyKeyword_ReturnsAllTasks() {
        // Given
        List<Task> allTasks = Arrays.asList(testTask);
        when(taskRepository.findByTitleContaining("")).thenReturn(allTasks);
        
        // When
        List<Task> result = taskService.searchTasksByTitle("");
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(taskRepository, times(1)).findByTitleContaining("");
    }
    
    @Test
    void getTaskStatistics_ReturnsCorrectStatistics() {
        // Given
        when(taskRepository.count()).thenReturn(10L);
        when(taskRepository.countByStatus(Task.Status.PENDING)).thenReturn(5L);
        when(taskRepository.countByStatus(Task.Status.IN_PROGRESS)).thenReturn(3L);
        when(taskRepository.countByStatus(Task.Status.COMPLETED)).thenReturn(2L);
        when(taskRepository.countByStatus(Task.Status.CANCELLED)).thenReturn(0L);
        
        // When
        TaskService.TaskStatistics result = taskService.getTaskStatistics();
        
        // Then
        assertNotNull(result);
        assertEquals(10L, result.getTotalTasks());
        assertEquals(5L, result.getPendingTasks());
        assertEquals(3L, result.getInProgressTasks());
        assertEquals(2L, result.getCompletedTasks());
        assertEquals(0L, result.getCancelledTasks());
        
        verify(taskRepository, times(1)).count();
        verify(taskRepository, times(1)).countByStatus(Task.Status.PENDING);
        verify(taskRepository, times(1)).countByStatus(Task.Status.IN_PROGRESS);
        verify(taskRepository, times(1)).countByStatus(Task.Status.COMPLETED);
        verify(taskRepository, times(1)).countByStatus(Task.Status.CANCELLED);
    }
    
    @Test
    void getTaskStatistics_EmptyRepository_ReturnsZeroStatistics() {
        // Given
        when(taskRepository.count()).thenReturn(0L);
        when(taskRepository.countByStatus(any(Task.Status.class))).thenReturn(0L);
        
        // When
        TaskService.TaskStatistics result = taskService.getTaskStatistics();
        
        // Then
        assertNotNull(result);
        assertEquals(0L, result.getTotalTasks());
        assertEquals(0L, result.getPendingTasks());
        assertEquals(0L, result.getInProgressTasks());
        assertEquals(0L, result.getCompletedTasks());
        assertEquals(0L, result.getCancelledTasks());
    }
}

