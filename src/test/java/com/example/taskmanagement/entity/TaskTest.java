package com.example.taskmanagement.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Task entity
 * @author sanskriti
 */
public class TaskTest {
    
    private Validator validator;
    private Task task;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        task = new Task();
    }
    
    @Test
    void defaultConstructor_SetsDefaultValues() {
        // When
        Task newTask = new Task();
        
        // Then
        assertNotNull(newTask.getCreatedAt());
        assertEquals(Task.Status.PENDING, newTask.getStatus());
    }
    
    @Test
    void parameterizedConstructor_SetsCorrectValues() {
        // Given
        String title = "Test Task";
        String description = "Test Description";
        Task.Priority priority = Task.Priority.HIGH;
        
        // When
        Task newTask = new Task(title, description, priority);
        
        // Then
        assertEquals(title, newTask.getTitle());
        assertEquals(description, newTask.getDescription());
        assertEquals(priority, newTask.getPriority());
        assertEquals(Task.Status.PENDING, newTask.getStatus());
        assertNotNull(newTask.getCreatedAt());
    }
    
    @Test
    void settersAndGetters_WorkCorrectly() {
        // Given
        Long id = 1L;
        String title = "Test Task";
        String description = "Test Description";
        Task.Priority priority = Task.Priority.URGENT;
        Task.Status status = Task.Status.IN_PROGRESS;
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();
        LocalDateTime dueDate = LocalDateTime.now().plusDays(7);
        
        // When
        task.setId(id);
        task.setTitle(title);
        task.setDescription(description);
        task.setPriority(priority);
        task.setStatus(status);
        task.setCreatedAt(createdAt);
        task.setUpdatedAt(updatedAt);
        task.setDueDate(dueDate);
        
        // Then
        assertEquals(id, task.getId());
        assertEquals(title, task.getTitle());
        assertEquals(description, task.getDescription());
        assertEquals(priority, task.getPriority());
        assertEquals(status, task.getStatus());
        assertEquals(createdAt, task.getCreatedAt());
        assertEquals(updatedAt, task.getUpdatedAt());
        assertEquals(dueDate, task.getDueDate());
    }
    
    @Test
    void validation_ValidTask_NoViolations() {
        // Given
        task.setTitle("Valid Task Title");
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_BlankTitle_Violation() {
        // Given
        task.setTitle(""); // Blank title
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title is required")));
    }
    
    @Test
    void validation_NullTitle_Violation() {
        // Given
        task.setTitle(null); // Null title
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title is required")));
    }
    
    @Test
    void validation_TitleTooShort_Violation() {
        // Given
        task.setTitle("AB"); // Too short (less than 3 characters)
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title must be between 3 and 100 characters")));
    }
    
    @Test
    void validation_TitleTooLong_Violation() {
        // Given
        String longTitle = "A".repeat(101); // Too long (more than 100 characters)
        task.setTitle(longTitle);
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title must be between 3 and 100 characters")));
    }
    
    @Test
    void validation_DescriptionTooLong_Violation() {
        // Given
        String longDescription = "A".repeat(501); // Too long (more than 500 characters)
        task.setTitle("Valid Title");
        task.setDescription(longDescription);
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("description") && 
            v.getMessage().contains("Description cannot exceed 500 characters")));
    }
    
    @Test
    void validation_NullPriority_Violation() {
        // Given
        task.setTitle("Valid Title");
        task.setDescription("Valid description");
        task.setPriority(null); // Null priority
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("priority") && 
            v.getMessage().contains("Priority is required")));
    }
    
    @Test
    void validation_NullStatus_Violation() {
        // Given
        task.setTitle("Valid Title");
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(null); // Null status
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("status") && 
            v.getMessage().contains("Status is required")));
    }
    
    @Test
    void validation_ValidDescriptionLength_NoViolation() {
        // Given
        String validDescription = "A".repeat(500); // Exactly 500 characters
        task.setTitle("Valid Title");
        task.setDescription(validDescription);
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_ValidTitleLength_NoViolation() {
        // Given
        String validTitle = "A".repeat(100); // Exactly 100 characters
        task.setTitle(validTitle);
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void priorityEnum_AllValuesExist() {
        // Then
        assertEquals(4, Task.Priority.values().length);
        assertNotNull(Task.Priority.LOW);
        assertNotNull(Task.Priority.MEDIUM);
        assertNotNull(Task.Priority.HIGH);
        assertNotNull(Task.Priority.URGENT);
    }
    
    @Test
    void statusEnum_AllValuesExist() {
        // Then
        assertEquals(4, Task.Status.values().length);
        assertNotNull(Task.Status.PENDING);
        assertNotNull(Task.Status.IN_PROGRESS);
        assertNotNull(Task.Status.COMPLETED);
        assertNotNull(Task.Status.CANCELLED);
    }
    
    @Test
    void priorityEnum_ValueOfWorks() {
        // When & Then
        assertEquals(Task.Priority.LOW, Task.Priority.valueOf("LOW"));
        assertEquals(Task.Priority.MEDIUM, Task.Priority.valueOf("MEDIUM"));
        assertEquals(Task.Priority.HIGH, Task.Priority.valueOf("HIGH"));
        assertEquals(Task.Priority.URGENT, Task.Priority.valueOf("URGENT"));
    }
    
    @Test
    void statusEnum_ValueOfWorks() {
        // When & Then
        assertEquals(Task.Status.PENDING, Task.Status.valueOf("PENDING"));
        assertEquals(Task.Status.IN_PROGRESS, Task.Status.valueOf("IN_PROGRESS"));
        assertEquals(Task.Status.COMPLETED, Task.Status.valueOf("COMPLETED"));
        assertEquals(Task.Status.CANCELLED, Task.Status.valueOf("CANCELLED"));
    }
    
    @Test
    void priorityEnum_OrdinalValues() {
        // When & Then
        assertEquals(0, Task.Priority.LOW.ordinal());
        assertEquals(1, Task.Priority.MEDIUM.ordinal());
        assertEquals(2, Task.Priority.HIGH.ordinal());
        assertEquals(3, Task.Priority.URGENT.ordinal());
    }
    
    @Test
    void statusEnum_OrdinalValues() {
        // When & Then
        assertEquals(0, Task.Status.PENDING.ordinal());
        assertEquals(1, Task.Status.IN_PROGRESS.ordinal());
        assertEquals(2, Task.Status.COMPLETED.ordinal());
        assertEquals(3, Task.Status.CANCELLED.ordinal());
    }
    
    @Test
    void task_CanHaveNullDescription() {
        // Given
        task.setTitle("Valid Title");
        task.setDescription(null); // Null description should be allowed
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void task_CanHaveNullDueDate() {
        // Given
        task.setTitle("Valid Title");
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        task.setDueDate(null); // Null due date should be allowed
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void task_CanHaveNullUpdatedAt() {
        // Given
        task.setTitle("Valid Title");
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        task.setUpdatedAt(null); // Null updatedAt should be allowed
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void task_CanHaveNullId() {
        // Given
        task.setId(null); // Null ID should be allowed
        task.setTitle("Valid Title");
        task.setDescription("Valid description");
        task.setPriority(Task.Priority.HIGH);
        task.setStatus(Task.Status.PENDING);
        
        // When
        Set<ConstraintViolation<Task>> violations = validator.validate(task);
        
        // Then
        assertTrue(violations.isEmpty());
    }
}

