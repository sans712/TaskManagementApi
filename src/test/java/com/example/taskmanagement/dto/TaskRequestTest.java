package com.example.taskmanagement.dto;

import com.example.taskmanagement.entity.Task;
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
 * Unit tests for TaskRequest DTO
 * @author sanskriti
 */
public class TaskRequestTest {
    
    private Validator validator;
    private TaskRequest taskRequest;
    
    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        taskRequest = new TaskRequest();
    }
    
    @Test
    void defaultConstructor_CreatesEmptyObject() {
        // When
        TaskRequest newTaskRequest = new TaskRequest();
        
        // Then
        assertNull(newTaskRequest.getTitle());
        assertNull(newTaskRequest.getDescription());
        assertNull(newTaskRequest.getPriority());
        assertNull(newTaskRequest.getStatus());
        assertNull(newTaskRequest.getDueDate());
    }
    
    @Test
    void parameterizedConstructor_SetsCorrectValues() {
        // Given
        String title = "Test Task";
        String description = "Test Description";
        Task.Priority priority = Task.Priority.HIGH;
        
        // When
        TaskRequest newTaskRequest = new TaskRequest(title, description, priority);
        
        // Then
        assertEquals(title, newTaskRequest.getTitle());
        assertEquals(description, newTaskRequest.getDescription());
        assertEquals(priority, newTaskRequest.getPriority());
        assertNull(newTaskRequest.getStatus());
        assertNull(newTaskRequest.getDueDate());
    }
    
    @Test
    void settersAndGetters_WorkCorrectly() {
        // Given
        String title = "Test Task";
        String description = "Test Description";
        Task.Priority priority = Task.Priority.URGENT;
        Task.Status status = Task.Status.IN_PROGRESS;
        LocalDateTime dueDate = LocalDateTime.now().plusDays(7);
        
        // When
        taskRequest.setTitle(title);
        taskRequest.setDescription(description);
        taskRequest.setPriority(priority);
        taskRequest.setStatus(status);
        taskRequest.setDueDate(dueDate);
        
        // Then
        assertEquals(title, taskRequest.getTitle());
        assertEquals(description, taskRequest.getDescription());
        assertEquals(priority, taskRequest.getPriority());
        assertEquals(status, taskRequest.getStatus());
        assertEquals(dueDate, taskRequest.getDueDate());
    }
    
    @Test
    void validation_ValidTaskRequest_NoViolations() {
        // Given
        taskRequest.setTitle("Valid Task Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setStatus(Task.Status.PENDING);
        taskRequest.setDueDate(LocalDateTime.now().plusDays(7));
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_BlankTitle_Violation() {
        // Given
        taskRequest.setTitle(""); // Blank title
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title is required")));
    }
    
    @Test
    void validation_NullTitle_Violation() {
        // Given
        taskRequest.setTitle(null); // Null title
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("title") && 
            v.getMessage().contains("Title is required")));
    }
    
    @Test
    void validation_TitleTooShort_Violation() {
        // Given
        taskRequest.setTitle("AB"); // Too short (less than 3 characters)
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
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
        taskRequest.setTitle(longTitle);
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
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
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription(longDescription);
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("description") && 
            v.getMessage().contains("Description cannot exceed 500 characters")));
    }
    
    @Test
    void validation_NullPriority_Violation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(null); // Null priority
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> 
            v.getPropertyPath().toString().equals("priority") && 
            v.getMessage().contains("Priority is required")));
    }
    
    @Test
    void validation_ValidDescriptionLength_NoViolation() {
        // Given
        String validDescription = "A".repeat(500); // Exactly 500 characters
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription(validDescription);
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_ValidTitleLength_NoViolation() {
        // Given
        String validTitle = "A".repeat(100); // Exactly 100 characters
        taskRequest.setTitle(validTitle);
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_CanHaveNullDescription() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription(null); // Null description should be allowed
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_CanHaveNullStatus() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setStatus(null); // Null status should be allowed
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_CanHaveNullDueDate() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setDueDate(null); // Null due date should be allowed
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_AllPriorityValues_Valid() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        
        // When & Then
        for (Task.Priority priority : Task.Priority.values()) {
            taskRequest.setPriority(priority);
            Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
            assertTrue(violations.isEmpty(), 
                "Priority " + priority + " should be valid");
        }
    }
    
    @Test
    void validation_AllStatusValues_Valid() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When & Then
        for (Task.Status status : Task.Status.values()) {
            taskRequest.setStatus(status);
            Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
            assertTrue(violations.isEmpty(), 
                "Status " + status + " should be valid");
        }
    }
    
    @Test
    void validation_MinimumValidTitle_NoViolation() {
        // Given
        taskRequest.setTitle("ABC"); // Exactly 3 characters (minimum)
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_MaximumValidTitle_NoViolation() {
        // Given
        taskRequest.setTitle("A".repeat(100)); // Exactly 100 characters (maximum)
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_MaximumValidDescription_NoViolation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("A".repeat(500)); // Exactly 500 characters (maximum)
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_EmptyDescription_NoViolation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription(""); // Empty description should be allowed
        taskRequest.setPriority(Task.Priority.HIGH);
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_FutureDueDate_NoViolation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setDueDate(LocalDateTime.now().plusDays(30)); // Future date task
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_PastDueDate_NoViolation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setDueDate(LocalDateTime.now().minusDays(30)); // Past date example
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
    
    @Test
    void validation_CurrentDueDate_NoViolation() {
        // Given
        taskRequest.setTitle("Valid Title");
        taskRequest.setDescription("Valid description");
        taskRequest.setPriority(Task.Priority.HIGH);
        taskRequest.setDueDate(LocalDateTime.now());
        
        // When
        Set<ConstraintViolation<TaskRequest>> violations = validator.validate(taskRequest);
        
        // Then
        assertTrue(violations.isEmpty());
    }
}

